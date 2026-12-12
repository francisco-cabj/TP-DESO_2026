package com.example.demo.bridge;

import com.example.demo.dto.OrdenMeritoDTO;

public interface FormatoReporteImplementor<T> {
    T formatear(OrdenMeritoDTO reporte);
}