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

export async function iniciarSesionConsultor(
  payload: ConsultorLoginDTO
): Promise<ConsultorAutenticadoDTO> {
  const res = await fetch(`${API_BASE_URL}/login`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  });
  return handleResponse<ConsultorAutenticadoDTO>(res);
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
