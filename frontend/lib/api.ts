const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080/api";

export interface EmpresaDTO {
  id: number;
  nombre: string;
}

export interface CompetenciaDTO {
  id: number;
  codigo?: string;
  nombre: string;
  descripcion?: string;
  tipo?: string;
  tecnologia?: string | null;
  comportamiento?: string | null;
}

export interface AltaCompetenciaRequestDTO {
  codigo: string;
  nombre: string;
  descripcion: string;
  tipo: "TECNICA" | "ACTITUDINAL";
  tecnologia?: string | null;
  comportamiento?: string | null;
}

export interface CompetenciaRequeridaDTO {
  idCompetencia: number;
  nombreCompetencia?: string;
  puntajeMinimo: number;
}

export interface PuestoDTO {
  codigo: string;
  nombre: string;
  descripcion: string;
  idEmpresa: number;
  nombreEmpresa: string;
  competenciasRequeridas: CompetenciaRequeridaDTO[];
}

export interface AltaPuestoRequestDTO {
  codigo: string;
  nombre: string;
  descripcion: string;
  idEmpresa: number;
  competenciasRequeridas: {
    idCompetencia: number;
    puntajeMinimo: number;
  }[];
}

export interface PuestoResumenMeritoDTO {
  codigo: string;
  nombre: string;
  nombreEmpresa: string;
  cantidadEvaluaciones: number;
  cantidadCandidatos: number;
  cantidadCompletados: number;
}

export interface EvaluacionDTO {
  id: number;
  nombre: string;
  fechaCreacion: string;
  codigoPuesto: string;
  nombrePuesto: string;
}

export interface DetalleCompetenciaMeritoDTO {
  idCompetencia: number;
  nombreCompetencia: string;
  puntajeObtenido: number;
  puntajeMinimo: number;
  cumpleMinimo: boolean;
}

export interface CandidatoOrdenMeritoDTO {
  posicion: number | null;
  nroCandidato: number;
  apellido: string;
  nombre: string;
  tipoDocumento: string;
  nroDocumento: string;
  nombreEvaluacion: string;
  estadoCuestionario: string;
  cumpleMinimos: boolean;
  puntajeTotal: number | null;
  ultimoIngreso: string | null;
  fechaCambioEstado: string | null;
  cantAccesos: number | null;
  detallesCompetencia: DetalleCompetenciaMeritoDTO[];
}

export interface OrdenMeritoDTO {
  codigoPuesto: string;
  nombrePuesto: string;
  nombreEmpresa: string;
  filtroEvaluacion: string;
  fechaGeneracion: string;
  ordenMerito: CandidatoOrdenMeritoDTO[];
  otrosEstados: Record<string, CandidatoOrdenMeritoDTO[]>;
}

export interface CandidatoEvaluacionDTO {
  nroCandidato: number;
  apellido: string;
  nombre: string;
  tipoDocumento: string;
  nroDocumento: string;
  email?: string;
}

export interface CandidatoBloqueadoDTO {
  nroCandidato: number;
  apellido: string;
  nombre: string;
  tipoDocumento: string;
  nroDocumento: string;
  estadoCuestionario: string;
  puestoActual: string;
}

export interface ValidacionCandidatosDTO {
  valido: boolean;
  mensaje: string;
  candidatosBloqueados: CandidatoBloqueadoDTO[];
}

export interface CompetenciaNoEvaluadaDTO {
  idCompetencia: number | null;
  nombreCompetencia: string;
  motivo: string;
}

export interface ValidacionPuestoDTO {
  evaluable: boolean;
  mensaje: string;
  codigoPuesto: string;
  nombrePuesto: string;
  nombreEmpresa: string;
  competenciasEvaluables: CompetenciaRequeridaDTO[];
  competenciasNoEvaluables: CompetenciaNoEvaluadaDTO[];
}

export interface CandidatoClaveDTO {
  nroCandidato: number;
  apellido: string;
  nombre: string;
  tipoDocumento: string;
  nroDocumento: string;
  claveIngreso: string;
  estado: string;
}

export interface EvaluarCandidatosRequestDTO {
  codigoPuesto: string;
  nombreEvaluacion?: string;
  idConsultor?: number | null;
  candidatos: CandidatoClaveDTO[];
}

