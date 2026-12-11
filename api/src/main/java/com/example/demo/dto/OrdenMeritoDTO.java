package com.example.demo.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrdenMeritoDTO {
    private String codigoPuesto;
    private String nombrePuesto;
    private String nombreEmpresa;
    private String filtroEvaluacion; // Nombre de la evaluación elegida o "TODAS"
    private LocalDateTime fechaGeneracion;
    private List<CandidatoOrdenMeritoDTO> ordenMerito; // Candidatos COMPLETADOS que alcanzan los mínimos, ordenados por puntaje
    private Map<String, List<CandidatoOrdenMeritoDTO>> otrosEstados; // Agrupados por estado (NO_CALIFICA, INCOMPLETO, EN_CURSO, ACTIVO, SIN_CONTESTAR)
}