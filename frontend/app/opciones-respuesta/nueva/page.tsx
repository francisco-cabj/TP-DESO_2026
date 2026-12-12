"use client";

import { Suspense, useEffect, useId, useRef, useState, FormEvent } from "react";
import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import { crearOpcionRespuesta } from "../../../lib/api";
import { aMayusculas, emitirAlertaSonora, obtenerErrores } from "../../../lib/formulario";
import { MensajesError } from "../../../components/MensajesError";
import { DialogoConfirmacion } from "../../../components/DialogoConfirmacion";
import { ReiniciarAlSalir } from "../../../components/ReiniciarAlSalir";

const MAX_NOMBRE = 150;
const MAX_DESCRIPCION = 500;

interface FilaOpcion {
  clave: number;
  orden: string;
  descripcion: string;
}

const CLASE_INPUT =
  "w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 placeholder:text-slate-400 focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20";

/** CU 029 - Dar de alta opción de respuesta. */
function NuevaOpcionContenido() {
  const router = useRouter();
  const nombreRecibido = useSearchParams().get("nombre");
  const idBase = useId();

  const siguienteClave = useRef(3);
  const nombreRef = useRef<HTMLInputElement>(null);
  const pedirFocoEnNombre = useRef(false);
  const descripcionesRef = useRef(new Map<number, HTMLInputElement>());

  const [nombre, setNombre] = useState("");
  const [descripcion, setDescripcion] = useState("");
  const [filas, setFilas] = useState<FilaOpcion[]>([
    { clave: 1, orden: "1", descripcion: "" },
    { clave: 2, orden: "2", descripcion: "" },
  ]);
  const [claveConFoco, setClaveConFoco] = useState<number | null>(null);
  const [guardando, setGuardando] = useState(false);
  const [errores, setErrores] = useState<string[]>([]);
  const [mensajeExito, setMensajeExito] = useState<string | null>(null);

  useEffect(() => {
    nombreRef.current?.focus();
  }, []);

  useEffect(() => {
    if (claveConFoco !== null) {
      descripcionesRef.current.get(claveConFoco)?.focus();
    }
  }, [claveConFoco]);

  // Corre después del efecto del diálogo, que ya cerró el modal y devolvió el foco.
  useEffect(() => {
    if (mensajeExito === null && pedirFocoEnNombre.current) {
      pedirFocoEnNombre.current = false;
      nombreRef.current?.focus();
    }
  }, [mensajeExito]);

  const hrefVolver =
    nombreRecibido === null
      ? "/opciones-respuesta"
      : `/opciones-respuesta?nombre=${encodeURIComponent(nombreRecibido)}`;

  function actualizarFila(clave: number, cambios: Partial<FilaOpcion>) {
    setFilas((actuales) => actuales.map((f) => (f.clave === clave ? { ...f, ...cambios } : f)));
  }

  function agregarFila() {
    const maximo = filas.reduce((max, f) => {
      const n = Number(f.orden);
      return f.orden.trim() !== "" && Number.isFinite(n) ? Math.max(max, n) : max;
    }, 0);
    const clave = siguienteClave.current++;
    setFilas((actuales) => [...actuales, { clave, orden: String(maximo + 1), descripcion: "" }]);
    setClaveConFoco(clave);
  }

  function quitarFila(clave: number) {
    setFilas((actuales) => actuales.filter((f) => f.clave !== clave));
  }

  async function handleSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    if (guardando) return;
    setErrores([]);
    setGuardando(true);
    try {
      const respuesta = await crearOpcionRespuesta({
        nombre,
        descripcion,
        opciones: filas.map((f) => ({
          orden: f.orden.trim() === "" ? null : Number(f.orden),
          descripcion: f.descripcion,
        })),
      });
      setMensajeExito(respuesta.mensaje);
    } catch (err) {
      setErrores(
        obtenerErrores(err, "Ocurrió un error inesperado al registrar la opción de respuesta.")
      );
      emitirAlertaSonora();
      setGuardando(false);
    }
  }

  function cargarOtra() {
    setNombre("");
    setDescripcion("");
    siguienteClave.current = 3;
    setFilas([
      { clave: 1, orden: "1", descripcion: "" },
      { clave: 2, orden: "2", descripcion: "" },
    ]);
    setClaveConFoco(null);
    setErrores([]);
    setMensajeExito(null);
    setGuardando(false);
    pedirFocoEnNombre.current = true;
  }

  function terminar() {
    router.push(`/opciones-respuesta?nombre=${encodeURIComponent(nombreRecibido ?? "")}`);
  }

  return (
    <div className="max-w-3xl mx-auto space-y-6">
      <div>
        <span className="text-xs font-mono font-semibold text-blue-700 bg-blue-50 px-2 py-0.5 rounded">
          CU 029
        </span>
        <h1 className="mt-1 text-2xl font-bold text-slate-900">Dar de Alta Opción de Respuesta</h1>
        <p className="text-sm text-slate-600">
          Completá los datos y cargá al menos dos opciones con su orden de visualización.
        </p>
      </div>

      <form
        noValidate
        onSubmit={handleSubmit}
        className="bg-white border border-slate-200 rounded-xl p-6 shadow-sm space-y-6"
      >
        <div className="space-y-4">
          <div>
            <label htmlFor={`${idBase}-nombre`} className="block text-xs font-medium text-slate-700 mb-1">
              Nombre *
            </label>
            <input
              id={`${idBase}-nombre`}
              ref={nombreRef}
              type="text"
              value={nombre}
              onChange={(e) => setNombre(aMayusculas(e.target))}
              className={CLASE_INPUT}
            />
            <p className="mt-1 text-right text-xs text-slate-500">
              {nombre.length}/{MAX_NOMBRE}
            </p>
          </div>

          <div>
            <label
              htmlFor={`${idBase}-descripcion`}
              className="block text-xs font-medium text-slate-700 mb-1"
            >
              Descripción *
            </label>
            <textarea
              id={`${idBase}-descripcion`}
              rows={3}
              value={descripcion}
              onChange={(e) => setDescripcion(aMayusculas(e.target))}
              className={CLASE_INPUT}
            />
            <p className="mt-1 text-right text-xs text-slate-500">
              {descripcion.length}/{MAX_DESCRIPCION}
            </p>
          </div>
        </div>

        <div className="space-y-3">
          <h2 className="text-base font-semibold text-slate-900 border-b border-slate-100 pb-2">
            Lista de Opciones *
          </h2>

          <div className="border border-slate-200 rounded-lg overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead>
                <tr className="bg-slate-50 border-b border-slate-200 text-xs font-semibold uppercase text-slate-600">
                  <th className="py-2.5 px-3 w-40">Orden de visualización</th>
                  <th className="py-2.5 px-3">Descripción</th>
                  <th className="py-2.5 px-3 text-right w-24">Quitar</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-200">
                {filas.map((fila, idx) => (
                  <tr key={fila.clave}>
                    <td className="py-2 px-3 align-top">
                      <input
                        type="text"
                        inputMode="numeric"
                        aria-label={`Orden de visualización de la opción ${idx + 1}`}
                        value={fila.orden}
                        onChange={(e) =>
                          actualizarFila(fila.clave, { orden: e.target.value.replace(/\D/g, "").slice(0, 4) })
                        }
                        className={CLASE_INPUT}
                      />
                    </td>
                    <td className="py-2 px-3 align-top">
                      <input
                        ref={(el) => {
                          if (el) descripcionesRef.current.set(fila.clave, el);
                          else descripcionesRef.current.delete(fila.clave);
                        }}
                        type="text"
                        aria-label={`Descripción de la opción ${idx + 1}`}
                        value={fila.descripcion}
                        onChange={(e) =>
                          actualizarFila(fila.clave, { descripcion: aMayusculas(e.target) })
                        }
                        className={CLASE_INPUT}
                      />
                      <p className="mt-1 text-right text-xs text-slate-500">
                        {fila.descripcion.length}/{MAX_DESCRIPCION}
                      </p>
                    </td>
                    <td className="py-2 px-3 text-right align-top">
                      <button
                        type="button"
                        aria-label={`Quitar la opción ${idx + 1}`}
                        onClick={() => quitarFila(fila.clave)}
                        className="rounded-md px-2 py-2 text-xs font-medium text-red-600 hover:text-red-800"
                      >
                        Quitar
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <button
            type="button"
            onClick={agregarFila}
            className="rounded-lg bg-slate-800 px-3 py-2 text-sm font-medium text-white hover:bg-slate-700 transition-colors"
          >
            Agregar opción
          </button>
        </div>

        <div className="space-y-3 pt-4 border-t border-slate-100">
          <MensajesError errores={errores} />
          <div className="flex items-center justify-end gap-3">
            <Link
              href={hrefVolver}
              className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 transition-colors"
            >
              Cancelar
            </Link>
            <button
              type="submit"
              disabled={guardando}
              className="rounded-lg bg-blue-600 px-5 py-2 text-sm font-medium text-white shadow-sm hover:bg-blue-700 disabled:opacity-50 transition-colors"
            >
              {guardando ? "Guardando..." : "Aceptar"}
            </button>
          </div>
        </div>
      </form>

      <DialogoConfirmacion
        abierto={mensajeExito !== null}
        mensaje={mensajeExito ?? ""}
        onSi={cargarOtra}
        onNo={terminar}
      />
    </div>
  );
}

export default function NuevaOpcionRespuestaPage() {
  return (
    <ReiniciarAlSalir>
      <Suspense fallback={null}>
        <NuevaOpcionContenido />
      </Suspense>
    </ReiniciarAlSalir>
  );
}
