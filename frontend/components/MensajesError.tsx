"use client";

import { useEffect, useRef } from "react";

interface MensajesErrorProps {
  errores: string[];
  titulo?: string;
}

export function MensajesError({
  errores,
  titulo = "Revisá los siguientes puntos:",
}: MensajesErrorProps) {
  const contenedorRef = useRef<HTMLDivElement>(null);

  // Lleva los errores a la vista cuando cambia la lista, sin mover el foco.
  useEffect(() => {
    if (errores.length > 0) {
      contenedorRef.current?.scrollIntoView({ block: "nearest" });
    }
  }, [errores]);

  if (errores.length === 0) return null;

  return (
    <div
      ref={contenedorRef}
      role="alert"
      className="rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-800"
    >
      <p className="font-semibold mb-1">{titulo}</p>
      <ul className="list-disc list-inside space-y-0.5">
        {errores.map((err, idx) => (
          <li key={idx}>{err}</li>
        ))}
      </ul>
    </div>
  );
}
