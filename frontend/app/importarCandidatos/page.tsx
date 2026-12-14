"use client";

import { useEffect, useState } from "react";

interface ErrorImportacionDTO {
  fila: number;
  detalle: string;
}

interface ResultadoImportacionCsvDTO {
  totalFilasProcesadas: number;
  importadosExitosos: number;
  filasConError: number;
  duracionMs: number;
  errores: ErrorImportacionDTO[];
}

const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080/api";

const CABECERA_CSV =
  "Nro candidato;Apellido;Nombre;Nro documento;Tipo documento;Fecha de nacimiento;Género;Nacionalidad;Email;Escolaridad;Eliminado";

export default function ImportarCandidatosCsvPage() {
  const [archivo, setArchivo] = useState<File | null>(null);
  const [importando, setImportando] = useState(false);
  const [progreso, setProgreso] = useState(0);
  const [elapsedMs, setElapsedMs] = useState(0);
  const [resultado, setResultado] = useState<ResultadoImportacionCsvDTO | null>(null);
  const [errorGeneral, setErrorGeneral] = useState<string | null>(null);

  // Reloj / cronómetro y avance visual mientras dura la importación
  useEffect(() => {
    if (!importando) return;

    const inicio = performance.now();
    const intervalo = setInterval(() => {
      const transcurrido = Math.floor(performance.now() - inicio);
      setElapsedMs(transcurrido);
      setProgreso((prev) => (prev < 92 ? prev + 4 : prev));
    }, 100);

    return () => clearInterval(intervalo);
  }, [importando]);

  function formatearReloj(ms: number): string {
    const totalSegundos = Math.floor(ms / 1000);
    const minutos = String(Math.floor(totalSegundos / 60)).padStart(2, "0");
    const segundos = String(totalSegundos % 60).padStart(2, "0");
    const decimas = Math.floor((ms % 1000) / 100);
    return `${minutos}:${segundos}.${decimas}`;
  }

  function descargarPlantillaCsv() {
    const ejemplo = `${CABECERA_CSV}\n1001;Pérez;Juan;30123456;DNI;1994-05-18;H;Argentina;juan.perez@ejemplo.com;Universitario;False\n`;
    const blob = new Blob([ejemplo], { type: "text/csv;charset=utf-8;" });
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = "plantilla_candidatos.csv";
    link.click();
    URL.revokeObjectURL(url);
  }

  async function handleImportar(e: React.FormEvent) {
    e.preventDefault();
    if (!archivo) {
      setErrorGeneral("Seleccione un archivo CSV antes de importar.");
      return;
    }

    setErrorGeneral(null);
    setResultado(null);
    setProgreso(8);
    setElapsedMs(0);
    setImportando(true);

    try {
      const formData = new FormData();
      formData.append("archivo", archivo);

      const response = await fetch(`${API_URL}/candidatos/importar-csv`, {
        method: "POST",
        body: formData,
      });

      const data = await response.json().catch(() => null);
      if (!response.ok) {
        const detalle = Array.isArray(data?.errores)
          ? data.errores.join(" | ")
          : data?.mensaje ?? data?.message;
        throw new Error(detalle ?? "Error al importar el archivo CSV.");
      }

      setProgreso(100);
      setResultado(data);
    } catch (err: unknown) {
      setErrorGeneral(err instanceof Error ? err.message : "Error inesperado.");
    } finally {
      setImportando(false);
    }
  }

  return (
    <main className="min-h-screen bg-slate-50 p-6 text-slate-900">
      <div className="mx-auto max-w-3xl space-y-6">
        <header className="flex items-center justify-between">
          <div>
            <p className="text-xs text-slate-500">Menú Principal &gt; Candidatos &gt; Importar CSV</p>
            <h1 className="text-2xl font-bold">Importar Candidatos (CU06)</h1>
          </div>
          <button
            type="button"
            onClick={descargarPlantillaCsv}
            className="rounded border border-slate-300 bg-white px-3 py-2 text-xs font-medium text-slate-700 hover:bg-slate-100"
          >
            Descargar plantilla CSV
          </button>
        </header>

        <section className="rounded-lg border bg-white p-6 shadow-sm">
          <p className="text-xs text-slate-600">
            Columnas separadas por <strong>;</strong>:{" "}
            <code className="break-all text-[11px]">{CABECERA_CSV}</code>
          </p>

          <form onSubmit={handleImportar} className="mt-4 space-y-4">
            <input
              type="file"
              accept=".csv,text/csv"
              disabled={importando}
              onChange={(e) => setArchivo(e.target.files?.[0] ?? null)}
              className="block w-full text-sm text-slate-700 file:mr-4 file:rounded file:border-0 file:bg-blue-50 file:px-4 file:py-2 file:text-sm file:font-semibold file:text-blue-700 hover:file:bg-blue-100"
            />

            <button
              type="submit"
              disabled={importando || !archivo}
              className="rounded bg-blue-600 px-5 py-2 text-sm font-semibold text-white hover:bg-blue-700 disabled:opacity-50"
            >
              {importando ? "Importando..." : "Importar Candidatos"}
            </button>
          </form>

          {/* Reloj y barra de estado de avance durante la importación */}
          {importando && (
            <div className="mt-6 rounded-md border border-blue-200 bg-blue-50/60 p-4">
              <div className="flex items-center justify-between text-sm font-medium text-blue-900">
                <span>Procesando archivo CSV...</span>
                <span className="font-mono tabular-nums">
                  Reloj: {formatearReloj(elapsedMs)} &bull; {progreso}%
                </span>
              </div>
              <div className="mt-2 h-3 w-full overflow-hidden rounded-full bg-blue-200">
                <div
                  className="h-full bg-blue-600 transition-all duration-150"
                  style={{ width: `${progreso}%` }}
                />
              </div>
            </div>
          )}

          {errorGeneral && (
            <div className="mt-4 rounded border border-red-300 bg-red-50 p-3 text-sm text-red-700">
              {errorGeneral}
            </div>
          )}
        </section>

        {resultado && (
          <section className="rounded-lg border bg-white p-6 shadow-sm">
            <h2 className="text-lg font-semibold">Resumen de Importación</h2>
            <div className="mt-3 grid grid-cols-2 gap-4 text-sm sm:grid-cols-4">
              <div className="rounded bg-slate-50 p-3">
                <span className="text-xs text-slate-500">Filas procesadas</span>
                <p className="text-lg font-bold">{resultado.totalFilasProcesadas}</p>
              </div>
              <div className="rounded bg-emerald-50 p-3">
                <span className="text-xs text-emerald-700">Importados</span>
                <p className="text-lg font-bold text-emerald-800">{resultado.importadosExitosos}</p>
              </div>
              <div className="rounded bg-red-50 p-3">
                <span className="text-xs text-red-700">Con error</span>
                <p className="text-lg font-bold text-red-800">{resultado.filasConError}</p>
              </div>
              <div className="rounded bg-slate-50 p-3">
                <span className="text-xs text-slate-500">Tiempo total</span>
                <p className="font-mono text-lg font-bold">{formatearReloj(resultado.duracionMs)}</p>
              </div>
            </div>

            {resultado.errores.length > 0 && (
              <div className="mt-4">
                <h3 className="text-sm font-semibold text-red-700">Detalle de errores:</h3>
                <ul className="mt-2 list-disc space-y-1 pl-5 text-xs text-red-700">
                  {resultado.errores.map((err, idx) => (
                    <li key={idx}>
                      Fila {err.fila}: {err.detalle}
                    </li>
                  ))}
                </ul>
              </div>
            )}
          </section>
        )}
      </div>
    </main>
  );
}