import Link from "next/link";

export default function HomePage() {
  return (
    <div className="space-y-8">
      <section className="bg-white border border-slate-200 rounded-xl p-6 sm:p-8 shadow-sm">
        <span className="inline-block text-xs font-semibold uppercase tracking-wider text-blue-600 bg-blue-50 px-2.5 py-1 rounded-md mb-3">
          Panel del Consultor
        </span>
        <h1 className="text-2xl sm:text-3xl font-bold text-slate-900 tracking-tight">
          Sistema de Evaluación de Competencias
        </h1>
        <p className="mt-2 text-slate-600 max-w-2xl text-sm sm:text-base">
          Administrá competencias y puestos de trabajo, asigná evaluaciones a candidatos con claves de ingreso y emití el orden de mérito.
        </p>
      </section>

      <section className="grid grid-cols-1 md:grid-cols-3 gap-5">
        <Link
          href="/competencias"
          className="group bg-white border border-slate-200 rounded-xl p-6 shadow-sm hover:border-blue-400 hover:shadow-md transition-all flex flex-col justify-between"
        >
          <div>
            <div className="flex items-center justify-between mb-3">
              <span className="text-xs font-mono font-semibold text-slate-500 bg-slate-100 px-2 py-0.5 rounded">
                CU 012
              </span>
              <span className="text-blue-600 text-sm font-medium group-hover:translate-x-0.5 transition-transform">
                Ingresar →
              </span>
            </div>
            <h2 className="text-lg font-semibold text-slate-900">
              Gestionar Competencias
            </h2>
            <p className="mt-1.5 text-sm text-slate-600">
              Consultá competencias técnicas y actitudinales activas del catálogo.
            </p>
          </div>
        </Link>

        <Link
          href="/competencias/nuevo"
          className="group bg-white border border-slate-200 rounded-xl p-6 shadow-sm hover:border-blue-400 hover:shadow-md transition-all flex flex-col justify-between"
        >
          <div>
            <div className="flex items-center justify-between mb-3">
              <span className="text-xs font-mono font-semibold text-slate-500 bg-slate-100 px-2 py-0.5 rounded">
                CU 013
              </span>
              <span className="text-blue-600 text-sm font-medium group-hover:translate-x-0.5 transition-transform">
                Ingresar →
              </span>
            </div>
            <h2 className="text-lg font-semibold text-slate-900">
              Dar de Alta Competencia
            </h2>
            <p className="mt-1.5 text-sm text-slate-600">
              Registrá nuevas competencias indicando código, tipo y tecnología o comportamiento.
            </p>
          </div>
        </Link>

        <Link
          href="/evaluaciones/nueva"
          className="group bg-white border border-slate-200 rounded-xl p-6 shadow-sm hover:border-emerald-400 hover:shadow-md transition-all flex flex-col justify-between"
        >
          <div>
            <div className="flex items-center justify-between mb-3">
              <span className="text-xs font-mono font-semibold text-emerald-700 bg-emerald-50 px-2 py-0.5 rounded">
                CU 025
              </span>
              <span className="text-emerald-600 text-sm font-medium group-hover:translate-x-0.5 transition-transform">
                Ingresar →
              </span>
            </div>
            <h2 className="text-lg font-semibold text-slate-900">
              Evaluar Candidatos
            </h2>
            <p className="mt-1.5 text-sm text-slate-600">
              Armá la nómina de candidatos, validá el puesto, generá claves de ingreso y exportá a Excel.
            </p>
          </div>
        </Link>

        <Link
          href="/puestos"
          className="group bg-white border border-slate-200 rounded-xl p-6 shadow-sm hover:border-blue-400 hover:shadow-md transition-all flex flex-col justify-between"
        >
          <div>
            <div className="flex items-center justify-between mb-3">
              <span className="text-xs font-mono font-semibold text-slate-500 bg-slate-100 px-2 py-0.5 rounded">
                CU 008
              </span>
              <span className="text-blue-600 text-sm font-medium group-hover:translate-x-0.5 transition-transform">
                Ingresar →
              </span>
            </div>
            <h2 className="text-lg font-semibold text-slate-900">
              Gestionar Puestos
            </h2>
            <p className="mt-1.5 text-sm text-slate-600">
              Buscá puestos activos por código, nombre o empresa y visualizá sus competencias requeridas.
            </p>
          </div>
        </Link>

        <Link
          href="/puestos/nuevo"
          className="group bg-white border border-slate-200 rounded-xl p-6 shadow-sm hover:border-blue-400 hover:shadow-md transition-all flex flex-col justify-between"
        >
          <div>
            <div className="flex items-center justify-between mb-3">
              <span className="text-xs font-mono font-semibold text-slate-500 bg-slate-100 px-2 py-0.5 rounded">
                CU 009
              </span>
              <span className="text-blue-600 text-sm font-medium group-hover:translate-x-0.5 transition-transform">
                Ingresar →
              </span>
            </div>
            <h2 className="text-lg font-semibold text-slate-900">
              Dar de Alta Puesto
            </h2>
            <p className="mt-1.5 text-sm text-slate-600">
              Registrá un nuevo puesto asociando su empresa y las competencias con puntaje mínimo exigido.
            </p>
          </div>
        </Link>

        <Link
          href="/reportes/orden-merito"
          className="group bg-white border border-slate-200 rounded-xl p-6 shadow-sm hover:border-blue-400 hover:shadow-md transition-all flex flex-col justify-between"
        >
          <div>
            <div className="flex items-center justify-between mb-3">
              <span className="text-xs font-mono font-semibold text-blue-700 bg-blue-50 px-2 py-0.5 rounded">
                CU 028
              </span>
              <span className="text-blue-600 text-sm font-medium group-hover:translate-x-0.5 transition-transform">
                Ingresar →
              </span>
            </div>
            <h2 className="text-lg font-semibold text-slate-900">
              Emitir Orden de Mérito
            </h2>
            <p className="mt-1.5 text-sm text-slate-600">
              Generá el ranking de candidatos calificados por puesto y evaluación, con vista de impresión y descarga CSV.
            </p>
          </div>
        </Link>
          <Link

        <Link
          href="/preguntas"
          className="group bg-white border border-slate-200 rounded-xl p-6 shadow-sm hover:border-blue-400 hover:shadow-md transition-all flex flex-col justify-between"
        >
          <div>
            <div className="flex items-center justify-between mb-3">
              <span className="text-xs font-mono font-semibold text-slate-500 bg-slate-100 px-2 py-0.5 rounded">
                CU 020
              </span>
              <span className="text-blue-600 text-sm font-medium group-hover:translate-x-0.5 transition-transform">
                Ingresar →
              </span>
            </div>
            <h2 className="text-lg font-semibold text-slate-900">
              Gestionar Preguntas
            </h2>
            <p className="mt-1.5 text-sm text-slate-600">
              Buscá preguntas activas por competencia, factor o nombre y consultá su enunciado.
            </p>
          </div>
        </Link>

        <Link
          href="/preguntas/nueva"
          className="group bg-white border border-slate-200 rounded-xl p-6 shadow-sm hover:border-blue-400 hover:shadow-md transition-all flex flex-col justify-between"
        >
          <div>
            <div className="flex items-center justify-between mb-3">
              <span className="text-xs font-mono font-semibold text-slate-500 bg-slate-100 px-2 py-0.5 rounded">
                CU 021
              </span>
              <span className="text-blue-600 text-sm font-medium group-hover:translate-x-0.5 transition-transform">
                Ingresar →
              </span>
            </div>
            <h2 className="text-lg font-semibold text-slate-900">
              Dar de Alta Pregunta
            </h2>
            <p className="mt-1.5 text-sm text-slate-600">
              Registrá una pregunta para un factor de una competencia y ponderá sus opciones de respuesta.
            </p>
          </div>
        </Link>

        <Link
          href="/opciones-respuesta"
          className="group bg-white border border-slate-200 rounded-xl p-6 shadow-sm hover:border-blue-400 hover:shadow-md transition-all flex flex-col justify-between"
        >
          <div>
            <div className="flex items-center justify-between mb-3">
              <span className="text-xs font-mono font-semibold text-slate-500 bg-slate-100 px-2 py-0.5 rounded">
                CU 024
              </span>
              <span className="text-blue-600 text-sm font-medium group-hover:translate-x-0.5 transition-transform">
                Ingresar →
              </span>
            </div>
            <h2 className="text-lg font-semibold text-slate-900">
              Opciones de Respuestas
            </h2>
            <p className="mt-1.5 text-sm text-slate-600">
              Definí conjuntos de opciones de respuesta reutilizables para las preguntas.
            </p>
          </div>
        </Link>
        <Link
          href="/importarCandidatos"
          className="group bg-white border border-slate-200 rounded-xl p-6 shadow-sm hover:border-blue-400 hover:shadow-md transition-all flex flex-col justify-between"
        >
          <div>
            <div className="flex items-center justify-between mb-3">
              <span className="text-xs font-mono font-semibold text-slate-500 bg-slate-100 px-2 py-0.5 rounded">
                CU 006
              </span>
              <span className="text-blue-600 text-sm font-medium group-hover:translate-x-0.5 transition-transform">
                Ingresar →
              </span>
            </div>
            <h2 className="text-lg font-semibold text-slate-900">
              Importar Candidatos
            </h2>
            <p className="mt-1.5 text-sm text-slate-600">
              Cargá candidatos al sistema desde una plantilla CSV.
            </p>
          </div>
        </Link>
      </section>
    </div>
  );
}
