package com.example.demo.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EvaluacionCreadaDTO {
    private Long idEvaluacion;
    private String nombreEvaluacion;
    private String codigoPuesto;
    private String nombrePuesto;
    private String nombreEmpresa;
    private LocalDateTime fechaCreacion;
    private List<CandidatoClaveDTO> candidatos;
}
