"use client";

import { useEffect, useId, useRef } from "react";

interface DialogoConfirmacionProps {
  abierto: boolean;
  mensaje: string;
  onSi: () => void;
  onNo: () => void;
}

export function DialogoConfirmacion({
  abierto,
  mensaje,
  onSi,
  onNo,
}: DialogoConfirmacionProps) {
  const dialogRef = useRef<HTMLDialogElement>(null);
  const botonSiRef = useRef<HTMLButtonElement>(null);
  const idMensaje = useId();

  useEffect(() => {
    const dialog = dialogRef.current;
    if (!dialog) return;

    if (abierto && !dialog.open) {
      dialog.showModal();
      botonSiRef.current?.focus();
    } else if (!abierto && dialog.open) {
      dialog.close();
    }
  }, [abierto]);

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
      <p id={idMensaje} className="text-sm text-slate-800">
        {mensaje}
      </p>
      <p className="mt-3 text-sm font-medium text-slate-700">¿Desea cargar otra?</p>

      <div className="mt-5 flex justify-end gap-3">
        <button
          ref={botonSiRef}
          type="button"
          onClick={onSi}
          className="rounded-lg bg-blue-600 px-5 py-2 text-sm font-medium text-white shadow-sm hover:bg-blue-700 transition-colors"
        >
          SI
        </button>
        <button
          type="button"
          onClick={onNo}
          className="rounded-lg border border-slate-300 bg-white px-5 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 transition-colors"
        >
          NO
        </button>
      </div>
    </dialog>
  );
}
