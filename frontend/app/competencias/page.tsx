"use client";

import { useEffect, useState, FormEvent } from "react";
import Link from "next/link";
import { buscarCompetencias, CompetenciaDTO, ApiError } from "../../lib/api";

export default function GestionarCompetenciasPage() {
  const [competencias, setCompetencias] = useState<CompetenciaDTO[]>([]);
  const [nombre, setNombre] = useState("");
  const [cargando, setCargando] = useState(true);
  const [errores, setErrores] = useState<string[]>([]);

  async function cargarCompetencias(filtroNombre?: string) {
    setCargando(true);
    setErrores([]);
    try {
      const data = await buscarCompetencias(filtroNombre);
      setCompetencias(data);
    } catch (err) {
      if (err instanceof ApiError) {
        setErrores(err.errores);
      } else {
        setErrores([
          "No se pudo conectar con el servidor. Verificá que el backend esté corriendo en http://localhost:8080.",
        ]);
      }
    } finally {
      setCargando(false);
    }
  }

  useEffect(() => {
    cargarCompetencias();
  }, []);

  function handleBuscar(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    cargarCompetencias(nombre);
  }

  function handleLimpiar() {
    setNombre("");
    cargarCompetencias();
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <span className="text-xs font-mono font-semibold text-blue-700 bg-blue-50 px-2 py-0.5 rounded">
            CU 012
          </span>
          <h1 className="mt-1 text-2xl font-bold text-slate-900">
            Gestionar Competencias
          </h1>
          <p className="text-sm text-slate-600">
            Consultá el catálogo de competencias técnicas y actitudinales activas.
          </p>
        </div>

        <Link
          href="/competencias/nuevo"
          className="inline-flex items-center justify-center rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-medium text-white shadow-sm hover:bg-blue-700 transition-colors"
        >
          + Dar de Alta Competencia
        </Link>
      </div>

      <form
        onSubmit={handleBuscar}
        className="bg-white border border-slate-200 rounded-xl p-5 shadow-sm flex flex-col sm:flex-row sm:items-end gap-4"
      >
        <div className="flex-1">
          <label
            htmlFor="filtro-nombre-comp"
            className="block text-xs font-medium text-slate-700 mb-1"
          >
            Nombre de la Competencia
          </label>
          <input
            id="filtro-nombre-comp"
            type="text"
            value={nombre}
            onChange={(e) => setNombre(e.target.value)}
            placeholder="Ej: Gestión de Proyectos, Lealtad..."
            className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 placeholder:text-slate-400 focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20"
          />
        </div>

        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={handleLimpiar}
            className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 transition-colors"
          >
            Limpiar
          </button>
          <button
            type="submit"
            disabled={cargando}
            className="rounded-lg bg-slate-900 px-4 py-2 text-sm font-medium text-white hover:bg-slate-800 disabled:opacity-50 transition-colors"
          >
            {cargando ? "Buscando..." : "Buscar"}
          </button>
        </div>
      </form>

      {errores.length > 0 && (
        <div className="rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-800">
          <p className="font-semibold mb-1">No se pudo completar la consulta:</p>
          <ul className="list-disc list-inside space-y-0.5">
            {errores.map((err, idx) => (
              <li key={idx}>{err}</li>
            ))}
          </ul>
        </div>
      )}

      <div className="bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden">
        {cargando ? (
          <div className="p-8 text-center text-sm text-slate-500">
            Cargando competencias...
          </div>
        ) : competencias.length === 0 ? (
          <div className="p-8 text-center space-y-2">
            <p className="text-sm font-medium text-slate-700">
              No se encontraron competencias con los criterios ingresados.
            </p>
            <p className="text-xs text-slate-500">
              Probá limpiando el filtro o registrá una nueva competencia desde el botón superior.
            </p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse text-sm">
              <thead>
                <tr className="border-b border-slate-200 bg-slate-50 text-xs font-semibold uppercase tracking-wider text-slate-600">
                  <th className="py-3 px-4">Código</th>
                  <th className="py-3 px-4">Nombre y Descripción</th>
                  <th className="py-3 px-4">Tipo</th>
                  <th className="py-3 px-4">Tecnología / Comportamiento</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-200">
                {competencias.map((c) => (
                  <tr key={c.id} className="hover:bg-slate-50/80">
                    <td className="py-3.5 px-4 font-mono text-xs font-semibold text-slate-800 whitespace-nowrap">
                      {c.codigo || `COMP-${c.id}`}
                    </td>
                    <td className="py-3.5 px-4">
                      <div className="font-medium text-slate-900">{c.nombre}</div>
                      {c.descripcion && (
                        <div className="text-xs text-slate-500 line-clamp-2 max-w-md">
                          {c.descripcion}
                        </div>
                      )}
                    </td>
                    <td className="py-3.5 px-4 whitespace-nowrap">
                      <span
                        className={`inline-flex items-center rounded-md px-2 py-0.5 text-xs font-medium border ${
                          c.tipo === "TECNICA"
                            ? "bg-blue-50 text-blue-700 border-blue-200"
                            : "bg-emerald-50 text-emerald-700 border-emerald-200"
                        }`}
                      >
                        {c.tipo || "GENERAL"}
                      </span>
                    </td>
                    <td className="py-3.5 px-4 text-xs text-slate-700">
                      {c.tipo === "TECNICA"
                        ? c.tecnologia || "—"
                        : c.comportamiento || "—"}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
