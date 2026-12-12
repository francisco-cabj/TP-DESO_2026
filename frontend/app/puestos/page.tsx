"use client";

import { useEffect, useState, FormEvent } from "react";
import Link from "next/link";
import { buscarPuestos, PuestoDTO, ApiError } from "../../lib/api";

export default function GestionarPuestosPage() {
  const [puestos, setPuestos] = useState<PuestoDTO[]>([]);
  const [codigo, setCodigo] = useState("");
  const [nombre, setNombre] = useState("");
  const [empresa, setEmpresa] = useState("");
  const [cargando, setCargando] = useState(true);
  const [errores, setErrores] = useState<string[]>([]);

  async function cargarPuestos(filtros?: {
    codigo?: string;
    nombre?: string;
    empresa?: string;
  }) {
    setCargando(true);
    setErrores([]);
    try {
      const data = await buscarPuestos(filtros);
      setPuestos(data);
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
    cargarPuestos();
  }, []);

  function handleBuscar(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    cargarPuestos({ codigo, nombre, empresa });
  }

  function handleLimpiar() {
    setCodigo("");
    setNombre("");
    setEmpresa("");
    cargarPuestos();
  }

  return (
    <div className="space-y-6">
      {/* Encabezado */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <span className="text-xs font-mono font-semibold text-blue-700 bg-blue-50 px-2 py-0.5 rounded">
            CU 008
          </span>
          <h1 className="mt-1 text-2xl font-bold text-slate-900">
            Gestionar Puestos
          </h1>
          <p className="text-sm text-slate-600">
            Consultá los puestos activos registrados y sus competencias requeridas.
          </p>
        </div>

        <Link
          href="/puestos/nuevo"
          className="inline-flex items-center justify-center rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-medium text-white shadow-sm hover:bg-blue-700 transition-colors"
        >
          + Dar de Alta Puesto
        </Link>
      </div>

      {/* Formulario de búsqueda */}
      <form
        onSubmit={handleBuscar}
        className="bg-white border border-slate-200 rounded-xl p-5 shadow-sm space-y-4"
      >
        <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
          <div>
            <label
              htmlFor="filtro-codigo"
              className="block text-xs font-medium text-slate-700 mb-1"
            >
              Código de Puesto
            </label>
            <input
              id="filtro-codigo"
              type="text"
              value={codigo}
              onChange={(e) => setCodigo(e.target.value)}
              placeholder="Ej: DEV-SR-01"
              className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 placeholder:text-slate-400 focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20"
            />
          </div>

          <div>
            <label
              htmlFor="filtro-nombre"
              className="block text-xs font-medium text-slate-700 mb-1"
            >
              Nombre del Puesto
            </label>
            <input
              id="filtro-nombre"
              type="text"
              value={nombre}
              onChange={(e) => setNombre(e.target.value)}
              placeholder="Ej: Desarrollador"
              className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 placeholder:text-slate-400 focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20"
            />
          </div>

          <div>
            <label
              htmlFor="filtro-empresa"
              className="block text-xs font-medium text-slate-700 mb-1"
            >
              Empresa
            </label>
            <input
              id="filtro-empresa"
              type="text"
              value={empresa}
              onChange={(e) => setEmpresa(e.target.value)}
              placeholder="Ej: Mercado Libre"
              className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 placeholder:text-slate-400 focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20"
            />
          </div>
        </div>

        <div className="flex items-center justify-end gap-2 pt-1">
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

      {/* Alertas de error */}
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

      {/* Tabla de resultados */}
      <div className="bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden">
        {cargando ? (
          <div className="p-8 text-center text-sm text-slate-500">
            Cargando puestos...
          </div>
        ) : puestos.length === 0 ? (
          <div className="p-8 text-center space-y-2">
            <p className="text-sm font-medium text-slate-700">
              No se encontraron puestos con los criterios ingresados.
            </p>
            <p className="text-xs text-slate-500">
              Probá limpiando los filtros o registrá un nuevo puesto desde el botón superior.
            </p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse text-sm">
              <thead>
                <tr className="border-b border-slate-200 bg-slate-50 text-xs font-semibold uppercase tracking-wider text-slate-600">
                  <th className="py-3 px-4">Código</th>
                  <th className="py-3 px-4">Nombre</th>
                  <th className="py-3 px-4">Empresa</th>
                  <th className="py-3 px-4">Competencias Requeridas</th>
                  <th className="py-3 px-4 text-right">Acciones</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-200">
                {puestos.map((p) => (
                  <tr key={p.codigo} className="hover:bg-slate-50/80">
                    <td className="py-3.5 px-4 font-mono text-xs font-semibold text-slate-800 whitespace-nowrap">
                      {p.codigo}
                    </td>
                    <td className="py-3.5 px-4">
                      <div className="font-medium text-slate-900">{p.nombre}</div>
                      {p.descripcion && (
                        <div className="text-xs text-slate-500 line-clamp-1 max-w-xs">
                          {p.descripcion}
                        </div>
                      )}
                    </td>
                    <td className="py-3.5 px-4 text-slate-700 whitespace-nowrap">
                      {p.nombreEmpresa}
                    </td>
                    <td className="py-3.5 px-4">
                      {p.competenciasRequeridas.length === 0 ? (
                        <span className="text-xs text-slate-400 italic">
                          Sin competencias asignadas
                        </span>
                      ) : (
                        <div className="flex flex-wrap gap-1.5">
                          {p.competenciasRequeridas.map((c) => (
                            <span
                              key={c.idCompetencia}
                              className="inline-flex items-center gap-1 rounded-md bg-slate-100 px-2 py-0.5 text-xs text-slate-700 border border-slate-200"
                            >
                              <span>{c.nombreCompetencia}</span>
                              <span className="font-mono font-semibold text-blue-700">
                                ≥ {c.puntajeMinimo}
                              </span>
                            </span>
                          ))}
                        </div>
                      )}
                    </td>
                    <td className="py-3.5 px-4 text-right whitespace-nowrap">
                      <Link
                        href={`/reportes/orden-merito?puesto=${encodeURIComponent(p.codigo)}`}
                        className="inline-flex items-center rounded-md border border-blue-200 bg-blue-50 px-2.5 py-1 text-xs font-medium text-blue-700 hover:bg-blue-100 transition-colors"
                      >
                        Orden de Mérito
                      </Link>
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