export interface EvaluacionCreadaDTO {
  idEvaluacion: number;
  nombreEvaluacion: string;
  codigoPuesto: string;
  nombrePuesto: string;
  nombreEmpresa: string;
  fechaCreacion: string;
  candidatos: CandidatoClaveDTO[];
}

export class ApiError extends Error {
  errores: string[];
  constructor(errores: string[]) {
    super(errores.join(" | "));
    this.errores = errores;
  }
}

export interface ConsultorLoginDTO {
  usuario: string;
  password: string;
}

export interface ConsultorAutenticadoDTO {
  id: number;
  usuario: string;
  tipoAcceso: string;
}

async function fetchConSesion(ruta: string, opciones: RequestInit = {}): Promise<Response> {
  const res = await fetch(`${API_BASE_URL}${ruta}`, { ...opciones, credentials: "include" });
  if (res.status === 401 && typeof window !== "undefined") {
    window.localStorage.removeItem("consultor");
    // El navegador solo notifica el cambio de localStorage a las demás pestañas.
    window.dispatchEvent(new StorageEvent("storage", { key: "consultor" }));
  }
  return res;
}

export async function iniciarSesionConsultor(
  payload: ConsultorLoginDTO
): Promise<ConsultorAutenticadoDTO> {
  const res = await fetchConSesion("/login", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  });
  return handleResponse<ConsultorAutenticadoDTO>(res);
}

export async function cerrarSesionConsultor(): Promise<void> {
  const res = await fetchConSesion("/logout", { method: "POST" });
  // El cierre correcto devuelve 204 sin cuerpo.
  if (!res.ok) await handleResponse<void>(res);
}

async function handleResponse<T>(res: Response): Promise<T> {
  if (!res.ok) {
    try {
      const data = await res.json();
      if (Array.isArray(data?.errores) && data.errores.length > 0) {
        throw new ApiError(data.errores);
      }
      if (typeof data?.mensaje === "string" && data.mensaje.trim()) {
        throw new ApiError([data.mensaje]);
      }
      if (typeof data?.message === "string" && data.message.trim()) {
        throw new ApiError([data.message]);
      }
    } catch (e) {
      if (e instanceof ApiError) throw e;
    }
    throw new ApiError([`Error del servidor (${res.status})`]);
  }
  return res.json() as Promise<T>;
}

// --- Endpoints CU 026 (Cuestionario del candidato) ---

export interface OpcionCuestionarioDTO {
  id: number;
  texto: string;
}

export interface PreguntaCuestionarioDTO {
  id: number;
  numero: number;
  enunciado: string;
  opcionSeleccionadaId: number | null;
  opciones: OpcionCuestionarioDTO[];
}

export interface BloqueCuestionarioDTO {
  cuestionarioId: number;
  bloqueActual: number;
  totalBloques: number;
  segundosRestantes: number;
  retomado: boolean;
  preguntas: PreguntaCuestionarioDTO[];
}

export interface RespuestaPreguntaDTO {
  preguntaId: number;
  opcionId: number | null;
}

async function postCuestionario<T>(ruta: string, payload: unknown): Promise<T> {
  const res = await fetch(`${API_BASE_URL}${ruta}`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  });
  return handleResponse<T>(res);
}

export const cuestionarioApi = {
  validarClave: (claveAcceso: string) =>
    postCuestionario<BloqueCuestionarioDTO>("/cuestionarios/validar-clave", { claveAcceso }),

  iniciar: (claveAcceso: string) =>
    postCuestionario<BloqueCuestionarioDTO>("/cuestionarios/iniciar", { claveAcceso }),

  siguienteBloque: (
    claveAcceso: string,
    numeroBloque: number,
    respuestas: RespuestaPreguntaDTO[]
  ) =>
    postCuestionario<BloqueCuestionarioDTO>("/cuestionarios/siguiente-bloque", {
      claveAcceso,
      numeroBloque,
      respuestas,
    }),

  async guardarParcial(
    claveAcceso: string,
    numeroBloque: number,
    respuestas: RespuestaPreguntaDTO[],
    tiempoAgotado = false
  ): Promise<void> {
    const res = await fetch(
      `${API_BASE_URL}/cuestionarios/guardar-parcial?tiempoAgotado=${tiempoAgotado}`,
      {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ claveAcceso, numeroBloque, respuestas }),
      }
    );
    if (!res.ok) await handleResponse<void>(res);
  },
};

// --- Endpoints CU 008 y CU 009 ---

