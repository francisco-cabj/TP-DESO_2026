package com.example.demo.dto;

import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AltaPuestoRequestDTO {
    private String codigo;
    private String nombre;
    private String descripcion;
    private Long idEmpresa;
    private List<CompetenciaRequeridaDTO> competenciasRequeridas;
}