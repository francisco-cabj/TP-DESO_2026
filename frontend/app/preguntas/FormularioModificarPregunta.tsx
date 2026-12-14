import { useEffect, useState } from "react";
import { modificarPregunta, obtenerPreguntaPorId, type PreguntaDTO } from "../../lib/api";
import { obtenerErrores } from "../../lib/formulario";
import {
  BloqueError, CLASE_INPUT, CLASE_LABEL, ERROR_CONEXION, FormularioPregunta, type DatosPregunta,
} from "./FormularioPregunta";

interface Props {
  idPregunta: number;
  onSalir: (modificada: boolean) => void;
}

type Estado =
  | { fase: "cargando" }
  | { fase: "error"; errores: string[] }
  | { fase: "edicion"; pregunta: PreguntaDTO }
  | { fase: "guardada"; mensaje: string };

/** CU 022. Al cambiar de pregunta se descarta el borrador anterior. */
export function FormularioModificarPregunta(props: Props) {
  return <EdicionPregunta key={props.idPregunta} {...props} />;
}

function EdicionPregunta({ idPregunta, onSalir }: Props) {
  const [estado, setEstado] = useState<Estado>({ fase: "cargando" });
  const [intento, setIntento] = useState(0);

  useEffect(() => {
    let activo = true;
    obtenerPreguntaPorId(idPregunta)
      .then((pregunta) => {
        if (activo) setEstado({ fase: "edicion", pregunta });
      })
      .catch((err) => {
        if (activo) setEstado({ fase: "error", errores: obtenerErrores(err, ERROR_CONEXION) });
      });
    return () => {
      activo = false;
    };
  }, [idPregunta, intento]);

  async function guardar(datos: DatosPregunta) {
    const { mensaje } = await modificarPregunta(idPregunta, datos);
    setEstado({ fase: "guardada", mensaje });
  }

  return (
    <div className="max-w-3xl mx-auto space-y-6">
      <div>
        <span className="text-xs font-mono font-semibold text-blue-700 bg-blue-50 px-2 py-0.5 rounded">
          CU 022
        </span>
        <h1 className="mt-1 text-2xl font-bold text-slate-900">Modificar Pregunta</h1>
      </div>

      {(estado.fase === "cargando" || estado.fase === "error") && (
        <div className="space-y-4 rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
          {estado.fase === "cargando" ? (
            <p role="status" className="text-sm text-slate-600">Cargando pregunta…</p>
          ) : (
            <BloqueError
              errores={estado.errores}
              onReintentar={() => {
                setEstado({ fase: "cargando" });
                setIntento((n) => n + 1);
              }}
            />
          )}
          <button type="button" onClick={() => onSalir(false)} className="text-sm font-medium text-blue-700 hover:underline">
            Cancelar
          </button>
        </div>
      )}

      {estado.fase === "edicion" && (
        <FormularioPregunta pregunta={estado.pregunta} onGuardar={guardar} onCancelar={() => onSalir(false)}>
          <div className="grid gap-4 sm:grid-cols-2">
            <label className={CLASE_LABEL}>
              Competencia (solo lectura)
              <input readOnly value={estado.pregunta.nombreCompetencia} className={`${CLASE_INPUT} mt-1 read-only:bg-slate-50`} />
            </label>
            <label className={CLASE_LABEL}>
              Factor (solo lectura)
              <input readOnly value={estado.pregunta.nombreFactor} className={`${CLASE_INPUT} mt-1 read-only:bg-slate-50`} />
            </label>
          </div>
        </FormularioPregunta>
      )}

      {estado.fase === "guardada" && (
        <div className="space-y-4 rounded-xl border border-emerald-200 bg-emerald-50 p-6">
          <p role="status" className="font-medium text-emerald-900">{estado.mensaje}</p>
          <button type="button" autoFocus onClick={() => onSalir(true)}
            className="rounded-lg bg-blue-600 px-5 py-2 text-sm font-medium text-white hover:bg-blue-700">
            Volver a preguntas
          </button>
        </div>
      )}
    </div>
  );
}