export async function buscarPuestos(filtros?: {
  codigo?: string;
  nombre?: string;
  empresa?: string;
}): Promise<PuestoDTO[]> {
  const params = new URLSearchParams();
  if (filtros?.codigo?.trim()) params.set("codigo", filtros.codigo.trim());
  if (filtros?.nombre?.trim()) params.set("nombre", filtros.nombre.trim());
  if (filtros?.empresa?.trim()) params.set("empresa", filtros.empresa.trim());

  const query = params.toString() ? `?${params.toString()}` : "";
  const res = await fetch(`${API_BASE_URL}/puestos${query}`, { cache: "no-store" });
  return handleResponse<PuestoDTO[]>(res);
}

export async function listarEmpresas(): Promise<EmpresaDTO[]> {
  const res = await fetch(`${API_BASE_URL}/puestos/empresas`, { cache: "no-store" });
  return handleResponse<EmpresaDTO[]>(res);
}

export async function listarCompetencias(): Promise<CompetenciaDTO[]> {
  const res = await fetch(`${API_BASE_URL}/puestos/competencias`, { cache: "no-store" });
  return handleResponse<CompetenciaDTO[]>(res);
}

export async function crearPuesto(payload: AltaPuestoRequestDTO): Promise<PuestoDTO> {
  const res = await fetch(`${API_BASE_URL}/puestos`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  });
  return handleResponse<PuestoDTO>(res);
}

// --- Endpoints CU 012 y CU 013 (Competencias) ---

export async function buscarCompetencias(nombre?: string): Promise<CompetenciaDTO[]> {
  const params = new URLSearchParams();
  if (nombre?.trim()) params.set("nombre", nombre.trim());
  const query = params.toString() ? `?${params.toString()}` : "";
  const res = await fetch(`${API_BASE_URL}/competencias${query}`, { cache: "no-store" });
  return handleResponse<CompetenciaDTO[]>(res);
}

export async function crearCompetencia(payload: AltaCompetenciaRequestDTO): Promise<CompetenciaDTO> {
  const res = await fetch(`${API_BASE_URL}/competencias`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  });
  return handleResponse<CompetenciaDTO>(res);
}

// --- Endpoints CU 025 (Evaluar Candidatos + State + Strategy) ---

export async function buscarCandidatosEvaluacion(filtros?: {
  apellido?: string;
  nombre?: string;
  nroCandidato?: string;
}): Promise<CandidatoEvaluacionDTO[]> {
  const params = new URLSearchParams();
  if (filtros?.apellido?.trim()) params.set("apellido", filtros.apellido.trim());
  if (filtros?.nombre?.trim()) params.set("nombre", filtros.nombre.trim());
  if (filtros?.nroCandidato?.trim()) params.set("nroCandidato", filtros.nroCandidato.trim());

  const query = params.toString() ? `?${params.toString()}` : "";
  const res = await fetch(`${API_BASE_URL}/evaluaciones/candidatos${query}`, { cache: "no-store" });
  return handleResponse<CandidatoEvaluacionDTO[]>(res);
}

export async function validarCandidatosEvaluacion(
  nrosCandidatos: number[]
): Promise<ValidacionCandidatosDTO> {
  const res = await fetch(`${API_BASE_URL}/evaluaciones/validar-candidatos`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(nrosCandidatos),
  });
  return handleResponse<ValidacionCandidatosDTO>(res);
}

export async function validarPuestoEvaluacion(
  codigoPuesto: string
): Promise<ValidacionPuestoDTO> {
  const res = await fetch(
    `${API_BASE_URL}/evaluaciones/validar-puesto/${encodeURIComponent(codigoPuesto)}`,
    { cache: "no-store" }
  );
  return handleResponse<ValidacionPuestoDTO>(res);
}

export async function generarClavesEvaluacion(
  nrosCandidatos: number[]
): Promise<CandidatoClaveDTO[]> {
  const res = await fetch(`${API_BASE_URL}/evaluaciones/generar-claves`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(nrosCandidatos),
  });
  return handleResponse<CandidatoClaveDTO[]>(res);
}

export async function confirmarEvaluacionCandidatos(
  payload: EvaluarCandidatosRequestDTO
): Promise<EvaluacionCreadaDTO> {
  const res = await fetch(`${API_BASE_URL}/evaluaciones`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  });
  return handleResponse<EvaluacionCreadaDTO>(res);
}

