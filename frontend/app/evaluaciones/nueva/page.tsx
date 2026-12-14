"use client";

import { useEffect, useState, useCallback, FormEvent } from "react";
import Link from "next/link";
import {
  buscarCandidatosEvaluacion,
  validarCandidatosEvaluacion,
  buscarPuestos,
  validarPuestoEvaluacion,
  generarClavesEvaluacion,
  confirmarEvaluacionCandidatos,
  getUrlExportarNominaEvaluacion,
  CandidatoEvaluacionDTO,
  CandidatoBloqueadoDTO,
  PuestoDTO,
  ValidacionPuestoDTO,
  CandidatoClaveDTO,
  EvaluacionCreadaDTO,
  ApiError,
} from "../../../lib/api";

export default function EvaluarCandidatosPage() {
  const [paso, setPaso] = useState<1 | 2 | 3 | 4>(1);
  const [errores, setErrores] = useState<string[]>([]);
  const [cargando, setCargando] = useState(false);

  // Búsqueda y selección de candidatos
  const [apellidoFiltro, setApellidoFiltro] = useState("");
  const [nombreFiltro, setNombreFiltro] = useState("");
  const [nroFiltro, setNroFiltro] = useState("");
  const [disponibles, setDisponibles] = useState<CandidatoEvaluacionDTO[]>([]);
  const [seleccionados, setSeleccionados] = useState<CandidatoEvaluacionDTO[]>([]);
  const [bloqueados, setBloqueados] = useState<CandidatoBloqueadoDTO[]>([]);

  // Selección y validación de puesto
  const [puestos, setPuestos] = useState<PuestoDTO[]>([]);
  const [codigoPuestoSel, setCodigoPuestoSel] = useState("");
  const [validacionPuesto, setValidacionPuesto] = useState<ValidacionPuestoDTO | null>(null);

  // Claves de acceso y confirmación
  const [nombreEvaluacion, setNombreEvaluacion] = useState("");
  const [candidatosConClave, setCandidatosConClave] = useState<CandidatoClaveDTO[]>([]);

  // Resultado creado y exportación
  const [evaluacionCreada, setEvaluacionCreada] = useState<EvaluacionCreadaDTO | null>(null);

  const manejarError = useCallback((err: unknown) => {
    if (err instanceof ApiError) {
      setErrores(err.errores);
    } else {
      setErrores([
        "No se pudo conectar con el servidor. Verificá que el backend esté corriendo en http://localhost:8080.",
      ]);
    }
  }, []);

  const cargarCandidatosIniciales = useCallback(async () => {
    setCargando(true);
    setErrores([]);
    try {
      const lista = await buscarCandidatosEvaluacion();
      setDisponibles(lista);
    } catch (err) {
      manejarError(err);
    } finally {
      setCargando(false);
    }
  }, [manejarError]);

  const reiniciarFormulario = useCallback(() => {
    setPaso(1);
    setErrores([]);
    setApellidoFiltro("");
    setNombreFiltro("");
    setNroFiltro("");
    setSeleccionados([]);
    setBloqueados([]);
    setCodigoPuestoSel("");
    setValidacionPuesto(null);
    setNombreEvaluacion("");
    setCandidatosConClave([]);
    setEvaluacionCreada(null);
    cargarCandidatosIniciales();
  }, [cargarCandidatosIniciales]);

  useEffect(() => {
    cargarCandidatosIniciales();
  }, [cargarCandidatosIniciales]);

  useEffect(() => {
    window.addEventListener("evaluacion:reset", reiniciarFormulario);
    return () => window.removeEventListener("evaluacion:reset", reiniciarFormulario);
  }, [reiniciarFormulario]);

  async function handleBuscarCandidatos(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setCargando(true);
    setErrores([]);
    try {
      const lista = await buscarCandidatosEvaluacion({
        apellido: apellidoFiltro,
        nombre: nombreFiltro,
        nroCandidato: nroFiltro,
      });
      setDisponibles(lista);
    } catch (err) {
      manejarError(err);
    } finally {
      setCargando(false);
    }
  }

  function agregarCandidato(cand: CandidatoEvaluacionDTO) {
    if (!seleccionados.some((s) => s.nroCandidato === cand.nroCandidato)) {
      setSeleccionados((prev) => [...prev, cand]);
      setBloqueados([]);
    }
  }

  function quitarCandidato(nroCandidato: number) {
    setSeleccionados((prev) => prev.filter((c) => c.nroCandidato !== nroCandidato));
    setBloqueados((prev) => prev.filter((b) => b.nroCandidato !== nroCandidato));
  }

  function quitarTodosLosBloqueados() {
    const idsBloqueados = new Set(bloqueados.map((b) => b.nroCandidato));
    setSeleccionados((prev) => prev.filter((c) => !idsBloqueados.has(c.nroCandidato)));
    setBloqueados([]);
    setErrores([]);
  }

  async function handleValidarCandidatosYSiguiente() {
    if (seleccionados.length === 0) {
      setErrores(["Debe seleccionar uno o más candidatos para continuar."]);
      return;
    }

    setCargando(true);
    setErrores([]);
    setBloqueados([]);
    try {
      const nros = seleccionados.map((c) => c.nroCandidato);
      const validacion = await validarCandidatosEvaluacion(nros);

      if (!validacion.valido) {
        setBloqueados(validacion.candidatosBloqueados);
        setErrores([validacion.mensaje]);
        return;
      }

      const listaPuestos = await buscarPuestos();
      setPuestos(listaPuestos);
      setValidacionPuesto(null);
      setPaso(2);
    } catch (err) {
      manejarError(err);
    } finally {
      setCargando(false);
    }
  }

  async function handleValidarPuestoYSiguiente() {
    if (!codigoPuestoSel) {
      setErrores(["Debe seleccionar un puesto para evaluar."]);
      return;
    }

    setCargando(true);
    setErrores([]);
    setValidacionPuesto(null);
    try {
      const valPuesto = await validarPuestoEvaluacion(codigoPuestoSel);
      setValidacionPuesto(valPuesto);

      if (!valPuesto.evaluable) {
        setErrores([valPuesto.mensaje]);
        return;
      }

      const claves = await generarClavesEvaluacion(
        seleccionados.map((c) => c.nroCandidato)
      );
      setCandidatosConClave(claves);
      setPaso(3);
    } catch (err) {
      manejarError(err);
    } finally {
      setCargando(false);
    }
  }

  async function handleRegenerarClaves() {
    setCargando(true);
    setErrores([]);
    try {
      const claves = await generarClavesEvaluacion(
        seleccionados.map((c) => c.nroCandidato)
      );
      setCandidatosConClave(claves);
    } catch (err) {
      manejarError(err);
    } finally {
      setCargando(false);
    }
  }

  async function handleConfirmarEvaluacion() {
    setCargando(true);
    setErrores([]);
    try {
      const creada = await confirmarEvaluacionCandidatos({
        codigoPuesto: codigoPuestoSel,
        nombreEvaluacion: nombreEvaluacion.trim() || undefined,
        candidatos: candidatosConClave,
      });
      setEvaluacionCreada(creada);
      setPaso(4);
    } catch (err) {
      manejarError(err);
    } finally {
      setCargando(false);
    }
  }

  return (
    <div className="space-y-6">
      {/* Encabezado */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <span className="text-xs font-mono font-semibold text-blue-700 bg-blue-50 px-2 py-0.5 rounded">
            CU 025
          </span>
          <h1 className="mt-1 text-2xl font-bold text-slate-900">
            Evaluar Candidatos
          </h1>
          <p className="text-sm text-slate-600">
            Seleccioná los candidatos, validá las condiciones del puesto y generá los cuestionarios activos con clave de ingreso.
          </p>
        </div>
      </div>

      {/* Indicador de pasos */}
      <div className="grid grid-cols-2 sm:grid-cols-4 gap-2">
        {[
          { num: 1, label: "1. Candidatos" },
          { num: 2, label: "2. Puesto" },
          { num: 3, label: "3. Claves y Confirmación" },
          { num: 4, label: "4. Nómina y Exportación" },
        ].map((item) => (
          <div
            key={item.num}
            className={`rounded-lg border px-3 py-2 text-xs font-semibold ${
              paso === item.num
                ? "border-blue-600 bg-blue-50 text-blue-800"
                : paso > item.num
                ? "border-emerald-200 bg-emerald-50 text-emerald-800"
                : "border-slate-200 bg-white text-slate-400"
            }`}
          >
            {item.label}
          </div>
        ))}
      </div>

      {errores.length > 0 && (
        <div className="rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-800 space-y-2">
          <p className="font-semibold">No se pudo avanzar:</p>
          <ul className="list-disc list-inside space-y-0.5">
            {errores.map((err, idx) => (
              <li key={idx}>{err}</li>
            ))}
          </ul>

          {/* Candidatos con cuestionario ACTIVO / EN_CURSO */}
          {bloqueados.length > 0 && (
            <div className="pt-2 space-y-2">
              <div className="overflow-x-auto rounded-lg border border-red-200 bg-white">
                <table className="w-full text-left text-xs">
                  <thead className="bg-red-100/70 text-red-900 font-semibold">
                    <tr>
                      <th className="py-2 px-3">Nro.</th>
                      <th className="py-2 px-3">Candidato</th>
                      <th className="py-2 px-3">Documento</th>
                      <th className="py-2 px-3">Estado Cuestionario</th>
                      <th className="py-2 px-3">Puesto Actual</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-red-100 text-slate-800">
                    {bloqueados.map((b) => (
                      <tr key={b.nroCandidato}>
                        <td className="py-2 px-3 font-mono">{b.nroCandidato}</td>
                        <td className="py-2 px-3 font-medium">
                          {b.apellido}, {b.nombre}
                        </td>
                        <td className="py-2 px-3">
                          {b.tipoDocumento} {b.nroDocumento}
                        </td>
                        <td className="py-2 px-3">
                          <span className="rounded bg-amber-100 text-amber-800 px-2 py-0.5 font-semibold">
                            {b.estadoCuestionario}
                          </span>
                        </td>
                        <td className="py-2 px-3">{b.puestoActual}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
              <button
                type="button"
                onClick={quitarTodosLosBloqueados}
                className="rounded-lg bg-red-700 px-3 py-1.5 text-xs font-medium text-white hover:bg-red-800 transition-colors"
              >
                Quitar candidatos bloqueados de la selección
              </button>
            </div>
          )}

          {/* Competencias sin factores o con < 2 preguntas activas */}
          {validacionPuesto &&
            !validacionPuesto.evaluable &&
            validacionPuesto.competenciasNoEvaluables.length > 0 && (
              <div className="pt-2">
                <div className="overflow-x-auto rounded-lg border border-red-200 bg-white">
                  <table className="w-full text-left text-xs">
                    <thead className="bg-red-100/70 text-red-900 font-semibold">
                      <tr>
                        <th className="py-2 px-3">Competencia No Evaluable</th>
                        <th className="py-2 px-3">Motivo</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-red-100 text-slate-800">
                      {validacionPuesto.competenciasNoEvaluables.map((c, i) => (
                        <tr key={i}>
                          <td className="py-2 px-3 font-medium">
                            {c.nombreCompetencia}
                          </td>
                          <td className="py-2 px-3">{c.motivo}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            )}
        </div>
      )}

      {/* Selección de candidatos */}
      {paso === 1 && (
        <div className="space-y-6">
          <form
            onSubmit={handleBuscarCandidatos}
            className="bg-white border border-slate-200 rounded-xl p-5 shadow-sm space-y-4"
          >
            <h2 className="text-sm font-semibold text-slate-900">
              Buscar Candidatos Activos
            </h2>
            <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Apellido
                </label>
                <input
                  type="text"
                  value={apellidoFiltro}
                  onChange={(e) => setApellidoFiltro(e.target.value)}
                  placeholder="Ej: Gomez"
                  className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-blue-500 focus:outline-none"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Nombre
                </label>
                <input
                  type="text"
                  value={nombreFiltro}
                  onChange={(e) => setNombreFiltro(e.target.value)}
                  placeholder="Ej: Lautaro"
                  className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-blue-500 focus:outline-none"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Nro. Candidato
                </label>
                <input
                  type="number"
                  value={nroFiltro}
                  onChange={(e) => setNroFiltro(e.target.value)}
                  placeholder="Ej: 1001"
                  className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-blue-500 focus:outline-none"
                />
              </div>
            </div>
            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => {
                  setApellidoFiltro("");
                  setNombreFiltro("");
                  setNroFiltro("");
                  cargarCandidatosIniciales();
                }}
                className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
              >
                Limpiar
              </button>
              <button
                type="submit"
                disabled={cargando}
                className="rounded-lg bg-slate-900 px-4 py-2 text-sm font-medium text-white hover:bg-slate-800"
              >
                Buscar
              </button>
            </div>
          </form>

          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            {/* Grilla izquierda: Disponibles */}
            <div className="bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden">
              <div className="px-4 py-3 bg-slate-50 border-b border-slate-200 flex items-center justify-between">
                <h3 className="text-xs font-semibold uppercase tracking-wider text-slate-600">
                  Candidatos Disponibles ({disponibles.length})
                </h3>
              </div>
              <div className="overflow-x-auto max-h-80">
                <table className="w-full text-left text-sm">
                  <thead className="border-b border-slate-200 bg-slate-50/50 text-xs text-slate-500">
                    <tr>
                      <th className="py-2.5 px-3">Nro.</th>
                      <th className="py-2.5 px-3">Apellido y Nombre</th>
                      <th className="py-2.5 px-3">Documento</th>
                      <th className="py-2.5 px-3 text-right">Acción</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-200">
                    {disponibles.map((c) => {
                      const yaAgregado = seleccionados.some(
                        (s) => s.nroCandidato === c.nroCandidato
                      );
                      return (
                        <tr key={c.nroCandidato} className="hover:bg-slate-50">
                          <td className="py-2.5 px-3 font-mono text-xs">
                            {c.nroCandidato}
                          </td>
                          <td className="py-2.5 px-3 font-medium">
                            {c.apellido}, {c.nombre}
                          </td>
                          <td className="py-2.5 px-3 text-xs text-slate-600">
                            {c.tipoDocumento} {c.nroDocumento}
                          </td>
                          <td className="py-2.5 px-3 text-right">
                            <button
                              type="button"
                              disabled={yaAgregado}
                              onClick={() => agregarCandidato(c)}
                              className="rounded-md bg-blue-600 px-2.5 py-1 text-xs font-medium text-white hover:bg-blue-700 disabled:bg-slate-200 disabled:text-slate-500"
                            >
                              {yaAgregado ? "Agregado" : "Agregar"}
                            </button>
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
            </div>

            {/* Candidatos a evaluar */}
            <div className="bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden flex flex-col justify-between">
              <div>
                <div className="px-4 py-3 bg-blue-50/70 border-b border-blue-100 flex items-center justify-between">
                  <h3 className="text-xs font-semibold uppercase tracking-wider text-blue-900">
                    Candidatos a Evaluar ({seleccionados.length})
                  </h3>
                </div>
                {seleccionados.length === 0 ? (
                  <div className="p-8 text-center text-xs text-slate-500">
                    Agregá candidatos desde la grilla izquierda para armar la nómina.
                  </div>
                ) : (
                  <div className="overflow-x-auto max-h-80">
                    <table className="w-full text-left text-sm">
                      <thead className="border-b border-slate-200 bg-slate-50/50 text-xs text-slate-500">
                        <tr>
                          <th className="py-2.5 px-3">Nro.</th>
                          <th className="py-2.5 px-3">Apellido y Nombre</th>
                          <th className="py-2.5 px-3">Documento</th>
                          <th className="py-2.5 px-3 text-right">Acción</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-slate-200">
                        {seleccionados.map((c) => (
                          <tr key={c.nroCandidato} className="hover:bg-slate-50">
                            <td className="py-2.5 px-3 font-mono text-xs">
                              {c.nroCandidato}
                            </td>
                            <td className="py-2.5 px-3 font-medium">
                              {c.apellido}, {c.nombre}
                            </td>
                            <td className="py-2.5 px-3 text-xs text-slate-600">
                              {c.tipoDocumento} {c.nroDocumento}
                            </td>
                            <td className="py-2.5 px-3 text-right">
                              <button
                                type="button"
                                onClick={() => quitarCandidato(c.nroCandidato)}
                                className="rounded-md border border-red-200 bg-red-50 px-2.5 py-1 text-xs font-medium text-red-700 hover:bg-red-100"
                              >
                                Quitar
                              </button>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </div>

              <div className="p-4 bg-slate-50 border-t border-slate-200 flex items-center justify-between">
                <Link
                  href="/"
                  className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
                >
                  Cancelar
                </Link>
                <button
                  type="button"
                  disabled={cargando || seleccionados.length === 0}
                  onClick={handleValidarCandidatosYSiguiente}
                  className="rounded-lg bg-blue-600 px-5 py-2 text-sm font-medium text-white shadow-sm hover:bg-blue-700 disabled:opacity-50"
                >
                  {cargando ? "Validando..." : "Siguiente →"}
                </button>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Selección de puesto */}
      {paso === 2 && (
        <div className="bg-white border border-slate-200 rounded-xl p-6 shadow-sm space-y-5">
          <div>
            <h2 className="text-base font-semibold text-slate-900">
              Seleccionar Puesto a Evaluar
            </h2>
            <p className="text-xs text-slate-600 mt-0.5">
              El sistema verificará que todas las competencias requeridas tengan factores activos con al menos 2 preguntas activas.
            </p>
          </div>

          <div className="overflow-x-auto border border-slate-200 rounded-lg">
            <table className="w-full text-left text-sm">
              <thead className="bg-slate-50 border-b border-slate-200 text-xs font-semibold uppercase text-slate-600">
                <tr>
                  <th className="py-3 px-4 w-10">Sel.</th>
                  <th className="py-3 px-4">Código</th>
                  <th className="py-3 px-4">Puesto</th>
                  <th className="py-3 px-4">Empresa</th>
                  <th className="py-3 px-4">Competencias Requeridas</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-200">
                {puestos.map((p) => (
                  <tr
                    key={p.codigo}
                    onClick={() => {
                      setCodigoPuestoSel(p.codigo);
                      setErrores([]);
                      setValidacionPuesto(null);
                    }}
                    className={`cursor-pointer transition-colors ${
                      codigoPuestoSel === p.codigo
                        ? "bg-blue-50/70"
                        : "hover:bg-slate-50"
                    }`}
                  >
                    <td className="py-3 px-4">
                      <input
                        type="radio"
                        name="puestoSeleccionado"
                        checked={codigoPuestoSel === p.codigo}
                        onChange={() => setCodigoPuestoSel(p.codigo)}
                      />
                    </td>
                    <td className="py-3 px-4 font-mono text-xs font-semibold">
                      {p.codigo}
                    </td>
                    <td className="py-3 px-4 font-medium text-slate-900">
                      {p.nombre}
                    </td>
                    <td className="py-3 px-4 text-slate-700">{p.nombreEmpresa}</td>
                    <td className="py-3 px-4">
                      <div className="flex flex-wrap gap-1">
                        {p.competenciasRequeridas.map((c) => (
                          <span
                            key={c.idCompetencia}
                            className="rounded bg-slate-100 border border-slate-200 px-2 py-0.5 text-xs"
                          >
                            {c.nombreCompetencia} (≥ {c.puntajeMinimo})
                          </span>
                        ))}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="flex items-center justify-between pt-2">
            <button
              type="button"
              onClick={() => {
                setErrores([]);
                setPaso(1);
              }}
              className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
            >
              ← Volver
            </button>
            <button
              type="button"
              disabled={cargando || !codigoPuestoSel}
              onClick={handleValidarPuestoYSiguiente}
              className="rounded-lg bg-blue-600 px-5 py-2 text-sm font-medium text-white shadow-sm hover:bg-blue-700 disabled:opacity-50"
            >
              {cargando ? "Verificando puesto..." : "Validar y Continuar →"}
            </button>
          </div>
        </div>
      )}

      {/* Claves de ingreso */}
      {paso === 3 && validacionPuesto && (
        <div className="bg-white border border-slate-200 rounded-xl p-6 shadow-sm space-y-6">
          <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3 border-b border-slate-200 pb-4">
            <div>
              <h2 className="text-base font-semibold text-slate-900">
                Puesto Validado: {validacionPuesto.codigoPuesto} —{" "}
                {validacionPuesto.nombrePuesto}
              </h2>
              <p className="text-xs text-slate-600">
                Empresa: {validacionPuesto.nombreEmpresa} · Competencias verificadas:{" "}
                {validacionPuesto.competenciasEvaluables
                  .map((c) => `${c.nombreCompetencia} (≥ ${c.puntajeMinimo})`)
                  .join(", ")}
              </p>
            </div>
            <button
              type="button"
              onClick={handleRegenerarClaves}
              disabled={cargando}
              className="rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-50"
            >
              Regenerar Claves
            </button>
          </div>

          <div>
            <label
              htmlFor="nombre-evaluacion"
              className="block text-xs font-medium text-slate-700 mb-1"
            >
              Nombre de la Evaluación / Tanda (opcional)
            </label>
            <input
              id="nombre-evaluacion"
              type="text"
              value={nombreEvaluacion}
              onChange={(e) => setNombreEvaluacion(e.target.value)}
              placeholder="Ej: BUSQUEDA DICIEMBRE 2026 - TANDA 1 (si se deja vacío se genera automáticamente)"
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-blue-500 focus:outline-none"
            />
          </div>

          <div className="overflow-x-auto border border-slate-200 rounded-lg">
            <table className="w-full text-left text-sm">
              <thead className="bg-slate-50 border-b border-slate-200 text-xs font-semibold uppercase text-slate-600">
                <tr>
                  <th className="py-2.5 px-4">Nro.</th>
                  <th className="py-2.5 px-4">Apellido y Nombre</th>
                  <th className="py-2.5 px-4">Documento</th>
                  <th className="py-2.5 px-4">Clave de Ingreso</th>
                  <th className="py-2.5 px-4">Estado Inicial (State)</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-200">
                {candidatosConClave.map((c) => (
                  <tr key={c.nroCandidato}>
                    <td className="py-2.5 px-4 font-mono text-xs">
                      {c.nroCandidato}
                    </td>
                    <td className="py-2.5 px-4 font-medium">
                      {c.apellido}, {c.nombre}
                    </td>
                    <td className="py-2.5 px-4 text-xs text-slate-600">
                      {c.tipoDocumento} {c.nroDocumento}
                    </td>
                    <td className="py-2.5 px-4">
                      <span className="font-mono font-bold tracking-wider bg-slate-100 border border-slate-300 px-2.5 py-1 rounded text-slate-900">
                        {c.claveIngreso}
                      </span>
                    </td>
                    <td className="py-2.5 px-4">
                      <span className="rounded bg-blue-50 text-blue-700 border border-blue-200 px-2 py-0.5 text-xs font-semibold">
                        {c.estado}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="flex items-center justify-between pt-2">
            <button
              type="button"
              onClick={() => {
                setErrores([]);
                setPaso(2);
              }}
              className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
            >
              ← Volver
            </button>
            <div className="flex items-center gap-2">
              <Link
                href="/"
                className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
              >
                Cancelar
              </Link>
              <button
                type="button"
                disabled={cargando}
                onClick={handleConfirmarEvaluacion}
                className="rounded-lg bg-emerald-600 px-5 py-2 text-sm font-medium text-white shadow-sm hover:bg-emerald-700 disabled:opacity-50"
              >
                {cargando ? "Registrando..." : "Finalizar y Crear Evaluación"}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Exportación */}
      {paso === 4 && evaluacionCreada && (
        <div className="bg-white border border-emerald-200 rounded-xl p-6 shadow-sm space-y-6">
          <div className="rounded-lg bg-emerald-50 border border-emerald-200 p-4 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
            <div>
              <span className="text-xs font-semibold uppercase tracking-wider text-emerald-700">
                Evaluación Registrada Correctamente
              </span>
              <h2 className="text-lg font-bold text-slate-900 mt-0.5">
                {evaluacionCreada.nombreEvaluacion}
              </h2>
              <p className="text-xs text-slate-600 mt-0.5">
                Puesto: {evaluacionCreada.codigoPuesto} -{" "}
                {evaluacionCreada.nombrePuesto} ({evaluacionCreada.nombreEmpresa})
              </p>
            </div>

            <div className="flex flex-wrap items-center gap-2">
              <a
                href={getUrlExportarNominaEvaluacion(
                  evaluacionCreada.idEvaluacion,
                  "EXCEL"
                )}
                className="inline-flex items-center rounded-lg bg-emerald-700 px-4 py-2 text-sm font-medium text-white shadow-sm hover:bg-emerald-800 transition-colors"
              >
                Exportar Excel (.xlsx)
              </a>
              <a
                href={getUrlExportarNominaEvaluacion(
                  evaluacionCreada.idEvaluacion,
                  "CSV"
                )}
                className="inline-flex items-center rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 transition-colors"
              >
                Exportar CSV
              </a>
            </div>
          </div>

          <div className="overflow-x-auto border border-slate-200 rounded-lg">
            <table className="w-full text-left text-sm">
              <thead className="bg-slate-50 border-b border-slate-200 text-xs font-semibold uppercase text-slate-600">
                <tr>
                  <th className="py-2.5 px-4">Nro.</th>
                  <th className="py-2.5 px-4">Apellido y Nombre</th>
                  <th className="py-2.5 px-4">Documento</th>
                  <th className="py-2.5 px-4">Clave de Ingreso</th>
                  <th className="py-2.5 px-4">Estado Cuestionario</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-200">
                {evaluacionCreada.candidatos.map((c) => (
                  <tr key={c.nroCandidato}>
                    <td className="py-2.5 px-4 font-mono text-xs">
                      {c.nroCandidato}
                    </td>
                    <td className="py-2.5 px-4 font-medium">
                      {c.apellido}, {c.nombre}
                    </td>
                    <td className="py-2.5 px-4 text-xs text-slate-600">
                      {c.tipoDocumento} {c.nroDocumento}
                    </td>
                    <td className="py-2.5 px-4 font-mono font-bold text-slate-900">
                      {c.claveIngreso}
                    </td>
                    <td className="py-2.5 px-4">
                      <span className="rounded bg-blue-50 text-blue-700 border border-blue-200 px-2 py-0.5 text-xs font-semibold">
                        {c.estado}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="flex flex-wrap justify-end gap-3">
            <button
              type="button"
              onClick={reiniciarFormulario}
              className="rounded-lg bg-emerald-600 px-4 py-2 text-sm font-medium text-white hover:bg-emerald-700 transition-colors"
            >
              + Nueva Evaluación
            </button>
            <Link
              href="/reportes/orden-merito"
              className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
            >
              Ir a Orden de Mérito
            </Link>
            <Link
              href="/"
              className="rounded-lg bg-slate-900 px-4 py-2 text-sm font-medium text-white hover:bg-slate-800"
            >
              Volver al Inicio
            </Link>
          </div>
        </div>
      )}
    </div>
  );
}
