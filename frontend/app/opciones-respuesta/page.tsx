"use client";

import { Suspense, useCallback, useEffect, useId, useRef, useState, FormEvent } from "react";
import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import { buscarOpcionesRespuesta, ConjuntoOpcionesDTO } from "../../lib/api";
import { obtenerErrores } from "../../lib/formulario";
import { MensajesError } from "../../components/MensajesError";
import { ReiniciarAlSalir } from "../../components/ReiniciarAlSalir";

const ERROR_CONEXION =
  "No se pudo conectar con el servidor. Verificá que el backend esté corriendo en http://localhost:8080.";

/** CU 024 - Búsqueda de opciones de respuesta. */
function OpcionesRespuestaContenido() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const nombreParam = searchParams.get("nombre");
  const idBase = useId();

  const [nombre, setNombre] = useState(nombreParam ?? "");
  const [ultimaBusqueda, setUltimaBusqueda] = useState<string | null>(null);
  const [opciones, setOpciones] = useState<ConjuntoOpcionesDTO[]>([]);
  const [cargando, setCargando] = useState(false);
  const [errores, setErrores] = useState<string[]>([]);
  const [seleccionado, setSeleccionado] = useState<number | null>(null);

  const ultimaPeticion = useRef(0);
  const parametroConsultado = useRef<string | null | undefined>(undefined);

  const ejecutarBusqueda = useCallback(async (texto: string | null) => {
    const peticion = ++ultimaPeticion.current;
    setUltimaBusqueda(texto);
    setErrores([]);
    setSeleccionado(null);
    if (texto === null) {
      setOpciones([]);
      setCargando(false);
      return;
    }
    setCargando(true);
    try {
      const data = await buscarOpcionesRespuesta(texto);
      if (peticion !== ultimaPeticion.current) return;
      setOpciones(data);
    } catch (err) {
      if (peticion !== ultimaPeticion.current) return;
      setOpciones([]);
      setErrores(obtenerErrores(err, ERROR_CONEXION));
    } finally {
      if (peticion === ultimaPeticion.current) setCargando(false);
    }
  }, []);

  // Si el parámetro existe al entrar (o cambia por navegación), se busca; sin parámetro, pantalla en blanco.
  useEffect(() => {
    if (nombreParam === parametroConsultado.current) return;
    parametroConsultado.current = nombreParam;
    setNombre(nombreParam ?? "");
    void ejecutarBusqueda(nombreParam);
  }, [nombreParam, ejecutarBusqueda]);

  function handleBuscar(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    const texto = nombre.trim();
    parametroConsultado.current = texto;
    void ejecutarBusqueda(texto);
    router.replace(`/opciones-respuesta?nombre=${encodeURIComponent(texto)}`, { scroll: false });
  }

  const hrefNuevo =
    ultimaBusqueda === null
      ? "/opciones-respuesta/nueva"
      : `/opciones-respuesta/nueva?nombre=${encodeURIComponent(ultimaBusqueda)}`;

  const busquedaRealizada = ultimaBusqueda !== null;

  return (
    <div className="space-y-6">
      <div>
        <span className="text-xs font-mono font-semibold text-blue-700 bg-blue-50 px-2 py-0.5 rounded">
          CU 024
        </span>
        <h1 className="mt-1 text-2xl font-bold text-slate-900">Opciones de Respuestas</h1>
        <p className="text-sm text-slate-600">
          Buscá las opciones de respuesta registradas por nombre.
        </p>
      </div>

      <form
        onSubmit={handleBuscar}
        className="bg-white border border-slate-200 rounded-xl p-5 shadow-sm space-y-4"
      >
        <div>
          <label
            htmlFor={`${idBase}-nombre`}
            className="block text-xs font-medium text-slate-700 mb-1"
          >
            Nombre de la opción de respuesta
          </label>
          <input
            id={`${idBase}-nombre`}
            type="text"
            value={nombre}
            onChange={(e) => setNombre(e.target.value)}
            className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 placeholder:text-slate-400 focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500/20"
          />
        </div>

        <div className="flex items-center justify-end gap-2">
          <button
            type="submit"
            disabled={cargando}
            className="rounded-lg bg-slate-900 px-4 py-2 text-sm font-medium text-white hover:bg-slate-800 disabled:opacity-50 transition-colors"
          >
            {cargando ? "Buscando..." : "Buscar"}
          </button>
          <Link
            href={hrefNuevo}
            className="rounded-lg bg-blue-600 px-4 py-2 text-sm font-medium text-white shadow-sm hover:bg-blue-700 transition-colors"
          >
            Nuevo
          </Link>
        </div>
      </form>

      <MensajesError errores={errores} titulo="No se pudo completar la consulta:" />

      {busquedaRealizada && (
        <div className="bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden">
          {cargando ? (
            <div className="p-8 text-center text-sm text-slate-500" role="status">
              Cargando opciones de respuesta...
            </div>
          ) : opciones.length === 0 ? (
            errores.length === 0 && (
              <div className="p-8 text-center">
                <p className="text-sm font-medium text-slate-700">
                  No se encontraron opciones de respuesta con el criterio ingresado.
                </p>
              </div>
            )
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-left border-collapse text-sm">
                <thead>
                  <tr className="border-b border-slate-200 bg-slate-50 text-xs font-semibold uppercase tracking-wider text-slate-600">
                    <th className="py-3 px-4 w-10">
                      <span className="sr-only">Seleccionar</span>
                    </th>
                    <th className="py-3 px-4">Nombre</th>
                    <th className="py-3 px-4">Descripción</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-200">
                  {opciones.map((o) => (
                    <tr
                      key={o.id}
                      onClick={() => setSeleccionado(o.id)}
                      className={`cursor-pointer hover:bg-slate-50/80 ${
                        seleccionado === o.id ? "bg-blue-50" : ""
                      }`}
                    >
                      <td className="py-3.5 px-4">
                        <input
                          type="radio"
                          name={`${idBase}-seleccion`}
                          aria-label={`Seleccionar ${o.nombre}`}
                          checked={seleccionado === o.id}
                          onChange={() => setSeleccionado(o.id)}
                          onClick={(e) => e.stopPropagation()}
                          className="h-4 w-4 accent-blue-600"
                        />
                      </td>
                      <td className="py-3.5 px-4 font-medium text-slate-900">{o.nombre}</td>
                      <td className="py-3.5 px-4 text-slate-700">{o.descripcion}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}

      {busquedaRealizada && (
        <div className="flex items-center justify-end gap-3">
          <p className="text-xs text-slate-500">
            Modificar y Eliminar todavía no están disponibles (CU 030 y CU 031).
          </p>
          <button
            type="button"
            disabled
            className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 disabled:opacity-40"
          >
            Modificar
          </button>
          <button
            type="button"
            disabled
            className="rounded-lg border border-red-200 bg-white px-4 py-2 text-sm font-medium text-red-700 disabled:opacity-40"
          >
            Eliminar
          </button>
        </div>
      )}
    </div>
  );
}

export default function OpcionesRespuestaPage() {
  return (
    <ReiniciarAlSalir>
      <Suspense fallback={null}>
        <OpcionesRespuestaContenido />
      </Suspense>
    </ReiniciarAlSalir>
  );
}
