package com.example.demo.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ResultadoImportacionCsvDTO {
    private int totalFilasProcesadas;
    private int importadosExitosos;
    private int filasConError;
    private long duracionMs;
    private List<ErrorFilaDTO> errores;

    @Data
    @Builder
    public static class ErrorFilaDTO {
        private int fila;
        private String detalle;
    }
}
