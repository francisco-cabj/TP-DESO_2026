"use client";

import { Fragment, useLayoutEffect, useState, type ReactNode } from "react";

/**
 * Con cacheComponents Next oculta la pantalla (Activity) en vez de desmontarla y conserva su estado.
 * Al ocultarse se limpia el layout effect: el contenido se vuelve a montar de cero y sus efectos
 * corren recién cuando la pantalla se muestra de nuevo.
 */
export function ReiniciarAlSalir({ children }: { children: ReactNode }) {
  const [version, setVersion] = useState(0);

  useLayoutEffect(() => {
    return () => setVersion((v) => v + 1);
  }, []);

  return <Fragment key={version}>{children}</Fragment>;
}
