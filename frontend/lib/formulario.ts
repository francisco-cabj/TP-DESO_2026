import { ApiError } from "./api";

/**
 * Reproduce un sonido suave y corto (440 Hz, ~200 ms).
 * Si el navegador no permite audio, no falla.
 */
export function emitirAlertaSonora(): void {
  try {
    const AudioCtx =
      window.AudioContext ??
      (window as unknown as { webkitAudioContext?: typeof AudioContext }).webkitAudioContext;
    if (!AudioCtx) return;

    const contexto = new AudioCtx();
    const oscilador = contexto.createOscillator();
    const ganancia = contexto.createGain();
    const ahora = contexto.currentTime;

    oscilador.type = "sine";
    oscilador.frequency.setValueAtTime(440, ahora);

    ganancia.gain.setValueAtTime(0, ahora);
    ganancia.gain.linearRampToValueAtTime(0.05, ahora + 0.02);
    ganancia.gain.linearRampToValueAtTime(0, ahora + 0.2);

    oscilador.connect(ganancia);
    ganancia.connect(contexto.destination);

    oscilador.onended = () => {
      contexto.close().catch(() => {});
    };
    oscilador.start(ahora);
    oscilador.stop(ahora + 0.2);
  } catch {
    // El navegador no permite audio: se ignora sin fallar.
  }
}

/**
 * Pasa el valor del campo a mayúsculas conservando la posición del cursor.
 * Devuelve el valor resultante.
 */
export function aMayusculas(elemento: HTMLInputElement | HTMLTextAreaElement): string {
  const original = elemento.value;
  const mayusculas = original.toUpperCase();
  if (mayusculas === original) return original;

  const inicio = elemento.selectionStart;
  const fin = elemento.selectionEnd;

  elemento.value = mayusculas;
  if (inicio !== null && fin !== null) {
    elemento.setSelectionRange(inicio, fin);
  }
  return mayusculas;
}

/**
 * Extrae los mensajes de error de una excepción de la API,
 * o devuelve el mensaje genérico si no es un ApiError.
 */
export function obtenerErrores(err: unknown, mensajeGenerico: string): string[] {
  if (err instanceof ApiError) return err.errores;
  return [mensajeGenerico];
}
