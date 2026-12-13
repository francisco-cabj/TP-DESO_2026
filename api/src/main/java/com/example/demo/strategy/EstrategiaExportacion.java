package com.example.demo.strategy;

import com.example.demo.dto.EvaluacionCreadaDTO;

public interface EstrategiaExportacion {
    byte[] exportar(EvaluacionCreadaDTO evaluacion);
    String getContentType();
    String getExtension();
}
