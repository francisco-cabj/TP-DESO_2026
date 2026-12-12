"use client";

import { useEffect, useState, FormEvent } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";
import {
  listarEmpresas,
  listarCompetencias,
  crearPuesto,
  EmpresaDTO,
  CompetenciaDTO,
  ApiError,
} from "../../../lib/api";

interface FilaCompetencia {
  idCompetencia: number;
  nombreCompetencia: string;
  puntajeMinimo: string;
}

export default function NuevoPuestoPage() {
  const router = useRouter();

  const [empresas, setEmpresas] = useState<EmpresaDTO[]>([]);
  const [competencias, setCompetencias] = useState<CompetenciaDTO[]>([]);
  const [cargandoCatalogos, setCargandoCatalogos] = useState(true);

  const [codigo, setCodigo] = useState("");
  const [nombre, setNombre] = useState("");
  const [descripcion, setDescripcion] = useState("");
  const [idEmpresa, setIdEmpresa] = useState<string>("");

  const [competenciaSeleccionada, setCompetenciaSeleccionada] = useState<string>("");
  const [puntajeInput, setPuntajeInput] = useState<string>("7");
  const [filasCompetencias, setFilasCompetencias] = useState<FilaCompetencia[]>([]);

  const [guardando, setGuardando] = useState(false);
  const [errores, setErrores] = useState<string[]>([]);

  useEffect(() => {
    async function cargarDatosIniciales() {
      setCargandoCatalogos(true);
      try {
        const [emps, comps] = await Promise.all([
          listarEmpresas(),
          listarCompetencias(),
        ]);
        setEmpresas(emps);
        setCompetencias(comps);
        if (emps.length > 0) {
          setIdEmpresa(String(emps[0].id));
        }
        if (comps.length > 0) {
          setCompetenciaSeleccionada(String(comps[0].id));
        }
      } catch (err) {
        if (err instanceof ApiError) {
          setErrores(err.errores);
        } else {
          setErrores([
            "No se pudieron cargar las empresas y competencias. Verificá que el backend esté activo.",
          ]);
        }
      } finally {
        setCargandoCatalogos(false);
      }
    }
    cargarDatosIniciales();
  }, []);

  const competenciasDisponibles = competencias.filter(
    (c) => !filasCompetencias.some((f) => f.idCompetencia === c.id)
  );

  function handleAgregarCompetencia() {
    setErrores([]);
    const idComp = Number(competenciaSeleccionada);
    const puntaje = Number(puntajeInput);

    if (!idComp) {
      setErrores(["Seleccioná una competencia válida para agregar."]);
      return;
    }
    if (Number.isNaN(puntaje) || puntaje < 0 || puntaje > 10) {
      setErrores(["El puntaje mínimo debe ser un número entre 0 y 10."]);
      return;
    }

    const compObj = competencias.find((c) => c.id === idComp);
    if (!compObj) return;

    const nuevasFilas = [
      ...filasCompetencias,
      {
        idCompetencia: compObj.id,
        nombreCompetencia: compObj.nombre,
        puntajeMinimo: puntajeInput,
      },
    ];
    setFilasCompetencias(nuevasFilas);

    const restantes = competencias.filter(
      (c) => !nuevasFilas.some((f) => f.idCompetencia === c.id)
    );
    setCompetenciaSeleccionada(restantes.length > 0 ? String(restantes[0].id) : "");
  }

  function handleQuitarCompetencia(idCompetencia: number) {
    const nuevasFilas = filasCompetencias.filter(
      (f) => f.idCompetencia !== idCompetencia
    );
    setFilasCompetencias(nuevasFilas);
    if (!competenciaSeleccionada) {
      setCompetenciaSeleccionada(String(idCompetencia));
    }
  }

  async function handleSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setErrores([]);
    setGuardando(true);

    try {
      await crearPuesto({
        codigo,
        nombre,
        descripcion,
        idEmpresa: Number(idEmpresa),
        competenciasRequeridas: filasCompetencias.map((f) => ({
          idCompetencia: f.idCompetencia,
          puntajeMinimo: Number(f.puntajeMinimo),
        })),
      });
      router.push("/puestos");
    } catch (err) {
      if (err instanceof ApiError) {
        setErrores(err.errores);
      } else {
        setErrores(["Ocurrió un error inesperado al registrar el puesto."]);
      }
      setGuardando(false);
    }
  }

  return (
    <div className="max-w-3xl mx-auto space-y-6">
      {/* Encabezado */}
      <div className="flex items-center justify-between gap-4">
        <div>
          <span className="text-xs font-mono font-semibold text-blue-700 bg-blue-50 px-2 py-0.5 rounded">
            CU 009
          </span>
          <h1 className="mt-1 text-2xl font-bold text-slate-900">
            Dar de Alta Puesto
          </h1>
          <p className="text-sm text-slate-600">
            Completá los datos del puesto y asigná al menos una competencia requerida.
          </p>
        </div>

        <Link
          href="/puestos"
          className="rounded-lg border border-slate-300 bg-white px-3.5 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 transition-colors"
        >
          ← Volver
        </Link>
      </div>

      {/* Errores de validación */}
      {errores.length > 0 && (
        <div className="rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-800">
          <p className="font-semibold mb-1">Revisá los siguientes puntos:</p>
          <ul className="list-disc list-inside space-y-0.5">
            {errores.map((err, idx) => (
              <li key={idx}>{err}</li>
            ))}
          </ul>
        </div>
      )}

      {cargandoCatalogos ? (
        <div className="bg-white border border-slate-200 rounded-xl p-8 text-center text-sm text-slate-500">
          Cargando empresas y competencias...
        </div>
      ) : (
        <form
          onSubmit={handleSubmit}
          className="bg-white border border-slate-200 rounded-xl p-6 shadow-sm space-y-6"
        >
          {/* Datos generales */}
          <div className="space-y-4">
            <h2 className="text-base font-semibold text-slate-900 border-b border-slate-100 pb-2">
              Datos del Puesto
            </h2>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label
                  htmlFor="puesto-codigo"
                  className="block text-xs font-medium text-slate-700 mb-1"
                >
                  Código *
                </label>
                <input
                  id="puesto-codigo"
                  type="text"
                  required
                  maxLength={20}
                  value={codigo}
                  onChange={(e) => setCodigo(e.target.value)}
                  placeholder="Ej: QA-SR-01"
                  className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm font-mono uppercase text-slate-900 placeholder:text-slate-400 focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20"
                />
              </div>

              <div>
                <label
                  htmlFor="puesto-empresa"
                  className="block text-xs font-medium text-slate-700 mb-1"
                >
                  Empresa *
                </label>
                <select
                  id="puesto-empresa"
                  required
                  value={idEmpresa}
                  onChange={(e) => setIdEmpresa(e.target.value)}
                  className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20"
                >
                  <option value="">Seleccionar empresa...</option>
                  {empresas.map((emp) => (
                    <option key={emp.id} value={emp.id}>
                      {emp.nombre}
                    </option>
                  ))}
                </select>
              </div>
            </div>

            <div>
              <label
                htmlFor="puesto-nombre"
                className="block text-xs font-medium text-slate-700 mb-1"
              >
                Nombre del Puesto *
              </label>
              <input
                id="puesto-nombre"
                type="text"
                required
                maxLength={100}
                value={nombre}
                onChange={(e) => setNombre(e.target.value)}
                placeholder="Ej: Analista de Aseguramiento de Calidad"
                className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 placeholder:text-slate-400 focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20"
              />
            </div>

            <div>
              <label
                htmlFor="puesto-descripcion"
                className="block text-xs font-medium text-slate-700 mb-1"
              >
                Descripción *
              </label>
              <textarea
                id="puesto-descripcion"
                required
                rows={3}
                maxLength={255}
                value={descripcion}
                onChange={(e) => setDescripcion(e.target.value)}
                placeholder="Responsabilidades principales y perfil buscado..."
                className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 placeholder:text-slate-400 focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20"
              />
            </div>
          </div>

          {/* Competencias requeridas */}
          <div className="space-y-4">
            <h2 className="text-base font-semibold text-slate-900 border-b border-slate-100 pb-2">
              Competencias Requeridas *
            </h2>

            <div className="grid grid-cols-1 sm:grid-cols-12 gap-3 items-end bg-slate-50 p-4 rounded-lg border border-slate-200">
              <div className="sm:col-span-7">
                <label
                  htmlFor="select-competencia"
                  className="block text-xs font-medium text-slate-700 mb-1"
                >
                  Competencia
                </label>
                <select
                  id="select-competencia"
                  value={competenciaSeleccionada}
                  onChange={(e) => setCompetenciaSeleccionada(e.target.value)}
                  disabled={competenciasDisponibles.length === 0}
                  className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 disabled:bg-slate-100 disabled:text-slate-400 focus:border-blue-500 focus:outline-none"
                >
                  {competenciasDisponibles.length === 0 ? (
                    <option value="">Todas las competencias ya fueron agregadas</option>
                  ) : (
                    competenciasDisponibles.map((c) => (
                      <option key={c.id} value={c.id}>
                        {c.nombre}
                      </option>
                    ))
                  )}
                </select>
              </div>

              <div className="sm:col-span-3">
                <label
                  htmlFor="input-puntaje"
                  className="block text-xs font-medium text-slate-700 mb-1"
                >
                  Puntaje Mínimo (0-10)
                </label>
                <input
                  id="input-puntaje"
                  type="number"
                  min="0"
                  max="10"
                  step="0.5"
                  value={puntajeInput}
                  onChange={(e) => setPuntajeInput(e.target.value)}
                  className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-blue-500 focus:outline-none"
                />
              </div>

              <div className="sm:col-span-2">
                <button
                  type="button"
                  onClick={handleAgregarCompetencia}
                  disabled={competenciasDisponibles.length === 0}
                  className="w-full rounded-lg bg-slate-800 px-3 py-2 text-sm font-medium text-white hover:bg-slate-700 disabled:opacity-40 transition-colors"
                >
                  Agregar
                </button>
              </div>
            </div>

            {filasCompetencias.length === 0 ? (
              <p className="text-xs text-slate-500 italic">
                Aún no agregaste competencias. Seleccioná una arriba y tocá &ldquo;Agregar&rdquo;.
              </p>
            ) : (
              <div className="border border-slate-200 rounded-lg overflow-hidden">
                <table className="w-full text-left text-sm">
                  <thead>
                    <tr className="bg-slate-50 border-b border-slate-200 text-xs font-semibold uppercase text-slate-600">
                      <th className="py-2.5 px-4">Competencia</th>
                      <th className="py-2.5 px-4">Puntaje Mínimo</th>
                      <th className="py-2.5 px-4 text-right">Quitar</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-200">
                    {filasCompetencias.map((fila) => (
                      <tr key={fila.idCompetencia}>
                        <td className="py-2.5 px-4 font-medium text-slate-800">
                          {fila.nombreCompetencia}
                        </td>
                        <td className="py-2.5 px-4 font-mono text-blue-700 font-semibold">
                          {Number(fila.puntajeMinimo).toFixed(1)}
                        </td>
                        <td className="py-2.5 px-4 text-right">
                          <button
                            type="button"
                            onClick={() => handleQuitarCompetencia(fila.idCompetencia)}
                            className="text-xs font-medium text-red-600 hover:text-red-800"
                          >
                            Eliminar
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>

          {/* Botones de envío */}
          <div className="flex items-center justify-end gap-3 pt-4 border-t border-slate-100">
            <Link
              href="/puestos"
              className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 transition-colors"
            >
              Cancelar
            </Link>
            <button
              type="submit"
              disabled={guardando}
              className="rounded-lg bg-blue-600 px-5 py-2 text-sm font-medium text-white shadow-sm hover:bg-blue-700 disabled:opacity-50 transition-colors"
            >
              {guardando ? "Guardando..." : "Guardar Puesto"}
            </button>
          </div>
        </form>
      )}
    </div>
  );
}