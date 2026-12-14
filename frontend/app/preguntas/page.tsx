"use client";

import Link from "next/link";
import { useEffect, useRef, useState, type SubmitEvent } from "react";
import { DialogoConfirmacion } from "../../components/DialogoConfirmacion";
import { MensajesError } from "../../components/MensajesError";
import { ReiniciarAlSalir } from "../../components/ReiniciarAlSalir";
import { buscarPreguntas, eliminarPregunta, type FiltrosPregunta, type PreguntaResumenDTO } from "../../lib/api";
import { obtenerErrores } from "../../lib/formulario";
import { FormularioModificarPregunta } from "./FormularioModificarPregunta";
import { FormularioAltaPregunta } from "./nueva/FormularioAltaPregunta";

const campos = [
  { clave: "competencia", titulo: "Competencia", ejemplo: "Gestión de proyectos" },
  { clave: "factor", titulo: "Factor", ejemplo: "Alcance" },
  { clave: "nombrePregunta", titulo: "Nombre de pregunta", ejemplo: "WBS" },
] as const;

type Consulta =
  | { estado: "inicial" }
  | { estado: "cargando" }
  | { estado: "error"; errores: string[] }
  | { estado: "completa"; preguntas: PreguntaResumenDTO[] };

type Baja =
  | { estado: "confirmacion"; pregunta: PreguntaResumenDTO }
  | { estado: "eliminando" }
  | { estado: "eliminada"; mensaje: string }
  | { estado: "error"; errores: string[] };

