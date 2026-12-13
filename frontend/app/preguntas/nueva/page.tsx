"use client";

import { useRouter } from "next/navigation";
import { ReiniciarAlSalir } from "../../../components/ReiniciarAlSalir";
import { FormularioAltaPregunta } from "./FormularioAltaPregunta";

export default function NuevaPreguntaPage() {
  const router = useRouter();

  return (
    <ReiniciarAlSalir>
      <FormularioAltaPregunta onSalir={() => router.push("/")} />
    </ReiniciarAlSalir>
  );
}
