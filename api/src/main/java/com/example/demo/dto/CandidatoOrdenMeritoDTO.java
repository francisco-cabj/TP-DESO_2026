package com.example.demo.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidatoOrdenMeritoDTO {
    private Integer posicion; // 1, 2, 3... solo para quienes entran en el Orden de Mérito
    private Long nroCandidato;
    private String apellido;
    private String nombre;
    private String tipoDocumento;
    private String nroDocumento;
    private String nombreEvaluacion;
    private String estadoCuestionario;
    private Boolean cumpleMinimos;
    private Double puntajeTotal; // null si el cuestionario no está COMPLETADO
    private LocalDateTime ultimoIngreso;
    private LocalDateTime fechaCambioEstado;
    private Integer cantAccesos;
    private List<DetalleCompetenciaMeritoDTO> detallesCompetencia;
}