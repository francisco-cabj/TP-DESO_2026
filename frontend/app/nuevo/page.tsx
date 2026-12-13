"use client";

import { useState, FormEvent } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { crearCompetencia, ApiError } from "../../../lib/api";

export default function AltaCompetenciaPage() {
  const router = useRouter();
  const [codigo, setCodigo] = useState("");
  const [nombre, setNombre] = useState("");
  const [descripcion, setDescripcion] = useState("");
  const [tipo, setTipo] = useState<"TECNICA" | "ACTITUDINAL">("TECNICA");
  const [tecnologia, setTecnologia] = useState("");
  const [comportamiento, setComportamiento] = useState("");
  const [guardando, setGuardando] = useState(false);
  const [errores, setErrores] = useState<string[]>([]);

  async function handleSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setGuardando(true);
    setErrores([]);

    try {
      await crearCompetencia({
        codigo,
        nombre,
        descripcion,
        tipo,
        tecnologia: tipo === "TECNICA" ? tecnologia : null,
        comportamiento: tipo === "ACTITUDINAL" ? comportamiento : null,
      });
      router.push("/competencias");
    } catch (err) {
      if (err instanceof ApiError) {
        setErrores(err.errores);
      } else {
        setErrores([
          "No se pudo conectar con el servidor. Verificá que el backend esté corriendo en http://localhost:8080.",
        ]);
      }
    } finally {
      setGuardando(false);
    }
  }

  return (
    <div className="max-w-2xl mx-auto space-y-6">
      <div>
        <span className="text-xs font-mono font-semibold text-blue-700 bg-blue-50 px-2 py-0.5 rounded">
          CU 013
        </span>
        <h1 className="mt-1 text-2xl font-bold text-slate-900">
          Dar de Alta Competencia
        </h1>
        <p className="text-sm text-slate-600">
          Registrá una nueva competencia técnica o actitudinal para asociarla a puestos de trabajo.
        </p>
      </div>

      {errores.length > 0 && (
        <div className="rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-800">
          <p className="font-semibold mb-1">Revisá los siguientes errores:</p>
          <ul className="list-disc list-inside space-y-0.5">
            {errores.map((err, idx) => (
              <li key={idx}>{err}</li>
            ))}
          </ul>
        </div>
      )}

      <form
        onSubmit={handleSubmit}
        className="bg-white border border-slate-200 rounded-xl p-6 shadow-sm space-y-5"
      >
        <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
          <div>
            <label
              htmlFor="comp-codigo"
              className="block text-xs font-medium text-slate-700 mb-1"
            >
              Código *
            </label>
            <input
              id="comp-codigo"
              type="text"
              required
              maxLength={20}
              value={codigo}
              onChange={(e) => setCodigo(e.target.value.toUpperCase())}
              placeholder="Ej: COMP-004"
              className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm font-mono text-slate-900 focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20"
            />
          </div>

          <div className="sm:col-span-2">
            <label
              htmlFor="comp-nombre"
              className="block text-xs font-medium text-slate-700 mb-1"
            >
              Nombre de la Competencia *
            </label>
            <input
              id="comp-nombre"
              type="text"
              required
              maxLength={255}
              value={nombre}
              onChange={(e) => setNombre(e.target.value)}
              placeholder="Ej: ARQUITECTURA DE MICROSERVICIOS"
              className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20"
            />
          </div>
        </div>

        <div>
          <label
            htmlFor="comp-descripcion"
            className="block text-xs font-medium text-slate-700 mb-1"
          >
            Descripción *
          </label>
          <textarea
            id="comp-descripcion"
            required
            rows={3}
            maxLength={500}
            value={descripcion}
            onChange={(e) => setDescripcion(e.target.value)}
            placeholder="Describí el alcance y criterios de evaluación de la competencia..."
            className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20"
          />
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label
              htmlFor="comp-tipo"
              className="block text-xs font-medium text-slate-700 mb-1"
            >
              Tipo de Competencia *
            </label>
            <select
              id="comp-tipo"
              value={tipo}
              onChange={(e) => setTipo(e.target.value as "TECNICA" | "ACTITUDINAL")}
              className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20"
            >
              <option value="TECNICA">TÉCNICA</option>
              <option value="ACTITUDINAL">ACTITUDINAL</option>
            </select>
          </div>

          {tipo === "TECNICA" ? (
            <div>
              <label
                htmlFor="comp-tecnologia"
                className="block text-xs font-medium text-slate-700 mb-1"
              >
                Tecnología Asociada *
              </label>
              <input
                id="comp-tecnologia"
                type="text"
                required
                value={tecnologia}
                onChange={(e) => setTecnologia(e.target.value)}
                placeholder="Ej: DOCKER / KUBERNETES"
                className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20"
              />
            </div>
          ) : (
            <div>
              <label
                htmlFor="comp-comportamiento"
                className="block text-xs font-medium text-slate-700 mb-1"
              >
                Comportamiento Observable *
              </label>
              <input
                id="comp-comportamiento"
                type="text"
                required
                value={comportamiento}
                onChange={(e) => setComportamiento(e.target.value)}
                placeholder="Ej: LIDERAZGO COLABORATIVO"
                className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20"
              />
            </div>
          )}
        </div>

        <div className="flex items-center justify-end gap-3 pt-2 border-t border-slate-100">
          <Link
            href="/competencias"
            className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 transition-colors"
          >
            Cancelar
          </Link>
          <button
            type="submit"
            disabled={guardando}
            className="rounded-lg bg-blue-600 px-5 py-2 text-sm font-medium text-white shadow-sm hover:bg-blue-700 disabled:opacity-50 transition-colors"
          >
            {guardando ? "Guardando..." : "Guardar Competencia"}
          </button>
        </div>
      </form>
    </div>
  );
}