export function getUrlExportarNominaEvaluacion(
  idEvaluacion: number,
  formato: "EXCEL" | "CSV" = "EXCEL"
): string {
  return `${API_BASE_URL}/evaluaciones/${idEvaluacion}/exportar?formato=${formato}`;
}

// --- Endpoints CU 028 (Orden de Mérito + Bridge) ---

export async function listarPuestosParaMerito(filtros?: {
  codigo?: string;
  nombre?: string;
  empresa?: string;
}): Promise<PuestoResumenMeritoDTO[]> {
  const params = new URLSearchParams();
  if (filtros?.codigo?.trim()) params.set("codigo", filtros.codigo.trim());
  if (filtros?.nombre?.trim()) params.set("nombre", filtros.nombre.trim());
  if (filtros?.empresa?.trim()) params.set("empresa", filtros.empresa.trim());

  const query = params.toString() ? `?${params.toString()}` : "";
  const res = await fetch(`${API_BASE_URL}/reportes/orden-merito/puestos${query}`, {
    cache: "no-store",
  });
  return handleResponse<PuestoResumenMeritoDTO[]>(res);
}

export async function listarEvaluacionesPorPuesto(codigoPuesto: string): Promise<EvaluacionDTO[]> {
  const res = await fetch(
    `${API_BASE_URL}/reportes/orden-merito/puestos/${encodeURIComponent(codigoPuesto)}/evaluaciones`,
    { cache: "no-store" }
  );
  return handleResponse<EvaluacionDTO[]>(res);
}

export async function emitirOrdenMeritoJson(
  codigoPuesto: string,
  idEvaluacion?: number | null
): Promise<OrdenMeritoDTO> {
  const query = idEvaluacion ? `?idEvaluacion=${idEvaluacion}` : "";
  const res = await fetch(
    `${API_BASE_URL}/reportes/orden-merito/${encodeURIComponent(codigoPuesto)}${query}`,
    { cache: "no-store" }
  );
  return handleResponse<OrdenMeritoDTO>(res);
}

export async function emitirOrdenMeritoImpresion(
  codigoPuesto: string,
  idEvaluacion?: number | null
): Promise<string> {
  const query = idEvaluacion ? `?idEvaluacion=${idEvaluacion}` : "";
  const res = await fetch(
    `${API_BASE_URL}/reportes/orden-merito/${encodeURIComponent(codigoPuesto)}/impresion${query}`,
    { cache: "no-store" }
  );
  if (!res.ok) {
    await handleResponse(res);
  }
  return res.text();
}

export function getUrlDescargaCsv(codigoPuesto: string, idEvaluacion?: number | null): string {
  const query = idEvaluacion ? `?idEvaluacion=${idEvaluacion}` : "";
  return `${API_BASE_URL}/reportes/orden-merito/${encodeURIComponent(codigoPuesto)}/csv${query}`;
}

// --- Endpoints CU 021, CU 024 y CU 029 ---

export interface FactorDTO {
  id: number;
  nombre: string;
  descripcion: string;
  nroOrden: number;
  idCompetencia: number;
  nombreCompetencia: string;
}

export interface ItemConjuntoDTO {
  orden: number;
  descripcion: string;
}

export interface ConjuntoOpcionesDTO {
  id: number;
  nombre: string;
  descripcion: string;
  opciones: ItemConjuntoDTO[];
}

export interface AltaOpcionRespuestaRequestDTO {
  nombre: string;
  descripcion: string;
  opciones: { orden: number | null; descripcion: string }[];
}

export interface AltaOpcionRespuestaResponse {
  mensaje: string;
  opcion: ConjuntoOpcionesDTO;
}

export type TipoPregunta = "OPCION_MULTIPLE" | "VERDADERO_FALSO" | "ESCALA";

export interface AltaPreguntaRequestDTO {
  idCompetencia: number | null;
  idFactor: number | null;
  nombre: string;
  enunciado: string;
  descripcion: string;
  /** Opcional: sin tipo, el backend usa OPCION_MULTIPLE. */
  tipo?: TipoPregunta;
  idConjuntoOpciones: number | null;
  ponderaciones: { orden: number; puntaje: number | null }[];
}

export interface OpcionRespuestaDTO {
  id: number;
  texto: string;
  puntaje: number;
  orden: number;
}

export interface PreguntaResumenDTO {
  id: number;
  nombre: string;
  enunciado: string;
  nombreCompetencia: string;
  nombreFactor: string;
}

