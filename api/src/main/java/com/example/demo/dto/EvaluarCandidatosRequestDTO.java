package com.example.demo.dto;

import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EvaluarCandidatosRequestDTO {
    private String codigoPuesto;
    private String nombreEvaluacion;
    private Long idConsultor;
    private List<CandidatoClaveDTO> candidatos;
}
