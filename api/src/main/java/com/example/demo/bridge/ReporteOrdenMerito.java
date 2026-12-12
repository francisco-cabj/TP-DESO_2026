package com.example.demo.bridge;

import com.example.demo.dto.OrdenMeritoDTO;

public class ReporteOrdenMerito<T> extends ReporteAbst<T> {

    private final OrdenMeritoDTO datos;

    public ReporteOrdenMerito(OrdenMeritoDTO datos, FormatoReporteImplementor<T> implementor) {
        super(implementor);
        this.datos = datos;
    }

    @Override
    public T emitir() {
        return implementor.formatear(datos);
    }
}