 "use client";

import { FormEvent, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { ApiError, iniciarSesionConsultor } from "@/lib/api";

export default function LoginPage() {
  const router = useRouter();
  const [usuario, setUsuario] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [cargando, setCargando] = useState(false);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError("");
    setCargando(true);

    try {
      const consultor = await iniciarSesionConsultor({ usuario, password });
      localStorage.setItem("consultor", JSON.stringify(consultor));
      router.push("/");
    } catch (e) {
      setError(e instanceof ApiError ? e.errores.join(" | ") : "No se pudo iniciar sesión.");
    } finally {
      setCargando(false);
    }
  }

  return (
    <main className="flex min-h-screen items-center justify-center bg-zinc-50 px-6 dark:bg-black">
      <form
        onSubmit={handleSubmit}
        className="flex w-full max-w-md flex-col gap-5 rounded-xl border border-zinc-200 bg-white p-8 shadow-sm dark:border-zinc-800 dark:bg-zinc-950"
      >
        <h1 className="text-2xl font-semibold text-black dark:text-zinc-50">
          Inicie sesión como consultor
        </h1>

        <label className="flex flex-col gap-2 text-sm font-medium text-zinc-700 dark:text-zinc-300">
          Nombre de usuario
          <input
            value={usuario}
            onChange={(event) => setUsuario(event.target.value)}
            className="rounded-lg border border-zinc-300 px-3 py-2 text-base dark:border-zinc-700 dark:bg-black"
            placeholder="Ingrese su nombre de usuario"
            autoComplete="username"
          />
        </label>

        <label className="flex flex-col gap-2 text-sm font-medium text-zinc-700 dark:text-zinc-300">
          Contraseña
          <input
            value={password}
            onChange={(event) => setPassword(event.target.value)}
            className="rounded-lg border border-zinc-300 px-3 py-2 text-base dark:border-zinc-700 dark:bg-black"
            placeholder="Ingrese su contraseña"
            type="password"
            autoComplete="current-password"
          />
        </label>

        {error && (
          <p role="alert" className="text-sm text-red-600">
            {error}
          </p>
        )}

        <button
          type="submit"
          disabled={cargando}
          className="rounded-full bg-black px-5 py-3 font-medium text-white disabled:cursor-not-allowed disabled:opacity-60 dark:bg-zinc-100 dark:text-black"
        >
          {cargando ? "Accediendo..." : "Acceder"}
        </button>

        <div className="border-t border-zinc-200 pt-5 dark:border-zinc-800">
          <p className="mb-3 text-center text-sm text-zinc-600 dark:text-zinc-400">
            ¿Vas a realizar una evaluación?
          </p>
          <Link
            href="/cuestionario"
            className="block rounded-full border border-zinc-300 px-5 py-3 text-center font-medium text-zinc-800 hover:bg-zinc-100 dark:border-zinc-700 dark:text-zinc-100 dark:hover:bg-zinc-900"
          >
            Ingresar como candidato
          </Link>
        </div>
      </form>
    </main>
  );
}