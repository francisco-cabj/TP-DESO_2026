import { useEffect, useId, useRef, useState } from "react";
import {
  crearPregunta,
  listarCompetencias,
  listarFactoresPorCompetencia,
  type CompetenciaDTO,
  type FactorDTO,
} from "../../../lib/api";
import { obtenerErrores } from "../../../lib/formulario";
import { DialogoConfirmacion } from "../../../components/DialogoConfirmacion";
import {
  BloqueError, CLASE_INPUT, CLASE_LABEL, ERROR_CONEXION, FormularioPregunta, type DatosPregunta,
} from "../FormularioPregunta";

/** CU 021 - Dar de alta pregunta. */
export function FormularioAltaPregunta({ onSalir }: {
  onSalir: (ultimoNombreCreado: string | null) => void;
}) {
  const idBase = useId();
  // Si se carga más de una pregunta, al cancelar la siguiente también se actualiza la grilla.
  const [ultimoNombreCreado, setUltimoNombreCreado] = useState<string | null>(null);

  const competenciaRef = useRef<HTMLSelectElement>(null);
  const pedirFocoEnCompetencia = useRef(false);
  const ultimaPeticionFactores = useRef(0);

  const [competencias, setCompetencias] = useState<CompetenciaDTO[]>([]);
  const [errorCompetencias, setErrorCompetencias] = useState<string[]>([]);
  const [factores, setFactores] = useState<FactorDTO[]>([]);
  const [cargandoFactores, setCargandoFactores] = useState(false);
  const [errorFactores, setErrorFactores] = useState<string[]>([]);
  const [idCompetencia, setIdCompetencia] = useState("");
  const [idFactor, setIdFactor] = useState("");
  const [mensajeExito, setMensajeExito] = useState<string | null>(null);
  const [intentoCompetencias, setIntentoCompetencias] = useState(0);
  const [numeroAlta, setNumeroAlta] = useState(0);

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

  async function guardar(datos: DatosPregunta) {
    const respuesta = await crearPregunta({
      ...datos,
      idCompetencia: idCompetencia === "" ? null : Number(idCompetencia),
      idFactor: idFactor === "" ? null : Number(idFactor),
    });
    setUltimoNombreCreado(respuesta.pregunta.nombre);
    setMensajeExito(respuesta.mensaje);
  }

  function cargarOtra() {
    ultimaPeticionFactores.current++;
    setIdCompetencia("");
    setIdFactor("");
    setFactores([]);
    setCargandoFactores(false);
    setErrorFactores([]);
    setNumeroAlta((n) => n + 1);
    setMensajeExito(null);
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

      <FormularioPregunta key={numeroAlta} onGuardar={guardar} onCancelar={() => onSalir(ultimoNombreCreado)}>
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
      </FormularioPregunta>

      <DialogoConfirmacion
        abierto={mensajeExito !== null}
        mensaje={mensajeExito ?? ""}
        onSi={cargarOtra}
        onNo={() => onSalir(ultimoNombreCreado)}
      />
    </div>
  );
}
