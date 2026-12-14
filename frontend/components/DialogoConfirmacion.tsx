"use client";

import { useEffect, useId, useRef } from "react";

interface DialogoConfirmacionProps {
  abierto: boolean;
  mensaje: string;
  variante?: "alta" | "eliminacion";
  onSi: () => void;
  onNo: () => void;
}

export function DialogoConfirmacion({
  abierto,
  mensaje,
  variante = "alta",
  onSi,
  onNo,
}: DialogoConfirmacionProps) {
  const dialogRef = useRef<HTMLDialogElement>(null);
  const botonSiRef = useRef<HTMLButtonElement>(null);
  const botonNoRef = useRef<HTMLButtonElement>(null);
  const idMensaje = useId();
  const esEliminacion = variante === "eliminacion";

  useEffect(() => {
    const dialog = dialogRef.current;
    if (!dialog) return;

    if (abierto && !dialog.open) {
      dialog.showModal();
      const botonInicial = esEliminacion ? botonNoRef : botonSiRef;
      botonInicial.current?.focus();
    } else if (!abierto && dialog.open) {
      dialog.close();
    }
  }, [abierto, esEliminacion]);

  return (
    <dialog
      ref={dialogRef}
      aria-labelledby={idMensaje}
      onCancel={(e) => {
        e.preventDefault();
        onNo();
      }}
      className="m-auto w-full max-w-md rounded-xl border border-slate-200 bg-white p-6 text-slate-900 shadow-xl backdrop:bg-slate-900/50"
    >
      <p id={idMensaje} className="wrap-break-word text-sm text-slate-800">
        {mensaje}
      </p>
      {!esEliminacion && (
        <p className="mt-3 text-sm font-medium text-slate-700">¿Desea cargar otra?</p>
      )}

      <div className="mt-5 flex justify-end gap-3">
        <button
          ref={botonSiRef}
          type="button"
          onClick={onSi}
          className={`rounded-lg px-5 py-2 text-sm font-medium text-white shadow-sm transition-colors ${
            esEliminacion ? "bg-red-600 hover:bg-red-700" : "bg-blue-600 hover:bg-blue-700"
          }`}
        >
          {esEliminacion ? "ELIMINAR" : "SI"}
        </button>
        <button
          ref={botonNoRef}
          type="button"
          onClick={onNo}
          className="rounded-lg border border-slate-300 bg-white px-5 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 transition-colors"
        >
          {esEliminacion ? "CANCELAR" : "NO"}
        </button>
      </div>
    </dialog>
  );
}
