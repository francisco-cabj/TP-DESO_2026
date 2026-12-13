package com.example.demo.dto;

import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ValidacionCandidatosDTO {
    private boolean valido;
    private String mensaje;
    private List<CandidatoBloqueadoDTO> candidatosBloqueados;
}
