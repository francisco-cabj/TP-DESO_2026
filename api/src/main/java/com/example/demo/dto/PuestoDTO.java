package com.example.demo.dto;

import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PuestoDTO {
    private String codigo;
    private String nombre;
    private String descripcion;
    private Long idEmpresa;
    private String nombreEmpresa;
    private List<CompetenciaRequeridaDTO> competenciasRequeridas;
}