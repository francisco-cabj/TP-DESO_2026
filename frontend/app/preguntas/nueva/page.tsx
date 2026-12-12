"use client";

import { useEffect, useId, useRef, useState, FormEvent } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import {
  buscarOpcionesRespuesta,
  CompetenciaDTO,
  ConjuntoOpcionesDTO,
  crearPregunta,
  FactorDTO,
  listarCompetencias,
  listarFactoresPorCompetencia,
  TipoPregunta,
} from "../../../lib/api";
import { aMayusculas, emitirAlertaSonora, obtenerErrores } from "../../../lib/formulario";
import { MensajesError } from "../../../components/MensajesError";
import { DialogoConfirmacion } from "../../../components/DialogoConfirmacion";
import { ReiniciarAlSalir } from "../../../components/ReiniciarAlSalir";

const MAX_NOMBRE = 150;
const MAX_ENUNCIADO = 1000;
const MAX_DESCRIPCION = 500;
const PUNTAJE_TOTAL = 10;
const ESCALA_DECIMAL = 10000;
const ERROR_CONEXION = "No se pudo conectar con el servidor. Verificá que el backend esté activo.";

const TIPOS: { valor: TipoPregunta; etiqueta: string }[] = [
  { valor: "OPCION_MULTIPLE", etiqueta: "Opción múltiple" },
  { valor: "VERDADERO_FALSO", etiqueta: "Verdadero / Falso" },
  { valor: "ESCALA", etiqueta: "Escala" },
];

const CLASE_INPUT =
  "w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 placeholder:text-slate-400 focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20 disabled:bg-slate-100 disabled:text-slate-400";
const CLASE_LABEL = "block text-xs font-medium text-slate-700 mb-1";

/** Deja solo dígitos y un único separador decimal (coma o punto). */
function limpiarDecimal(texto: string): string {
  let separadorUsado = false;
  let resultado = "";
  for (const c of texto) {
    if (c >= "0" && c <= "9") {
      resultado += c;
    } else if ((c === "," || c === ".") && !separadorUsado) {
      separadorUsado = true;
      resultado += c;
    }
  }
  return resultado;
}

function parsearPuntaje(texto: string): number | null {
  if (texto.trim() === "") return null;
  const n = Number(texto.replace(",", "."));
  return Number.isFinite(n) ? n : null;
}

/** Suma en décimas de milésima para evitar restos de punto flotante. */
function sumarPuntajes(textos: string[]): number {
  const total = textos.reduce((acc, t) => {
    const n = parsearPuntaje(t);
    return n === null ? acc : acc + Math.round(n * ESCALA_DECIMAL);
  }, 0);
  return total / ESCALA_DECIMAL;
}

function formatearSuma(valor: number): string {
  return String(Number(valor.toFixed(4)));
}

function BloqueError({ errores, onReintentar }: { errores: string[]; onReintentar: () => void }) {
  if (errores.length === 0) return null;
  return (
    <div className="mt-2 space-y-2">
      <MensajesError errores={errores} titulo="No se pudo cargar la información:" />
      <button
        type="button"
        onClick={onReintentar}
        className="rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-50 transition-colors"
      >
        Reintentar
      </button>
    </div>
  );
}

