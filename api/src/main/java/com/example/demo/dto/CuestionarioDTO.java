package com.example.demo.dto;

import java.util.List;

public final class CuestionarioDTO {
    private CuestionarioDTO() {}

    public record ValidarClaveRequestDTO(String claveAcceso) {}

    public record OpcionCuestionarioDTO(Long id, String texto) {}

    public record PreguntaCuestionarioDTO(
            Long id,
            Integer numero,
            String enunciado,
            Long opcionSeleccionadaId,
            List<OpcionCuestionarioDTO> opciones
    ) {}

    public record BloqueCuestionarioDTO(
            Long cuestionarioId,
            int bloqueActual,
            int totalBloques,
            long segundosRestantes,
            boolean retomado,
            List<PreguntaCuestionarioDTO> preguntas
    ) {}

    public record RespuestaPreguntaDTO(Long preguntaId, Long opcionId) {}

    public record GuardarBloqueRequestDTO(
            String claveAcceso,
            int numeroBloque,
            List<RespuestaPreguntaDTO> respuestas
    ) {}

    public record ErrorCuestionarioDTO(String code, String message) {}
}
