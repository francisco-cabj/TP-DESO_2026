"use client";

import { Suspense, useEffect, useState } from "react";
import { useSearchParams } from "next/navigation";
import {
  listarPuestosParaMerito,
  listarEvaluacionesPorPuesto,
  emitirOrdenMeritoJson,
  emitirOrdenMeritoImpresion,
  getUrlDescargaCsv,
  PuestoResumenMeritoDTO,
  EvaluacionDTO,
  OrdenMeritoDTO,
  ApiError,
} from "../../../lib/api";

const ETIQUETAS_ESTADO: Record<string, string> = {
  NO_CALIFICA: "Completado — No alcanza puntaje mínimo",
  INCOMPLETO: "Cuestionario Incompleto",
  EN_CURSO: "Cuestionario En Curso",
  ACTIVO: "Cuestionario Activo (sin iniciar)",
  SIN_CONTESTAR: "Sin Contestar (vencido)",
};

function OrdenMeritoContenido() {
  const searchParams = useSearchParams();
  const puestoInicialUrl = searchParams.get("puesto") || "";

  const [puestos, setPuestos] = useState<PuestoResumenMeritoDTO[]>([]);
  const [codigoPuesto, setCodigoPuesto] = useState<string>(puestoInicialUrl);
  const [evaluaciones, setEvaluaciones] = useState<EvaluacionDTO[]>([]);
  const [idEvaluacion, setIdEvaluacion] = useState<string>("");

  const [reporte, setReporte] = useState<OrdenMeritoDTO | null>(null);
  const [textoImpresion, setTextoImpresion] = useState<string | null>(null);

  const [cargandoPuestos, setCargandoPuestos] = useState(true);
  const [cargandoEvals, setCargandoEvals] = useState(false);
  const [emitiendo, setEmitiendo] = useState(false);
  const [cargandoImpresion, setCargandoImpresion] = useState(false);
  const [errores, setErrores] = useState<string[]>([]);

  // Sincronizar si el parámetro ?puesto= llega después del primer render
  useEffect(() => {
    if (puestoInicialUrl) {
      setCodigoPuesto(puestoInicialUrl);
    }
  }, [puestoInicialUrl]);

  // 1. Cargar lista inicial de puestos
  useEffect(() => {
    let activo = true;
    async function cargarPuestos() {
      setCargandoPuestos(true);
      try {
        const lista = await listarPuestosParaMerito();
        if (!activo) return;
        setPuestos(lista);
        if (!puestoInicialUrl && lista.length > 0) {
          setCodigoPuesto((actual) => {
            if (actual) return actual;
            const conEvals = lista.find((p) => p.cantidadEvaluaciones > 0);
            return conEvals ? conEvals.codigo : lista[0].codigo;
          });
        }
      } catch (err) {
        if (!activo) return;
        if (err instanceof ApiError) {
          setErrores(err.errores);
        } else {
          setErrores([
            "No se pudieron cargar los puestos. Verificá que el backend esté activo en http://localhost:8080.",
          ]);
        }
      } finally {
        if (activo) setCargandoPuestos(false);
      }
    }
    cargarPuestos();
    return () => {
      activo = false;
    };
  }, [puestoInicialUrl]);

  // 2. Cargar evaluaciones cuando cambia el puesto elegido
  useEffect(() => {
    if (!codigoPuesto) {
      setEvaluaciones([]);
      setIdEvaluacion("");
      return;
    }

    let activo = true;
    async function cargarEvaluaciones() {
      setCargandoEvals(true);
      setEvaluaciones([]);
      setIdEvaluacion("");
      setReporte(null);
      setTextoImpresion(null);
      setErrores([]);

      try {
        const evals = await listarEvaluacionesPorPuesto(codigoPuesto);
        if (!activo) return;
        setEvaluaciones(evals);
      } catch (err) {
        if (!activo) return;
        if (err instanceof ApiError) {
          setErrores(err.errores);
        }
      } finally {
        if (activo) setCargandoEvals(false);
      }
    }
    cargarEvaluaciones();
    return () => {
      activo = false;
    };
  }, [codigoPuesto]);

  async function handleEmitirReporte() {
    if (!codigoPuesto) {
      setErrores(["Seleccioná un puesto antes de emitir el reporte."]);
      return;
    }

    setEmitiendo(true);
    setErrores([]);
    setTextoImpresion(null);

    try {
      const evalIdNum = idEvaluacion ? Number(idEvaluacion) : null;
      const data = await emitirOrdenMeritoJson(codigoPuesto, evalIdNum);
      setReporte(data);
    } catch (err) {
      setReporte(null);
      if (err instanceof ApiError) {
        setErrores(err.errores);
      } else {
        setErrores(["No se pudo emitir el orden de mérito."]);
      }
    } finally {
      setEmitiendo(false);
    }
  }

  async function handleVerImpresion() {
    if (!codigoPuesto) return;
    setCargandoImpresion(true);
    setErrores([]);
    try {
      const evalIdNum = idEvaluacion ? Number(idEvaluacion) : null;
      const texto = await emitirOrdenMeritoImpresion(codigoPuesto, evalIdNum);
      setTextoImpresion(texto);
    } catch (err) {
      if (err instanceof ApiError) {
        setErrores(err.errores);
      } else {
        setErrores(["No se pudo generar la vista de impresión."]);
      }
    } finally {
      setCargandoImpresion(false);
    }
  }

  const puestoActual = puestos.find((p) => p.codigo === codigoPuesto);
  const evalIdNumerico = idEvaluacion ? Number(idEvaluacion) : null;

  return (
    <div className="space-y-6">
      {/* Encabezado */}
      <div>
        <span className="text-xs font-mono font-semibold text-blue-700 bg-blue-50 px-2 py-0.5 rounded">
          CU 028
        </span>
        <h1 className="mt-1 text-2xl font-bold text-slate-900">
          Emitir Orden de Mérito
        </h1>
        <p className="text-sm text-slate-600">
          Seleccioná un puesto y opcionalmente una evaluación para generar el ranking de candidatos calificados.
        </p>
      </div>

      {/* Panel de filtros */}
      <div className="bg-white border border-slate-200 rounded-xl p-5 shadow-sm space-y-4">
        {cargandoPuestos ? (
          <p className="text-sm text-slate-500">Cargando puestos disponibles...</p>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-12 gap-4 items-end">
            <div className="md:col-span-5">
              <label
                htmlFor="select-puesto-merito"
                className="block text-xs font-medium text-slate-700 mb-1"
              >
                Puesto *
              </label>
              <select
                id="select-puesto-merito"
                value={codigoPuesto}
                onChange={(e) => setCodigoPuesto(e.target.value)}
                className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20"
              >
                <option value="">Seleccionar puesto...</option>
                {puestos.map((p) => (
                  <option key={p.codigo} value={p.codigo}>
                    {p.codigo} — {p.nombre} ({p.nombreEmpresa})
                  </option>
                ))}
              </select>
            </div>

            <div className="md:col-span-4">
              <label
                htmlFor="select-eval-merito"
                className="block text-xs font-medium text-slate-700 mb-1"
              >
                Evaluación (opcional)
              </label>
              <select
                id="select-eval-merito"
                value={idEvaluacion}
                onChange={(e) => setIdEvaluacion(e.target.value)}
                disabled={cargandoEvals || evaluaciones.length === 0}
                className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 disabled:bg-slate-100 disabled:text-slate-400 focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20"
              >
                <option value="">
                  {cargandoEvals
                    ? "Cargando evaluaciones..."
                    : evaluaciones.length === 0
                    ? "Sin evaluaciones registradas"
                    : "Todas las evaluaciones del puesto"}
                </option>
                {evaluaciones.map((ev) => (
                  <option key={ev.id} value={ev.id}>
                    {ev.nombre}
                  </option>
                ))}
              </select>
            </div>

            <div className="md:col-span-3">
              <button
                type="button"
                onClick={handleEmitirReporte}
                disabled={emitiendo || !codigoPuesto}
                className="w-full rounded-lg bg-blue-600 px-4 py-2 text-sm font-medium text-white shadow-sm hover:bg-blue-700 disabled:opacity-50 transition-colors"
              >
                {emitiendo ? "Generando..." : "Emitir Orden de Mérito"}
              </button>
            </div>
          </div>
        )}

        {puestoActual && (
          <div className="flex flex-wrap gap-3 pt-2 border-t border-slate-100 text-xs text-slate-600">
            <span>
              Empresa: <strong className="text-slate-800">{puestoActual.nombreEmpresa}</strong>
            </span>
            <span>·</span>
            <span>
              Evaluaciones: <strong className="text-slate-800">{puestoActual.cantidadEvaluaciones}</strong>
            </span>
            <span>·</span>
            <span>
              Candidatos totales: <strong className="text-slate-800">{puestoActual.cantidadCandidatos}</strong>
            </span>
            <span>·</span>
            <span>
              Completados: <strong className="text-emerald-700">{puestoActual.cantidadCompletados}</strong>
            </span>
          </div>
        )}
      </div>

      {/* Mensajes de error / reglas de negocio */}
      {errores.length > 0 && (
        <div className="rounded-xl border border-amber-200 bg-amber-50 p-4 text-sm text-amber-900">
          <p className="font-semibold mb-1">Atención:</p>
          <ul className="list-disc list-inside space-y-0.5">
            {errores.map((err, idx) => (
              <li key={idx}>{err}</li>
            ))}
          </ul>
        </div>
      )}

      {/* Resultado del Orden de Mérito */}
      {reporte && (
        <div className="space-y-6">
          {/* Cabecera del reporte + Botones Bridge */}
          <div className="bg-white border border-slate-200 rounded-xl p-5 shadow-sm flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
            <div className="space-y-1">
              <div className="flex items-center gap-2">
                <span className="font-mono text-xs font-semibold bg-slate-100 text-slate-800 px-2 py-0.5 rounded">
                  {reporte.codigoPuesto}
                </span>
                <h2 className="text-lg font-bold text-slate-900">
                  {reporte.nombrePuesto}
                </h2>
              </div>
              <p className="text-xs text-slate-600">
                Empresa: <strong>{reporte.nombreEmpresa}</strong> · Filtro evaluación:{" "}
                <strong>{reporte.filtroEvaluacion}</strong> · Emitido:{" "}
                {new Date(reporte.fechaGeneracion).toLocaleString("es-AR")}
              </p>
            </div>

            <div className="flex flex-wrap items-center gap-2">
              <button
                type="button"
                onClick={handleVerImpresion}
                disabled={cargandoImpresion}
                className="rounded-lg border border-slate-300 bg-white px-3.5 py-2 text-xs font-medium text-slate-700 hover:bg-slate-50 transition-colors"
              >
                {cargandoImpresion ? "Preparando..." : "Vista de Impresión"}
              </button>
              <a
                href={getUrlDescargaCsv(reporte.codigoPuesto, evalIdNumerico)}
                download
                className="rounded-lg bg-slate-900 px-3.5 py-2 text-xs font-medium text-white hover:bg-slate-800 transition-colors"
              >
                Descargar CSV
              </a>
            </div>
          </div>

          {/* Modal / Panel de Vista de Impresión (Bridge ImpresionImplementor) */}
          {textoImpresion && (
            <div className="bg-slate-900 text-slate-100 rounded-xl p-5 shadow-md space-y-3">
              <div className="flex items-center justify-between border-b border-slate-700 pb-2">
                <span className="text-xs font-semibold uppercase tracking-wider text-blue-300">
                  Salida Formato Impresión (Patrón Bridge)
                </span>
                <div className="flex items-center gap-2">
                  <button
                    type="button"
                    onClick={() => window.print()}
                    className="rounded bg-blue-600 px-3 py-1 text-xs font-medium text-white hover:bg-blue-500"
                  >
                    Imprimir
                  </button>
                  <button
                    type="button"
                    onClick={() => setTextoImpresion(null)}
                    className="rounded bg-slate-700 px-3 py-1 text-xs font-medium text-slate-200 hover:bg-slate-600"
                  >
                    Cerrar
                  </button>
                </div>
              </div>
              <pre className="text-xs font-mono overflow-x-auto whitespace-pre leading-relaxed">
                {textoImpresion}
              </pre>
            </div>
          )}

          {/* 1. Candidatos Calificados (Orden de Mérito) */}
          <div className="bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden">
            <div className="px-5 py-4 border-b border-slate-200 bg-emerald-50/60 flex items-center justify-between">
              <div>
                <h3 className="text-base font-semibold text-slate-900">
                  1. Candidatos Calificados — Orden de Mérito
                </h3>
                <p className="text-xs text-slate-600">
                  Candidatos con cuestionario completado que alcanzan el puntaje mínimo en todas las competencias.
                </p>
              </div>
              <span className="rounded-full bg-emerald-100 text-emerald-800 px-3 py-0.5 text-xs font-semibold">
                {reporte.ordenMerito.length} calificados
              </span>
            </div>

            {reporte.ordenMerito.length === 0 ? (
              <div className="p-6 text-center text-sm text-slate-500">
                Ningún candidato alcanzó los puntajes mínimos requeridos para este puesto.
              </div>
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full text-left border-collapse text-sm">
                  <thead>
                    <tr className="border-b border-slate-200 bg-slate-50 text-xs font-semibold uppercase tracking-wider text-slate-600">
                      <th className="py-3 px-4">Pos.</th>
                      <th className="py-3 px-4">Candidato</th>
                      <th className="py-3 px-4">Documento</th>
                      <th className="py-3 px-4">Evaluación</th>
                      <th className="py-3 px-4">Detalle por Competencia</th>
                      <th className="py-3 px-4 text-right">Puntaje Total</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-200">
                    {reporte.ordenMerito.map((cand) => (
                      <tr key={`${cand.nroCandidato}-${cand.nombreEvaluacion}`} className="hover:bg-slate-50/70">
                        <td className="py-3.5 px-4 whitespace-nowrap">
                          <span
                            className={`inline-flex h-7 w-7 items-center justify-center rounded-full font-mono text-xs font-bold ${
                              cand.posicion === 1
                                ? "bg-amber-100 text-amber-800 border border-amber-300"
                                : "bg-blue-50 text-blue-700 border border-blue-200"
                            }`}
                          >
                            {cand.posicion}°
                          </span>
                        </td>
                        <td className="py-3.5 px-4 font-medium text-slate-900 whitespace-nowrap">
                          {cand.apellido}, {cand.nombre}
                        </td>
                        <td className="py-3.5 px-4 font-mono text-xs text-slate-600 whitespace-nowrap">
                          {cand.tipoDocumento} {cand.nroDocumento}
                        </td>
                        <td className="py-3.5 px-4 text-xs text-slate-600">
                          {cand.nombreEvaluacion}
                        </td>
                        <td className="py-3.5 px-4">
                          <div className="flex flex-wrap gap-1.5">
                            {cand.detallesCompetencia.map((det) => (
                              <span
                                key={det.idCompetencia}
                                className="inline-flex items-center gap-1 rounded bg-emerald-50 border border-emerald-200 px-2 py-0.5 text-xs text-emerald-900"
                              >
                                <span>{det.nombreCompetencia}:</span>
                                <strong className="font-mono">
                                  {det.puntajeObtenido.toFixed(1)}
                                </strong>
                                <span className="text-emerald-600">
                                  (mín. {det.puntajeMinimo})
                                </span>
                              </span>
                            ))}
                          </div>
                        </td>
                        <td className="py-3.5 px-4 text-right font-mono text-base font-bold text-emerald-700 whitespace-nowrap">
                          {cand.puntajeTotal !== null ? cand.puntajeTotal.toFixed(2) : "-"}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>

          {/* 2. Otros Participantes agrupados por estado */}
          <div className="bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden">
            <div className="px-5 py-4 border-b border-slate-200 bg-slate-50">
              <h3 className="text-base font-semibold text-slate-900">
                2. Otros Participantes (Agrupados por Estado)
              </h3>
              <p className="text-xs text-slate-600">
                Participantes que no alcanzaron los mínimos exigidos o cuyos cuestionarios aún no fueron completados.
              </p>
            </div>

            {Object.keys(reporte.otrosEstados).length === 0 ? (
              <div className="p-6 text-center text-sm text-slate-500">
                No hay participantes en otros estados.
              </div>
            ) : (
              <div className="divide-y divide-slate-200">
                {Object.entries(reporte.otrosEstados).map(([estado, lista]) => (
                  <div key={estado} className="p-5 space-y-3">
                    <div className="flex items-center justify-between">
                      <span className="inline-flex items-center gap-2 text-xs font-semibold uppercase tracking-wider text-slate-700">
                        <span className="h-2 w-2 rounded-full bg-slate-400" />
                        {ETIQUETAS_ESTADO[estado] || estado}
                      </span>
                      <span className="text-xs text-slate-500">
                        {lista.length} {lista.length === 1 ? "candidato" : "candidatos"}
                      </span>
                    </div>

                    <div className="overflow-x-auto border border-slate-200 rounded-lg">
                      <table className="w-full text-left text-xs">
                        <thead>
                          <tr className="bg-slate-50 border-b border-slate-200 font-semibold text-slate-600">
                            <th className="py-2 px-3">Candidato</th>
                            <th className="py-2 px-3">Documento</th>
                            <th className="py-2 px-3">Evaluación</th>
                            <th className="py-2 px-3">Accesos</th>
                            <th className="py-2 px-3">Último Ingreso</th>
                            <th className="py-2 px-3 text-right">Resultado</th>
                          </tr>
                        </thead>
                        <tbody className="divide-y divide-slate-200">
                          {lista.map((cand) => (
                            <tr key={`${estado}-${cand.nroCandidato}-${cand.nombreEvaluacion}`}>
                              <td className="py-2.5 px-3 font-medium text-slate-900">
                                {cand.apellido}, {cand.nombre}
                              </td>
                              <td className="py-2.5 px-3 font-mono text-slate-600">
                                {cand.tipoDocumento} {cand.nroDocumento}
                              </td>
                              <td className="py-2.5 px-3 text-slate-600">
                                {cand.nombreEvaluacion}
                              </td>
                              <td className="py-2.5 px-3 font-mono text-slate-700">
                                {cand.cantAccesos ?? 0}
                              </td>
                              <td className="py-2.5 px-3 text-slate-600">
                                {cand.ultimoIngreso
                                  ? new Date(cand.ultimoIngreso).toLocaleString("es-AR")
                                  : "Sin ingresos"}
                              </td>
                              <td className="py-2.5 px-3 text-right">
                                {cand.puntajeTotal !== null ? (
                                  <div className="space-y-1">
                                    <span className="font-mono font-semibold text-red-700">
                                      Puntaje: {cand.puntajeTotal.toFixed(2)}
                                    </span>
                                    <div className="flex flex-wrap justify-end gap-1">
                                      {cand.detallesCompetencia
                                        .filter((d) => !d.cumpleMinimo)
                                        .map((d) => (
                                          <span
                                            key={d.idCompetencia}
                                            className="rounded bg-red-50 border border-red-200 px-1.5 py-0.5 text-[11px] text-red-700"
                                          >
                                            {d.nombreCompetencia}: {d.puntajeObtenido} &lt; {d.puntajeMinimo}
                                          </span>
                                        ))}
                                    </div>
                                  </div>
                                ) : (
                                  <span className="text-slate-400 italic">Sin puntaje</span>
                                )}
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  );
}

export default function OrdenMeritoPage() {
  return (
    <Suspense
      fallback={
        <div className="p-8 text-center text-sm text-slate-500">
          Cargando módulo de Orden de Mérito...
        </div>
      }
    >
      <OrdenMeritoContenido />
    </Suspense>
  );
}