/** CU 021 - Dar de alta pregunta. */
function NuevaPreguntaContenido() {
  const idBase = useId();
  const router = useRouter();

  const competenciaRef = useRef<HTMLSelectElement>(null);
  const pedirFocoEnCompetencia = useRef(false);
  const ultimaPeticionFactores = useRef(0);

  const [competencias, setCompetencias] = useState<CompetenciaDTO[]>([]);
  const [errorCompetencias, setErrorCompetencias] = useState<string[]>([]);
  const [factores, setFactores] = useState<FactorDTO[]>([]);
  const [cargandoFactores, setCargandoFactores] = useState(false);
  const [errorFactores, setErrorFactores] = useState<string[]>([]);
  const [conjuntos, setConjuntos] = useState<ConjuntoOpcionesDTO[]>([]);
  const [errorConjuntos, setErrorConjuntos] = useState<string[]>([]);

  const [idCompetencia, setIdCompetencia] = useState("");
  const [idFactor, setIdFactor] = useState("");
  const [nombre, setNombre] = useState("");
  const [enunciado, setEnunciado] = useState("");
  const [descripcion, setDescripcion] = useState("");
  const [tipo, setTipo] = useState<TipoPregunta>("OPCION_MULTIPLE");
  const [idConjunto, setIdConjunto] = useState("");
  const [ponderaciones, setPonderaciones] = useState<Record<number, string>>({});

  const [guardando, setGuardando] = useState(false);
  const [errores, setErrores] = useState<string[]>([]);
  const [mensajeExito, setMensajeExito] = useState<string | null>(null);

  const [intentoCompetencias, setIntentoCompetencias] = useState(0);
  const [intentoConjuntos, setIntentoConjuntos] = useState(0);

  useEffect(() => {
    let activo = true;
    listarCompetencias()
      .then((data) => {
        if (!activo) return;
        setCompetencias(data);
        setErrorCompetencias([]);
      })
      .catch((err) => {
        if (activo) setErrorCompetencias(obtenerErrores(err, ERROR_CONEXION));
      });
    return () => {
      activo = false;
    };
  }, [intentoCompetencias]);

  useEffect(() => {
    let activo = true;
    buscarOpcionesRespuesta()
      .then((data) => {
        if (!activo) return;
        setConjuntos(data);
        setErrorConjuntos([]);
      })
      .catch((err) => {
        if (activo) setErrorConjuntos(obtenerErrores(err, ERROR_CONEXION));
      });
    return () => {
      activo = false;
    };
  }, [intentoConjuntos]);

  useEffect(() => {
    competenciaRef.current?.focus();
  }, []);

  // Corre después del efecto del diálogo, que ya cerró el modal y devolvió el foco.
  useEffect(() => {
    if (mensajeExito === null && pedirFocoEnCompetencia.current) {
      pedirFocoEnCompetencia.current = false;
      competenciaRef.current?.focus();
    }
  }, [mensajeExito]);

  async function cargarFactores(id: string) {
    const peticion = ++ultimaPeticionFactores.current;
    setFactores([]);
    setErrorFactores([]);
    if (id === "") {
      setCargandoFactores(false);
      return;
    }
    setCargandoFactores(true);
    try {
      const data = await listarFactoresPorCompetencia(Number(id));
      if (peticion === ultimaPeticionFactores.current) setFactores(data);
    } catch (err) {
      if (peticion === ultimaPeticionFactores.current) {
        setErrorFactores(obtenerErrores(err, ERROR_CONEXION));
      }
    } finally {
      if (peticion === ultimaPeticionFactores.current) setCargandoFactores(false);
    }
  }

  function handleCambioCompetencia(id: string) {
    setIdCompetencia(id);
    setIdFactor("");
    void cargarFactores(id);
  }

  function handleCambioConjunto(id: string) {
    setIdConjunto(id);
    setPonderaciones({});
  }

  const conjunto = conjuntos.find((c) => String(c.id) === idConjunto) ?? null;
  const items = conjunto ? [...conjunto.opciones].sort((a, b) => a.orden - b.orden) : [];
  const suma = sumarPuntajes(items.map((i) => ponderaciones[i.orden] ?? ""));
  const sumaCompleta = Math.round(suma * ESCALA_DECIMAL) === PUNTAJE_TOTAL * ESCALA_DECIMAL;

  async function handleSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    if (guardando) return;
    setErrores([]);
    setGuardando(true);
    try {
      const respuesta = await crearPregunta({
        idCompetencia: idCompetencia === "" ? null : Number(idCompetencia),
        idFactor: idFactor === "" ? null : Number(idFactor),
        nombre,
        enunciado,
        descripcion,
        tipo,
        idConjuntoOpciones: idConjunto === "" ? null : Number(idConjunto),
        ponderaciones: items.map((i) => ({
          orden: i.orden,
          puntaje: parsearPuntaje(ponderaciones[i.orden] ?? ""),
        })),
      });
      setMensajeExito(respuesta.mensaje);
    } catch (err) {
      setErrores(obtenerErrores(err, "Ocurrió un error inesperado al registrar la pregunta."));
      emitirAlertaSonora();
      setGuardando(false);
    }
  }

  function cargarOtra() {
    ultimaPeticionFactores.current++;
    setIdCompetencia("");
    setIdFactor("");
    setFactores([]);
    setCargandoFactores(false);
    setErrorFactores([]);
    setNombre("");
    setEnunciado("");
    setDescripcion("");
    setTipo("OPCION_MULTIPLE");
    setIdConjunto("");
    setPonderaciones({});
    setErrores([]);
    setMensajeExito(null);
    setGuardando(false);
    pedirFocoEnCompetencia.current = true;
  }

  return (
    <div className="max-w-3xl mx-auto space-y-6">
      <div>
        <span className="text-xs font-mono font-semibold text-blue-700 bg-blue-50 px-2 py-0.5 rounded">
          CU 021
        </span>
        <h1 className="mt-1 text-2xl font-bold text-slate-900">Dar de Alta Pregunta</h1>
        <p className="text-sm text-slate-600">
          Elegí el factor, escribí la pregunta y ponderá cada opción de respuesta.
        </p>
      </div>

      <form
        noValidate
        onSubmit={handleSubmit}
        className="bg-white border border-slate-200 rounded-xl p-6 shadow-sm space-y-6"
      >
        <div className="space-y-4">
          <div>
            <label htmlFor={`${idBase}-competencia`} className={CLASE_LABEL}>
              Competencia *
            </label>
            <select
              id={`${idBase}-competencia`}
              ref={competenciaRef}
              value={idCompetencia}
              onChange={(e) => handleCambioCompetencia(e.target.value)}
              className={CLASE_INPUT}
            >
              <option value="">Seleccionar competencia...</option>
              {competencias.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.nombre}
                </option>
              ))}
            </select>
            <BloqueError
              errores={errorCompetencias}
              onReintentar={() => {
                setErrorCompetencias([]);
                setIntentoCompetencias((n) => n + 1);
              }}
            />
          </div>

          <div>
            <label htmlFor={`${idBase}-factor`} className={CLASE_LABEL}>
              Factor *
            </label>
            <select
              id={`${idBase}-factor`}
              value={idFactor}
              disabled={idCompetencia === "" || cargandoFactores}
              onChange={(e) => setIdFactor(e.target.value)}
              className={CLASE_INPUT}
            >
              <option value="">
                {cargandoFactores ? "Cargando factores..." : "Seleccionar factor..."}
              </option>
              {factores.map((f) => (
                <option key={f.id} value={f.id}>
                  {f.nombre}
                </option>
              ))}
            </select>
            {cargandoFactores && (
              <p role="status" className="mt-1 text-xs text-slate-500">
                Cargando factores...
              </p>
            )}
            {!cargandoFactores &&
              idCompetencia !== "" &&
              errorFactores.length === 0 &&
              factores.length === 0 && (
                <p className="mt-1 text-xs text-amber-700">
                  La competencia seleccionada no tiene factores registrados.
                </p>
              )}
            <BloqueError errores={errorFactores} onReintentar={() => void cargarFactores(idCompetencia)} />
          </div>

          <div>
            <label htmlFor={`${idBase}-nombre`} className={CLASE_LABEL}>
              Nombre de Pregunta *
            </label>
            <input
              id={`${idBase}-nombre`}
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
            <label htmlFor={`${idBase}-enunciado`} className={CLASE_LABEL}>
              Pregunta *
            </label>
            <textarea
              id={`${idBase}-enunciado`}
              rows={3}
              value={enunciado}
              onChange={(e) => setEnunciado(aMayusculas(e.target))}
              className={CLASE_INPUT}
            />
            <p className="mt-1 text-right text-xs text-slate-500">
              {enunciado.length}/{MAX_ENUNCIADO}
            </p>
          </div>

          <div>
            <label htmlFor={`${idBase}-descripcion`} className={CLASE_LABEL}>
              Descripción (Opcional)
            </label>
            <textarea
              id={`${idBase}-descripcion`}
              rows={2}
              value={descripcion}
              onChange={(e) => setDescripcion(aMayusculas(e.target))}
              className={CLASE_INPUT}
            />
            <p className="mt-1 text-right text-xs text-slate-500">
              {descripcion.length}/{MAX_DESCRIPCION}
            </p>
          </div>

          <div>
            <label htmlFor={`${idBase}-tipo`} className={CLASE_LABEL}>
              Tipo de pregunta
            </label>
            <select
              id={`${idBase}-tipo`}
              value={tipo}
              onChange={(e) => setTipo(e.target.value as TipoPregunta)}
              className={CLASE_INPUT}
            >
              {TIPOS.map((t) => (
                <option key={t.valor} value={t.valor}>
                  {t.etiqueta}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label htmlFor={`${idBase}-conjunto`} className={CLASE_LABEL}>
              Opción de Respuesta *
            </label>
            <select
              id={`${idBase}-conjunto`}
              value={idConjunto}
              onChange={(e) => handleCambioConjunto(e.target.value)}
              className={CLASE_INPUT}
            >
              <option value="">Seleccionar opción de respuesta...</option>
              {conjuntos.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.nombre}
                </option>
              ))}
            </select>
            <BloqueError
              errores={errorConjuntos}
              onReintentar={() => {
                setErrorConjuntos([]);
                setIntentoConjuntos((n) => n + 1);
              }}
            />
          </div>
        </div>

        {conjunto && (
          <div className="space-y-3">
            <h2 className="text-base font-semibold text-slate-900 border-b border-slate-100 pb-2">
              Ponderación de las opciones
            </h2>
            <div className="border border-slate-200 rounded-lg overflow-x-auto">
              <table className="w-full text-left text-sm">
                <thead>
                  <tr className="bg-slate-50 border-b border-slate-200 text-xs font-semibold uppercase text-slate-600">
                    <th className="py-2.5 px-3 w-20">Orden</th>
                    <th className="py-2.5 px-3">Descripción</th>
                    <th className="py-2.5 px-3 w-36">Ponderación</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-200">
                  {items.map((item) => (
                    <tr key={item.orden}>
                      <td className="py-2 px-3 text-slate-700">{item.orden}</td>
                      <td className="py-2 px-3 text-slate-800">{item.descripcion}</td>
                      <td className="py-2 px-3">
                        <input
                          type="text"
                          inputMode="decimal"
                          aria-label={`Ponderación de la opción ${item.orden}`}
                          value={ponderaciones[item.orden] ?? ""}
                          onChange={(e) =>
                            setPonderaciones((actuales) => ({
                              ...actuales,
                              [item.orden]: limpiarDecimal(e.target.value),
                            }))
                          }
                          className={CLASE_INPUT}
                        />
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <p
              aria-live="polite"
              className={`text-sm font-medium ${sumaCompleta ? "text-green-700" : "text-slate-700"}`}
            >
              Suma: {formatearSuma(suma)} / {PUNTAJE_TOTAL}
              {sumaCompleta ? " (completa)" : " (debe sumar 10)"}
            </p>
          </div>
        )}

        <div className="space-y-3 pt-4 border-t border-slate-100">
          <MensajesError errores={errores} />
          <div className="flex items-center justify-end gap-3">
            <Link
              href="/"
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
        onNo={() => router.push("/")}
      />
    </div>
  );
}

export default function NuevaPreguntaPage() {
  return (
    <ReiniciarAlSalir>
      <NuevaPreguntaContenido />
    </ReiniciarAlSalir>
  );
}
