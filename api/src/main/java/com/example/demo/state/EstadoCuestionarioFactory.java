package com.example.demo.state;

public final class EstadoCuestionarioFactory {

    private EstadoCuestionarioFactory() {
    }

    public static EstadoCuestionario desdeNombre(String nombreEstado) {
        if (nombreEstado == null) {
            return new EstadoActivo();
        }
        return switch (nombreEstado.trim().toUpperCase()) {
            case "ACTIVO" -> new EstadoActivo();
            case "EN_CURSO", "EN_PROCESO" -> new EstadoEnCurso();
            case "COMPLETADO", "COMPLETO" -> new EstadoCompletado();
            case "INCOMPLETO" -> new EstadoIncompleto();
            case "SIN_CONTESTAR" -> new EstadoSinContestar();
            default -> throw new IllegalArgumentException("Estado de cuestionario desconocido: " + nombreEstado);
        };
    }
}
