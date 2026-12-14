"use client";

import { useEffect, useState, useSyncExternalStore, type ReactNode } from "react";
import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { cerrarSesionConsultor } from "@/lib/api";

function getAuthenticatedSnapshot(): boolean {
  const consultor = localStorage.getItem("consultor");
  if (!consultor) return false;

  try {
    const parsed: unknown = JSON.parse(consultor);
    if (
      typeof parsed === "object" &&
      parsed !== null &&
      "id" in parsed &&
      typeof parsed.id === "number" &&
      "usuario" in parsed &&
      typeof parsed.usuario === "string" &&
      "tipoAcceso" in parsed &&
      typeof parsed.tipoAcceso === "string"
    ) {
      return true;
    }
  } catch {
    return false;
  }

  return false;
}

function subscribeToStorage(onChange: () => void) {
  window.addEventListener("storage", onChange);
  return () => window.removeEventListener("storage", onChange);
}

export default function AppShell({ children }: { children: ReactNode }) {
  const pathname = usePathname();
  const router = useRouter();
  const [cerrandoSesion, setCerrandoSesion] = useState(false);
  const [errorCierre, setErrorCierre] = useState("");
  const authenticated = useSyncExternalStore(
    subscribeToStorage,
    getAuthenticatedSnapshot,
    () => null
  );

  useEffect(() => {
    if (pathname !== "/login" && pathname !== "/cuestionario" && authenticated === false) {
      router.replace("/login");
    }
  }, [authenticated, pathname, router]);

  if (pathname === "/login" || pathname === "/cuestionario") return children;

  if (authenticated !== true) {
    return (
      <main
        aria-busy="true"
        className="flex-1 max-w-6xl w-full mx-auto px-4 sm:px-6 py-8"
      >
        Verificando sesión...
      </main>
    );
  }

  async function cerrarSesion() {
    setCerrandoSesion(true);
    setErrorCierre("");
    try {
      await cerrarSesionConsultor();
      localStorage.removeItem("consultor");
      router.replace("/login");
    } catch {
      setErrorCierre("No se pudo cerrar la sesión. Volvé a intentarlo.");
    } finally {
      setCerrandoSesion(false);
    }
  }

  return (
    <>
      <header className="bg-slate-900 text-white shadow-sm border-b border-slate-800">
        <div className="max-w-6xl mx-auto px-4 sm:px-6 min-h-16 py-3 flex flex-wrap items-center justify-between gap-x-4 gap-y-2">
          <Link href="/" className="flex items-center gap-2.5">
            <span className="inline-flex h-8 w-8 items-center justify-center rounded-lg bg-blue-600 font-bold text-sm tracking-tight">
              CH
            </span>
            <div>
              <span className="font-semibold tracking-tight text-base">
                Capit@l Humano
              </span>
              <span className="hidden sm:inline-block ml-2 text-xs text-slate-400">
                Consultora RR.HH.
              </span>
            </div>
          </Link>

          <nav className="flex flex-wrap items-center gap-1 sm:gap-2 text-sm">
            <Link
              href="/"
              className="px-3 py-1.5 rounded-md text-slate-300 hover:text-white hover:bg-slate-800 transition-colors"
            >
              Inicio
            </Link>
            <Link
              href="/competencias"
              className="px-3 py-1.5 rounded-md text-slate-300 hover:text-white hover:bg-slate-800 transition-colors"
            >
              Competencias
            </Link>
            <Link
              href="/puestos"
              className="px-3 py-1.5 rounded-md text-slate-300 hover:text-white hover:bg-slate-800 transition-colors"
            >
              Puestos
            </Link>
            <Link
              href="/preguntas"
              className="px-3 py-1.5 rounded-md text-slate-300 hover:text-white hover:bg-slate-800 transition-colors"
            >
              Preguntas
            </Link>
            <Link
              href="/preguntas/nueva"
              className="px-3 py-1.5 rounded-md text-slate-300 hover:text-white hover:bg-slate-800 transition-colors"
            >
              Alta de Pregunta
            </Link>
            <Link
              href="/opciones-respuesta"
              className="px-3 py-1.5 rounded-md text-slate-300 hover:text-white hover:bg-slate-800 transition-colors"
            >
              Opciones de Respuestas
            </Link>
            <Link
              href="/importarCandidatos"
              className="px-3 py-1.5 rounded-md text-slate-300 hover:text-white hover:bg-slate-800 transition-colors"
            >
              Importar CSV
            </Link>
            <Link
              href="/evaluaciones/nueva"
              onClick={() => window.dispatchEvent(new Event("evaluacion:reset"))}
              className="px-3 py-1.5 rounded-md bg-emerald-600/20 text-emerald-300 hover:bg-emerald-600 hover:text-white transition-colors font-medium"
            >
              Evaluar Candidatos
            </Link>
            <Link
              href="/reportes/orden-merito"
              className="px-3 py-1.5 rounded-md bg-blue-600/20 text-blue-300 hover:bg-blue-600 hover:text-white transition-colors font-medium"
            >
              Orden de Mérito
            </Link>
            <button
              type="button"
              onClick={cerrarSesion}
              disabled={cerrandoSesion}
              className="px-3 py-1.5 rounded-md text-slate-300 hover:text-white hover:bg-slate-800 transition-colors disabled:opacity-60"
            >
              {cerrandoSesion ? "Cerrando sesión..." : "Cerrar sesión"}
            </button>
          </nav>
        </div>
        {errorCierre && (
          <p role="alert" className="max-w-6xl mx-auto px-4 sm:px-6 pb-3 text-sm text-red-200">
            {errorCierre}
          </p>
        )}
      </header>

      <main className="flex-1 max-w-6xl w-full mx-auto px-4 sm:px-6 py-8">
        {children}
      </main>

      <footer className="border-t border-slate-200 bg-white py-4 text-center text-xs text-slate-500">
        Capit@l Humano · Diseño de Sistemas 2026 — UTN FRSF
      </footer>
    </>
  );
}
