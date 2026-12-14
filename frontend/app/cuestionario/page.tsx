"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import {
  BloqueCuestionarioDTO,
  cuestionarioApi,
  RespuestaPreguntaDTO,
} from "@/lib/api";

type PasoUI =
  | "CLAVE"
  | "INSTRUCCIONES"
  | "BLOQUE"
  | "COMPLETADO";

export default function CompletarCuestionarioPage() {
  const router = useRouter();

  const [paso, setPaso] = useState<PasoUI>("CLAVE");
  const [clave, setClave] = useState("");
  const [bloqueData, setBloqueData] = useState<BloqueCuestionarioDTO | null>(null);
  const [respuestas, setRespuestas] = useState<Record<number, number>>({});
  const [faltantes, setFaltantes] = useState<number[]>([]);
  const [segundosRestantes, setSegundosRestantes] = useState<number>(0);

  // Modales y avisos
  const [errorAcceso, setErrorAcceso] = useState<string | null>(null);
  const [modalCaducado, setModalCaducado] = useState<string | null>(null);
  const [modalTiempoAgotado, setModalTiempoAgotado] = useState<string | null>(null);
  const [modalCancelar, setModalCancelar] = useState(false);
  const [cargando, setCargando] = useState(false);

  function serializarRespuestas(): RespuestaPreguntaDTO[] {
    if (!bloqueData) return [];
    return bloqueData.preguntas.map((p) => ({
      preguntaId: p.id,
      opcionId: respuestas[p.id] ?? null,
    }));
  }

  async function manejarTiempoAgotado() {
    if (!bloqueData) return;
    try {
      await cuestionarioApi.guardarParcial(
        clave,
        bloqueData.bloqueActual,
        serializarRespuestas(),
        true
      );
    } finally {
      setModalTiempoAgotado(
        "Se ha cumplido el tiempo máximo para completar el cuestionario. Sus respuestas han sido guardadas y el estado actual del test es Incompleto."
      );
    }
  }

  // Cronómetro activo durante la resolución de bloques
  useEffect(() => {
    if (paso !== "BLOQUE" || modalTiempoAgotado) return;

    const timer = setInterval(() => {
      setSegundosRestantes((prev) => {
        if (prev <= 1) {
          clearInterval(timer);
          void manejarTiempoAgotado();
          return 0;
        }
        return prev - 1;
      });
    }, 1000);

    return () => clearInterval(timer);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [paso, modalTiempoAgotado, bloqueData]);

  function cargarBloqueEnEstado(data: BloqueCuestionarioDTO) {
    setBloqueData(data);
    setSegundosRestantes(data.segundosRestantes);
    setFaltantes([]);
    const iniciales: Record<number, number> = {};
    for (const p of data.preguntas) {
      if (p.opcionSeleccionadaId !== null) {
        iniciales[p.id] = p.opcionSeleccionadaId;
      }
    }
    setRespuestas(iniciales);
  }

  async function handleIngresarClave(e: React.FormEvent) {
    e.preventDefault();
    setCargando(true);
    setErrorAcceso(null);

    try {
      const data = await cuestionarioApi.validarClave(clave);
      cargarBloqueEnEstado(data);
      setPaso("INSTRUCCIONES");
    } catch (err: unknown) {
      const eObj = err as { code?: string; message?: string };
      if (eObj.code === "CADUCADO") {
        setModalCaducado(
          eObj.message ??
            "El tiempo máximo permitido para iniciar este cuestionario ha expirado. El estado ha sido actualizado a Sin Contestar"
        );
      } else {
        setErrorAcceso(eObj.message ?? "La clave ingresada no existe");
      }
    } finally {
      setCargando(false);
    }
  }

  async function handleAceptarInstrucciones() {
    setCargando(true);
    try {
      const data = await cuestionarioApi.iniciar(clave);
      cargarBloqueEnEstado(data);
      setPaso("BLOQUE");
    } finally {
      setCargando(false);
    }
  }

  async function handleSiguienteBloque() {
    if (!bloqueData) return;

    const sinResponder = bloqueData.preguntas
      .filter((p) => respuestas[p.id] == null)
      .map((p) => p.id);

    if (sinResponder.length > 0) {
      setFaltantes(sinResponder);
      return;
    }

    setCargando(true);
    setFaltantes([]);

    try {
      const siguiente = await cuestionarioApi.siguienteBloque(
        clave,
        bloqueData.bloqueActual,
        serializarRespuestas()
      );
      if (siguiente.preguntas.length === 0) {
        setPaso("COMPLETADO");
      } else {
        cargarBloqueEnEstado(siguiente);
      }
    } catch (err: unknown) {
      const eObj = err as { code?: string; message?: string };
      if (eObj.code === "TIEMPO_AGOTADO") {
        setModalTiempoAgotado(
          eObj.message ??
            "Se ha cumplido el tiempo máximo para completar el cuestionario. Sus respuestas han sido guardadas y el estado actual del test es Incompleto."
        );
      } else if (eObj.code === "BLOQUE_INCOMPLETO") {
        setFaltantes(bloqueData.preguntas.filter((p) => respuestas[p.id] == null).map((p) => p.id));
      }
    } finally {
      setCargando(false);
    }
  }

  async function handleConfirmarCancelar() {
    if (bloqueData) {
      await cuestionarioApi.guardarParcial(
        clave,
        bloqueData.bloqueActual,
        serializarRespuestas(),
        false
      );
    }
    setModalCancelar(false);
    router.push("/");
  }

  const porcentajeProgreso = bloqueData
    ? Math.round((bloqueData.bloqueActual / bloqueData.totalBloques) * 100)
    : 0;

  const minutos = String(Math.floor(segundosRestantes / 60)).padStart(2, "0");
  const segundos = String(segundosRestantes % 60).padStart(2, "0");

  return (
    <main className="min-h-screen bg-slate-50 p-6 text-slate-900">
      <div className="mx-auto max-w-4xl">
        <p className="text-xs text-slate-500">Menú Principal &gt; Realizar Cuestionario</p>
        <h1 className="mt-1 text-2xl font-bold">Completar Cuestionario</h1>

        {paso !== "CLAVE" && (
          <button
            type="button"
            onClick={() => router.push("/")}
            className="mt-2 inline-block text-sm text-blue-600 hover:underline"
          >
            &larr; Volver
          </button>
        )}

        {/* Paso 1: Ingreso de Clave */}
        {paso === "CLAVE" && (
          <section className="mt-6 rounded-lg border bg-white p-6 shadow-sm">
            <h2 className="text-lg font-semibold">Capit@l Humano</h2>
            <p className="mt-1 text-sm text-slate-600">
              Ingrese su clave de acceso para comenzar el cuestionario
            </p>

            <form onSubmit={handleIngresarClave} className="mt-4 space-y-4">
              <div>
                <label htmlFor="claveAcceso" className="block text-sm font-medium">
                  Clave de Acceso
                </label>
                <input
                  id="claveAcceso"
                  type="text"
                  maxLength={8}
                  value={clave}
                  onChange={(e) => setClave(e.target.value.replace(/[^A-Za-z0-9]/g, ""))}
                  placeholder="Ej. A8X9F2M1"
                  className="mt-1 w-full max-w-xs rounded border border-slate-300 px-3 py-2 uppercase"
                />
                <p className="mt-1 text-xs text-slate-500">
                  Formato: 8 caracteres alfanuméricos
                </p>
              </div>

              <button
                type="submit"
                disabled={cargando}
                className="rounded bg-blue-600 px-5 py-2 text-sm font-semibold text-white hover:bg-blue-700 disabled:opacity-50"
              >
                {cargando ? "VALIDANDO..." : "INGRESAR"}
              </button>
            </form>

            <p className="mt-4 text-xs text-slate-500">
              ¿No tienes una clave? Contacta con la consultora
            </p>
          </section>
        )}

        {/* Paso 2: Instrucciones */}
        {paso === "INSTRUCCIONES" && bloqueData && (
          <section className="mt-6 rounded-lg border bg-white p-6 shadow-sm">
            <h2 className="text-lg font-semibold">Instrucciones del Cuestionario</h2>
            <div className="mt-4 space-y-3 text-sm text-slate-700">
              <p>
                Bienvenido al módulo de evaluación. Por favor, lea detenidamente las siguientes
                instrucciones antes de comenzar a responder las preguntas. Este cuestionario ha
                sido diseñado para evaluar sus competencias y habilidades en relación con los
                requerimientos actuales de la organización.
              </p>
              <p>
                Tenga en cuenta que dispondrá de un tiempo límite para completar todas las
                secciones. Asegúrese de encontrarse en un ambiente libre de distracciones. Una vez
                que inicie, no podrá pausar el temporizador.
              </p>
              <p>
                Para cada pregunta, seleccione la opción que mejor represente su situación o
                conocimiento. Si tiene alguna duda técnica durante la realización del cuestionario,
                puede contactar al equipo de soporte de Capit@l Humano.
              </p>
            </div>

            <div className="mt-6 flex justify-end gap-3">
              <button
                type="button"
                onClick={() => router.push("/")}
                className="rounded border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-100"
              >
                CANCELAR
              </button>
              <button
                type="button"
                disabled={cargando}
                onClick={handleAceptarInstrucciones}
                className="rounded bg-blue-600 px-5 py-2 text-sm font-semibold text-white hover:bg-blue-700 disabled:opacity-50"
              >
                ACEPTAR &rarr;
              </button>
            </div>
          </section>
        )}

        {/* Paso 3: Bloque de Preguntas */}
        {paso === "BLOQUE" && bloqueData && (
          <section className="mt-6 space-y-4">
            {bloqueData.retomado && (
              <div className="rounded border border-emerald-300 bg-emerald-50 px-4 py-2 text-sm text-emerald-800">
                Bienvenido de nuevo. Se ha retomado el cuestionario desde el último bloque guardado
              </div>
            )}

            <div className="rounded-lg border bg-white p-4 shadow-sm">
              <div className="flex items-center justify-between text-sm font-medium">
                <span>Progreso de la evaluación</span>
                <span>
                  Paso {bloqueData.bloqueActual} de {bloqueData.totalBloques} &bull;{" "}
                  {minutos}:{segundos}
                </span>
              </div>
              <div className="mt-2 h-2 w-full overflow-hidden rounded bg-slate-200">
                <div
                  className="h-full bg-blue-600 transition-all"
                  style={{ width: `${porcentajeProgreso}%` }}
                />
              </div>
            </div>

            {faltantes.length > 0 && (
              <div className="rounded border border-red-300 bg-red-50 px-4 py-3 text-sm text-red-700">
                Atención: No puede avanzar al siguiente bloque hasta haber respondido todas las
                preguntas
              </div>
            )}

            <div className="space-y-4 rounded-lg border bg-white p-6 shadow-sm">
              {bloqueData.preguntas.map((pregunta) => {
                const esFaltante = faltantes.includes(pregunta.id);
                return (
                  <div
                    key={pregunta.id}
                    className={`rounded border p-4 ${
                      esFaltante ? "border-red-400 bg-red-50/40" : "border-slate-200"
                    }`}
                  >
                    <p className="font-medium">
                      {pregunta.numero}. {pregunta.enunciado}
                    </p>
                    <div className="mt-3 space-y-2">
                      {pregunta.opciones.map((op) => (
                        <label
                          key={op.id}
                          className="flex cursor-pointer items-center gap-2 text-sm text-slate-700"
                        >
                          <input
                            type="radio"
                            name={`pregunta-${pregunta.id}`}
                            checked={respuestas[pregunta.id] === op.id}
                            onChange={() =>
                              setRespuestas((prev) => ({ ...prev, [pregunta.id]: op.id }))
                            }
                          />
                          <span>{op.texto}</span>
                        </label>
                      ))}
                    </div>
                    {esFaltante && (
                      <p className="mt-2 text-xs font-medium text-red-600">
                        Debe seleccionar una opción para continuar
                      </p>
                    )}
                  </div>
                );
              })}
            </div>

            <p className="text-xs text-slate-500">
              Una vez que avance al siguiente bloque, no podrá modificar sus respuestas anteriores.
            </p>

            <div className="flex justify-end gap-3">
              <button
                type="button"
                onClick={() => setModalCancelar(true)}
                className="rounded border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-100"
              >
                CANCELAR
              </button>
              <button
                type="button"
                disabled={cargando}
                onClick={handleSiguienteBloque}
                className="rounded bg-blue-600 px-5 py-2 text-sm font-semibold text-white hover:bg-blue-700 disabled:opacity-50"
              >
                SIGUIENTE &rarr;
              </button>
            </div>
          </section>
        )}

        {/* Paso 4: Finalizado */}
        {paso === "COMPLETADO" && (
          <section className="mt-6 rounded-lg border bg-white p-8 text-center shadow-sm">
            <h2 className="text-xl font-bold text-emerald-700">¡Cuestionario Completado!</h2>
            <p className="mt-2 text-sm text-slate-600">
              Tus respuestas han sido enviadas correctamente. La consultora se pondrá en contacto
              contigo para los próximos pasos del proceso de selección.
            </p>
            <button
              type="button"
              onClick={() => router.push("/")}
              className="mt-6 rounded bg-blue-600 px-6 py-2 text-sm font-semibold text-white hover:bg-blue-700"
            >
              FINALIZAR
            </button>
          </section>
        )}

        {/* Modal: Acceso Denegado */}
        {errorAcceso && (
          <div className="fixed inset-0 flex items-center justify-center bg-black/50 p-4">
            <div className="w-full max-w-md rounded-lg bg-white p-6 shadow-lg">
              <h3 className="text-lg font-bold text-red-600">Acceso Denegado</h3>
              <p className="mt-2 text-sm text-slate-700">{errorAcceso}</p>
              <div className="mt-5 flex justify-end">
                <button
                  type="button"
                  onClick={() => setErrorAcceso(null)}
                  className="rounded bg-blue-600 px-4 py-2 text-sm font-semibold text-white"
                >
                  ENTENDIDO
                </button>
              </div>
            </div>
          </div>
        )}

        {/* Modal: Cuestionario Caducado */}
        {modalCaducado && (
          <div className="fixed inset-0 flex items-center justify-center bg-black/50 p-4">
            <div className="w-full max-w-md rounded-lg bg-white p-6 shadow-lg">
              <h3 className="text-lg font-bold text-amber-600">Cuestionario Caducado</h3>
              <p className="mt-2 text-sm text-slate-700">{modalCaducado}</p>
              <div className="mt-5 flex justify-end">
                <button
                  type="button"
                  onClick={() => router.push("/")}
                  className="rounded bg-blue-600 px-4 py-2 text-sm font-semibold text-white"
                >
                  VOLVER AL MENÚ
                </button>
              </div>
            </div>
          </div>
        )}

        {/* Modal: Tiempo Agotado */}
        {modalTiempoAgotado && (
          <div className="fixed inset-0 flex items-center justify-center bg-black/50 p-4">
            <div className="w-full max-w-md rounded-lg bg-white p-6 shadow-lg">
              <h3 className="text-lg font-bold text-red-600">Tiempo Agotado</h3>
              <p className="mt-2 text-sm text-slate-700">{modalTiempoAgotado}</p>
              <div className="mt-5 flex justify-end">
                <button
                  type="button"
                  onClick={() => router.push("/")}
                  className="rounded bg-blue-600 px-4 py-2 text-sm font-semibold text-white"
                >
                  ACEPTAR
                </button>
              </div>
            </div>
          </div>
        )}

        {/* Modal: Confirmar Cancelación */}
        {modalCancelar && (
          <div className="fixed inset-0 flex items-center justify-center bg-black/50 p-4">
            <div className="w-full max-w-md rounded-lg bg-white p-6 shadow-lg">
              <h3 className="text-lg font-bold">¿Desea cancelar?</h3>
              <p className="mt-2 text-sm text-slate-700">
                Si cancela ahora, su progreso en este bloque no se guardará y saldrá del sistema.
                ¿Está seguro?
              </p>
              <div className="mt-5 flex justify-end gap-3">
                <button
                  type="button"
                  onClick={() => setModalCancelar(false)}
                  className="rounded border border-slate-300 px-4 py-2 text-sm font-medium"
                >
                  NO, CONTINUAR
                </button>
                <button
                  type="button"
                  onClick={handleConfirmarCancelar}
                  className="rounded bg-red-600 px-4 py-2 text-sm font-semibold text-white"
                >
                  SÍ, CANCELAR
                </button>
              </div>
            </div>
          </div>
        )}
      </div>
    </main>
  );
}