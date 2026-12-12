package com.example.demo.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EvaluacionDTO {
    private Long id;
    private String nombre;
    private LocalDateTime fechaCreacion;
    private String codigoPuesto;
    private String nombrePuesto;
}