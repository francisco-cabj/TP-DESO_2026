package com.example.demo.dto;

import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ValidacionPuestoDTO {
    private boolean evaluable;
    private String mensaje;
    private String codigoPuesto;
    private String nombrePuesto;
    private String nombreEmpresa;
    private List<CompetenciaRequeridaDTO> competenciasEvaluables;
    private List<CompetenciaNoEvaluadaDTO> competenciasNoEvaluables;
}