export interface PreguntaDTO extends PreguntaResumenDTO {
  descripcion: string | null;
  tipo: TipoPregunta;
  idCompetencia: number;
  idFactor: number;
  idConjuntoOpciones: number;
  nombreConjuntoOpciones: string;
  opciones: OpcionRespuestaDTO[];
}

export interface AltaPreguntaResponse {
  mensaje: string;
  pregunta: PreguntaDTO;
}

export async function buscarOpcionesRespuesta(nombre?: string): Promise<ConjuntoOpcionesDTO[]> {
  const params = new URLSearchParams();
  if (nombre?.trim()) params.set("nombre", nombre.trim());

  const query = params.toString() ? `?${params.toString()}` : "";
  const res = await fetch(`${API_BASE_URL}/opciones-respuesta${query}`, { cache: "no-store" });
  return handleResponse<ConjuntoOpcionesDTO[]>(res);
}

export async function crearOpcionRespuesta(
  payload: AltaOpcionRespuestaRequestDTO
): Promise<AltaOpcionRespuestaResponse> {
  const res = await fetch(`${API_BASE_URL}/opciones-respuesta`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  });
  return handleResponse<AltaOpcionRespuestaResponse>(res);
}

export async function listarFactoresPorCompetencia(idCompetencia: number): Promise<FactorDTO[]> {
  const params = new URLSearchParams();
  params.set("idCompetencia", String(idCompetencia));

  const res = await fetchConSesion(`/preguntas/factores?${params.toString()}`, {
    cache: "no-store",
  });
  return handleResponse<FactorDTO[]>(res);
}

export async function crearPregunta(payload: AltaPreguntaRequestDTO): Promise<AltaPreguntaResponse> {
  const res = await fetchConSesion("/preguntas", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  });
  return handleResponse<AltaPreguntaResponse>(res);
}

export interface FiltrosPregunta {
  competencia?: string;
  factor?: string;
  nombrePregunta?: string;
}

// --- CU 020: Gestionar preguntas ---

export async function buscarPreguntas(filtros: FiltrosPregunta = {}): Promise<PreguntaResumenDTO[]> {
  const competencia = filtros.competencia?.trim();
  const factor = filtros.factor?.trim();
  const nombrePregunta = filtros.nombrePregunta?.trim();

  const params = new URLSearchParams();
  if (competencia) params.set("competencia", competencia);
  if (factor) params.set("factor", factor);
  if (nombrePregunta) params.set("nombrePregunta", nombrePregunta);

  if (params.size === 0) {
    throw new ApiError(["Debe ingresar al menos un criterio de búsqueda."]);
  }

  const res = await fetchConSesion(`/preguntas?${params.toString()}`, {
    cache: "no-store",
  });
  return handleResponse<PreguntaResumenDTO[]>(res);
}

// --- CU 022: Modificar pregunta ---

export interface ModificarPreguntaRequestDTO {
  nombre: string;
  enunciado: string;
  descripcion?: string | null;
  idConjuntoOpciones: number | null;
  ponderaciones: AltaPreguntaRequestDTO["ponderaciones"];
}

export type ModificarPreguntaResponse = AltaPreguntaResponse;

export async function obtenerPreguntaPorId(idPregunta: number): Promise<PreguntaDTO> {
  const res = await fetchConSesion(`/preguntas/${idPregunta}`, { cache: "no-store" });
  return handleResponse<PreguntaDTO>(res);
}

export async function modificarPregunta(
  idPregunta: number,
  datos: ModificarPreguntaRequestDTO
): Promise<ModificarPreguntaResponse> {
  const { nombre, enunciado, descripcion, idConjuntoOpciones, ponderaciones } = datos;
  const res = await fetchConSesion(`/preguntas/${idPregunta}`, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ nombre, enunciado, descripcion, idConjuntoOpciones, ponderaciones }),
  });
  return handleResponse<ModificarPreguntaResponse>(res);
}

// --- CU 023: Dar de baja una pregunta ---

export interface EliminarPreguntaResponse {
  mensaje: string;
}

export async function eliminarPregunta(idPregunta: number): Promise<EliminarPreguntaResponse> {
  const res = await fetchConSesion(`/preguntas/${idPregunta}`, { method: "DELETE" });
  return handleResponse<EliminarPreguntaResponse>(res);
}
