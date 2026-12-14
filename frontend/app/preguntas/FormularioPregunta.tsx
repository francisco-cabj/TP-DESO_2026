import { useEffect, useId, useRef, useState, type ReactNode, type SubmitEvent } from "react";
import {
  buscarOpcionesRespuesta,
  type AltaPreguntaRequestDTO,
  type ConjuntoOpcionesDTO,
  type PreguntaDTO,
} from "../../lib/api";
import { aMayusculas, emitirAlertaSonora, obtenerErrores } from "../../lib/formulario";
import { MensajesError } from "../../components/MensajesError";

const MAX_NOMBRE = 150;
const MAX_ENUNCIADO = 1000;
const MAX_DESCRIPCION = 500;
const PUNTAJE_TOTAL = 10;
const ESCALA_DECIMAL = 10000;
export const ERROR_CONEXION = "No se pudo conectar con el servidor. Verificá que el backend esté activo.";

export const CLASE_INPUT =
  "w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 placeholder:text-slate-400 focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20 disabled:bg-slate-100 disabled:text-slate-400";
export const CLASE_LABEL = "block text-xs font-medium text-slate-700 mb-1";

/** Conserva el signo para que un puntaje negativo pueda validarse. */
function limpiarDecimal(texto: string): string {
  let separadorUsado = false;
  let resultado = "";
  for (const c of texto) {
    if ((c >= "0" && c <= "9") || (c === "-" && resultado === "")) {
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
export function BloqueError({ errores, onReintentar }: { errores: string[]; onReintentar: () => void }) {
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

export type DatosPregunta = Pick<AltaPreguntaRequestDTO,
  "nombre" | "enunciado" | "descripcion" | "idConjuntoOpciones" | "ponderaciones"
>;

interface FormularioPreguntaProps {
  children: ReactNode;
  pregunta?: PreguntaDTO;
  onGuardar: (datos: DatosPregunta) => Promise<void>;
  onCancelar: () => void;
}

function puntajesIniciales(pregunta?: PreguntaDTO): Record<number, string> {
  return Object.fromEntries(pregunta?.opciones.map((o) => [o.orden, String(o.puntaje)]) ?? []);
}

/** Campos comunes de alta y modificación. Cada pantalla aporta la competencia y el factor. */
export function FormularioPregunta({ children, pregunta, onGuardar, onCancelar }: FormularioPreguntaProps) {
  const idBase = useId();
  const nombreRef = useRef<HTMLInputElement>(null);
  const [nombre, setNombre] = useState(pregunta?.nombre ?? "");
  const [enunciado, setEnunciado] = useState(pregunta?.enunciado ?? "");
  const [descripcion, setDescripcion] = useState(pregunta?.descripcion ?? "");
  const [idConjunto, setIdConjunto] = useState(String(pregunta?.idConjuntoOpciones ?? ""));
  const [ponderaciones, setPonderaciones] = useState(() => puntajesIniciales(pregunta));
  const [conjuntos, setConjuntos] = useState<ConjuntoOpcionesDTO[]>([]);
  const [errorConjuntos, setErrorConjuntos] = useState<string[]>([]);
  const [cargandoConjuntos, setCargandoConjuntos] = useState(true);
  const [intentoConjuntos, setIntentoConjuntos] = useState(0);
  const [guardando, setGuardando] = useState(false);
  const [errores, setErrores] = useState<string[]>([]);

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
      })
      .finally(() => {
        if (activo) setCargandoConjuntos(false);
      });
    return () => {
      activo = false;
    };
  }, [intentoConjuntos]);

  useEffect(() => {
    if (pregunta) nombreRef.current?.focus();
  }, [pregunta]);

  function handleCambioConjunto(id: string) {
    setIdConjunto(id);
    setPonderaciones(id === String(pregunta?.idConjuntoOpciones) ? puntajesIniciales(pregunta) : {});
  }

  const conjunto = conjuntos.find((c) => String(c.id) === idConjunto) ?? null;
  const items = conjunto ? [...conjunto.opciones].sort((a, b) => a.orden - b.orden) : [];
  const suma = sumarPuntajes(items.map((i) => ponderaciones[i.orden] ?? ""));
  const sumaCompleta = items.length > 0 && items.every((item) => {
    const valor = parsearPuntaje(ponderaciones[item.orden] ?? "");
    return valor !== null && valor >= 0 && valor <= PUNTAJE_TOTAL;
  }) && Math.round(suma * ESCALA_DECIMAL) === PUNTAJE_TOTAL * ESCALA_DECIMAL;
  const conjuntoNoDisponible = !cargandoConjuntos && !errorConjuntos.length && idConjunto !== "" && !conjunto;

  async function handleSubmit(e: SubmitEvent<HTMLFormElement>) {
    e.preventDefault();
    if (guardando || cargandoConjuntos || errorConjuntos.length || conjuntoNoDisponible) return;
    setErrores([]);
    setGuardando(true);
    try {
      await onGuardar({
        nombre,
        enunciado,
        descripcion,
        idConjuntoOpciones: conjunto?.id ?? null,
        ponderaciones: items.map((i) => ({
          orden: i.orden,
          puntaje: parsearPuntaje(ponderaciones[i.orden] ?? ""),
        })),
      });
    } catch (err) {
      const mensajes = obtenerErrores(err, "No se pudo guardar la pregunta. Volvé a intentar.");
      setErrores(mensajes);
      emitirAlertaSonora();
      setGuardando(false);
      if (pregunta && mensajes.some((m) => m.includes("ya existe"))) {
        requestAnimationFrame(() => nombreRef.current?.focus());
      }
    }
  }

  return (
    <form noValidate onSubmit={handleSubmit} className="bg-white border border-slate-200 rounded-xl p-6 shadow-sm">
      <fieldset disabled={guardando} className="min-w-0 space-y-6">
        <div className="space-y-4">
          {children}

          <div>
            <label htmlFor={`${idBase}-nombre`} className={CLASE_LABEL}>
              Nombre de Pregunta *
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
            <label htmlFor={`${idBase}-conjunto`} className={CLASE_LABEL}>
              Opción de Respuesta *
            </label>
            <select
              id={`${idBase}-conjunto`}
              value={idConjunto}
              disabled={cargandoConjuntos || errorConjuntos.length > 0}
              onChange={(e) => handleCambioConjunto(e.target.value)}
              className={CLASE_INPUT}
            >
              <option value="">{cargandoConjuntos ? "Cargando opciones..." : "Seleccionar opción de respuesta..."}</option>
              {idConjunto && !conjunto && (
                <option value={idConjunto} disabled>{pregunta?.nombreConjuntoOpciones}</option>
              )}
              {conjuntos.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.nombre}
                </option>
              ))}
            </select>
            {conjuntoNoDisponible && (
              <p role="alert" className="mt-2 text-sm text-red-700">
                El conjunto original ya no está disponible. Seleccioná otro para continuar.
              </p>
            )}
            <BloqueError
              errores={errorConjuntos}
              onReintentar={() => {
                setCargandoConjuntos(true);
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
            <button
              type="button"
              onClick={onCancelar}
              className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 transition-colors"
            >
              Cancelar
            </button>
            <button
              type="submit"
              disabled={cargandoConjuntos || errorConjuntos.length > 0 || conjuntoNoDisponible}
              className="rounded-lg bg-blue-600 px-5 py-2 text-sm font-medium text-white shadow-sm hover:bg-blue-700 disabled:opacity-50 transition-colors"
            >
              {guardando ? "Guardando..." : "Aceptar"}
            </button>
          </div>
        </div>
      </fieldset>
    </form>
  );
}
