package com.example.demo.bridge;

import com.example.demo.dto.OrdenMeritoDTO;

public class FormatoJsonImplementor implements FormatoReporteImplementor<OrdenMeritoDTO> {

    @Override
    public OrdenMeritoDTO formatear(OrdenMeritoDTO reporte) {
        return reporte;
    }
}