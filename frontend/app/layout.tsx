import type { Metadata } from "next";
import Link from "next/link";
import { Geist, Geist_Mono } from "next/font/google";
import "./globals.css";

const geistSans = Geist({
  variable: "--font-geist-sans",
  subsets: ["latin"],
});

const geistMono = Geist_Mono({
  variable: "--font-geist-mono",
  subsets: ["latin"],
});

export const metadata: Metadata = {
  title: "Capit@l Humano — Evaluación de Competencias",
  description: "Sistema de Gestión de Puestos, Competencias y Evaluaciones",
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html
      lang="es"
      className={`${geistSans.variable} ${geistMono.variable} h-full antialiased`}
    >
      <body className="min-h-full flex flex-col bg-slate-50 text-slate-900 font-sans">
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
                href="/puestos"
                className="px-3 py-1.5 rounded-md text-slate-300 hover:text-white hover:bg-slate-800 transition-colors"
              >
                Gestionar Puestos
              </Link>
              <Link
                href="/puestos/nuevo"
                className="px-3 py-1.5 rounded-md text-slate-300 hover:text-white hover:bg-slate-800 transition-colors"
              >
                Alta de Puesto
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
                href="/reportes/orden-merito"
                className="px-3 py-1.5 rounded-md bg-blue-600/20 text-blue-300 hover:bg-blue-600 hover:text-white transition-colors font-medium"
              >
                Orden de Mérito
              </Link>
            </nav>
          </div>
        </header>

        <main className="flex-1 max-w-6xl w-full mx-auto px-4 sm:px-6 py-8">
          {children}
        </main>

        <footer className="border-t border-slate-200 bg-white py-4 text-center text-xs text-slate-500">
          Capit@l Humano · Diseño de Sistemas 2026 — UTN FRSF
        </footer>
      </body>
    </html>
  );
}