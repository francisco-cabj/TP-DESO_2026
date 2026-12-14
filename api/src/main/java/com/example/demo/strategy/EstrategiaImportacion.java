package com.example.demo.strategy;

import com.example.demo.dto.CandidatoImportadoCSVDTO;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public interface EstrategiaImportacion {
    ResultadoParseo importar(InputStream archivo) throws IOException;

    record FilaValida(int fila, CandidatoImportadoCSVDTO candidato) {}

    record ErrorFila(int fila, String detalle) {}

    record ResultadoParseo(
            int totalFilasProcesadas,
            List<FilaValida> filasValidas,
            List<ErrorFila> errores
    ) {}
}