function GestionarPreguntas() {
  const [vista, setVista] = useState<"listado" | "alta" | "modificacion">("listado");
  const [filtros, setFiltros] = useState<FiltrosPregunta>({});
  const [consulta, setConsulta] = useState<Consulta>({ estado: "inicial" });
  const [idSeleccionado, setIdSeleccionado] = useState<number | null>(null);
  const [baja, setBaja] = useState<Baja | null>(null);
  const ultimaBusqueda = useRef(0);
  const primerCampo = useRef<HTMLInputElement>(null);
  const avisoBaja = useRef<HTMLDialogElement>(null);
  const mostrarAviso = baja !== null && baja.estado !== "confirmacion";

  useEffect(() => {
    const aviso = avisoBaja.current;
    if (!aviso || !mostrarAviso) return;
    aviso.showModal();
    return () => aviso.close();
  }, [mostrarAviso]);

  function cambiarFiltros(nuevosFiltros: FiltrosPregunta) {
    // Una respuesta pendiente ya no corresponde a los filtros que se muestran.
    ultimaBusqueda.current++;
    setFiltros(nuevosFiltros);
    setConsulta({ estado: "inicial" });
    setIdSeleccionado(null);
  }

  function handleLimpiar() {
    cambiarFiltros({});
    primerCampo.current?.focus();
  }

  function handleBuscar(evento: SubmitEvent<HTMLFormElement>) {
    evento.preventDefault();
    if (consulta.estado !== "cargando") void consultar(filtros);
  }

  function volverDelAlta(ultimoNombreCreado: string | null) {
    setVista("listado");
    if (!ultimoNombreCreado) return;

    // El CU 020 también permite dar de alta antes de la primera búsqueda.
    const hayCriterios = Object.values(filtros).some((valor) => valor?.trim());
    const criterios = hayCriterios ? filtros : { nombrePregunta: ultimoNombreCreado };
    setFiltros(criterios);
    void consultar(criterios);
  }

  function volverDeModificacion(modificada: boolean) {
    setVista("listado");
    if (modificada) void consultar(filtros);
  }

  function solicitarBaja() {
    if (consulta.estado !== "completa" || baja !== null) return;
    const pregunta = consulta.preguntas.find((p) => p.id === idSeleccionado);
    if (pregunta) setBaja({ estado: "confirmacion", pregunta });
  }

  async function confirmarBaja() {
    if (baja?.estado !== "confirmacion") return;
    setBaja({ estado: "eliminando" });
    try {
      const { mensaje } = await eliminarPregunta(baja.pregunta.id);
      setBaja({ estado: "eliminada", mensaje });
    } catch (error) {
      const errores = obtenerErrores(
        error,
        "No se pudo conectar con el servidor. Volvé a buscar la pregunta para verificar su estado.",
      );
      setBaja({ estado: "error", errores });
    }
  }

  async function consultar(criterios: FiltrosPregunta) {
    const numeroBusqueda = ++ultimaBusqueda.current;
    setIdSeleccionado(null);
    setConsulta({ estado: "cargando" });

    try {
      const preguntas = await buscarPreguntas(criterios);
      if (numeroBusqueda === ultimaBusqueda.current) {
        setConsulta({ estado: "completa", preguntas });
      }
    } catch (error) {
      if (numeroBusqueda !== ultimaBusqueda.current) return;
      const errores = obtenerErrores(error, "No se pudo conectar con el servidor. Volvé a intentar la búsqueda.");
      setConsulta({ estado: "error", errores });
    }
  }

  if (vista === "alta") {
    return <FormularioAltaPregunta onSalir={volverDelAlta} />;
  }

  if (vista === "modificacion" && idSeleccionado !== null) {
    return <FormularioModificarPregunta idPregunta={idSeleccionado} onSalir={volverDeModificacion} />;
  }

  return (
    <div className="space-y-6">
      <div className="flex items-start justify-between gap-4">
        <div>
          <span className="rounded bg-blue-50 px-2 py-0.5 font-mono text-xs font-semibold text-blue-700">
            CU 020
          </span>
          <h1 className="mt-1 text-2xl font-bold text-slate-900">Gestionar Preguntas</h1>
          <p className="text-sm text-slate-600">Buscá preguntas activas por competencia, factor o nombre.</p>
        </div>
        <Link
          href="/"
          onNavigate={() => cambiarFiltros({})}
          className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
        >
          Salir
        </Link>
      </div>

      <form
        onSubmit={handleBuscar}
        aria-label="Buscar preguntas"
        className="space-y-4 rounded-xl border border-slate-200 bg-white p-5 shadow-sm"
      >
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
          {campos.map(({ clave, titulo, ejemplo }) => (
            <div key={clave}>
              <label htmlFor={clave} className="mb-1 block text-xs font-medium text-slate-700">
                {titulo}
              </label>
              <input
                ref={clave === "competencia" ? primerCampo : null}
                id={clave}
                name={clave}
                type="text"
                value={filtros[clave] ?? ""}
                onChange={(e) => cambiarFiltros({ ...filtros, [clave]: e.target.value })}
                placeholder={ejemplo}
                className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 placeholder:text-slate-400 focus:border-blue-500 focus:ring-2 focus:ring-blue-500/20 focus:outline-none"
              />
            </div>
          ))}
        </div>
        <div className="flex flex-wrap items-center justify-between gap-3">
          <p className="text-xs text-slate-600">Podés ingresar parte del nombre en uno o más campos.</p>
          <div className="ml-auto flex gap-2">
            <button
              type="button"
              onClick={handleLimpiar}
              className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
            >
              Limpiar
            </button>
            <button
              type="submit"
              disabled={consulta.estado === "cargando"}
              className="rounded-lg bg-slate-900 px-4 py-2 text-sm font-medium text-white hover:bg-slate-800 disabled:opacity-60"
            >
              {consulta.estado === "cargando" ? "Buscando…" : "Buscar"}
            </button>
          </div>
        </div>
        {consulta.estado === "error" && (
          <ul role="alert" className="rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-800">
            {consulta.errores.map((mensaje, indice) => <li key={indice}>{mensaje}</li>)}
          </ul>
        )}
      </form>

      <section aria-labelledby="resultados" className="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">
        <div className="flex flex-wrap items-center justify-between gap-3 border-b border-slate-200 px-5 py-4">
          <div>
            <h2 id="resultados" className="font-semibold text-slate-900">
              Resultados
              {consulta.estado === "completa" && (
                <span className="ml-2 rounded-full bg-blue-50 px-2 py-0.5 text-xs text-blue-700">
                  {consulta.preguntas.length}
                </span>
              )}
            </h2>
            {consulta.estado === "completa" && consulta.preguntas.length > 0 && (
              <p className="mt-1 text-xs text-slate-600">Seleccioná una fila para ver el enunciado completo, modificar o eliminar la pregunta.</p>
            )}
          </div>
          <div role="group" aria-label="Acciones de pregunta" className="flex flex-wrap gap-2">
            <button
              type="button"
              disabled={consulta.estado === "cargando"}
              onClick={() => setVista("alta")}
              className="rounded-lg bg-blue-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-blue-700 disabled:opacity-50"
            >
              Nuevo
            </button>
            <button
              type="button"
              disabled={idSeleccionado === null}
              onClick={() => setVista("modificacion")}
              className="rounded-lg border border-blue-600 bg-white px-3 py-1.5 text-sm font-medium text-blue-700 enabled:hover:bg-blue-50 disabled:cursor-not-allowed disabled:opacity-50"
            >
              Modificar
            </button>
            <button
              type="button"
              disabled={idSeleccionado === null}
              onClick={solicitarBaja}
              className="rounded-lg border border-red-600 bg-white px-3 py-1.5 text-sm font-medium text-red-700 enabled:hover:bg-red-50 disabled:cursor-not-allowed disabled:opacity-50"
            >
              Eliminar
            </button>
          </div>
        </div>

        <div role="status" className="text-sm text-slate-600">
          {consulta.estado === "inicial" && (
            <p className="p-8 text-center">Ingresá al menos un criterio y presioná Buscar.</p>
          )}
          {consulta.estado === "cargando" && <p className="p-8 text-center">Buscando preguntas…</p>}
          {consulta.estado === "completa" && (
            consulta.preguntas.length === 0 ? (
              <p className="p-8 text-center">No se encontraron preguntas. Probá con otros criterios.</p>
            ) : (
              <p className="sr-only">Cantidad de preguntas encontradas: {consulta.preguntas.length}</p>
            )
          )}
        </div>

        {consulta.estado === "completa" && consulta.preguntas.length > 0 && (
          <table aria-label="Preguntas encontradas" className="block w-full text-left text-sm sm:table sm:table-fixed">
            <thead className="hidden bg-slate-50 text-xs font-semibold tracking-wide text-slate-600 uppercase sm:table-header-group">
              <tr>
                <th scope="col" className="w-12"><span className="sr-only">Seleccionar</span></th>
                <th scope="col" className="w-1/4 px-4 py-3">Competencia</th>
                <th scope="col" className="w-1/5 px-4 py-3">Factor</th>
                <th scope="col" className="px-4 py-3">Pregunta</th>
              </tr>
            </thead>
            <tbody className="block divide-y divide-slate-200 sm:table-row-group">
              {consulta.preguntas.map((pregunta) => {
                const seleccionada = idSeleccionado === pregunta.id;
                return (
                  <tr
                    key={pregunta.id}
                    onClick={() => setIdSeleccionado(pregunta.id)}
                    className={`relative block cursor-pointer p-4 pl-12 wrap-anywhere focus-within:ring-2 focus-within:ring-inset focus-within:ring-blue-500 sm:table-row sm:p-0 ${seleccionada ? "bg-blue-50" : "hover:bg-slate-50"}`}
                  >
                    <td className="absolute top-4 left-4 sm:static sm:table-cell sm:text-center">
                      <input
                        type="radio"
                        name="preguntaSeleccionada"
                        aria-label={`Seleccionar ${pregunta.nombre} de ${pregunta.nombreFactor}, pregunta ${pregunta.id}`}
                        value={pregunta.id}
                        checked={seleccionada}
                        onChange={() => setIdSeleccionado(pregunta.id)}
                        className="h-4 w-4 cursor-pointer accent-blue-600"
                      />
                    </td>
                    <td className="block text-slate-700 sm:table-cell sm:px-4 sm:py-3">
                      <span className="mr-1 font-medium sm:hidden">Competencia</span>
                      {pregunta.nombreCompetencia}
                    </td>
                    <td className="block text-slate-700 sm:table-cell sm:px-4 sm:py-3">
                      <span className="mr-1 font-medium sm:hidden">Factor</span>
                      {pregunta.nombreFactor}
                    </td>
                    <td className="mt-2 block sm:table-cell sm:px-4 sm:py-3">
                      <p className="font-semibold text-slate-900">{pregunta.nombre}</p>
                      <p className={`mt-1 text-slate-600 ${seleccionada ? "" : "line-clamp-2"}`}>
                        {pregunta.enunciado}
                      </p>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        )}
      </section>

      <DialogoConfirmacion
        abierto={baja?.estado === "confirmacion"}
        variante="eliminacion"
        mensaje={
          baja?.estado === "confirmacion"
            ? `Los datos de la pregunta ${baja.pregunta.nombre} serán eliminados del sistema`
            : ""
        }
        onSi={confirmarBaja}
        onNo={() => setBaja(null)}
      />

      <dialog
        ref={avisoBaja}
        aria-label="Baja de pregunta"
        onCancel={(evento) => {
          evento.preventDefault();
          if (baja?.estado === "error") setBaja(null);
        }}
        onKeyDown={(evento) => {
          if (baja?.estado !== "eliminada") return;
          evento.preventDefault();
          // Mantener Enter al confirmar no debe cerrar el mensaje de éxito.
          if (evento.repeat) return;
          setBaja(null);
          void consultar(filtros);
        }}
        className="m-auto w-full max-w-md space-y-4 rounded-xl border border-slate-200 bg-white p-6 text-sm text-slate-900 shadow-xl backdrop:bg-slate-900/50"
      >
        {baja?.estado === "eliminando" && <p role="status">Eliminando pregunta…</p>}
        {baja?.estado === "eliminada" && (
          <div role="status" className="space-y-3">
            <p className="wrap-anywhere font-medium text-emerald-800">{baja.mensaje}</p>
            <p className="text-slate-600">Presioná cualquier tecla para continuar.</p>
          </div>
        )}
        {baja?.estado === "error" && (
          <>
            <MensajesError errores={baja.errores} titulo="No se pudo completar la baja" />
            <button
              type="button"
              onClick={() => setBaja(null)}
              className="rounded-lg bg-slate-900 px-4 py-2 font-medium text-white hover:bg-slate-800"
            >
              Volver a preguntas
            </button>
          </>
        )}
      </dialog>
    </div>
  );
}

export default function GestionarPreguntasPage() {
  return (
    <ReiniciarAlSalir>
      <GestionarPreguntas />
    </ReiniciarAlSalir>
  );
}
