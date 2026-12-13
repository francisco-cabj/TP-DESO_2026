package com.example.demo.state;

import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.Cuestionario;
import java.time.LocalDateTime;

public class EstadoEnCurso implements EstadoCuestionario {

    @Override
    public String getNombreEstado() {
        return "EN_CURSO";
    }

    @Override
    public boolean bloqueaNuevaEvaluacion() {
        return true;
    }

    @Override
    public void iniciar(Cuestionario cuestionario) {
        throw new ReglaNegocioException("El cuestionario ya se encuentra EN_CURSO.");
    }

    @Override
    public void completar(Cuestionario cuestionario) {
        cuestionario.setFechaFin(LocalDateTime.now());
        cuestionario.cambiarEstado(new EstadoCompletado());
    }

    @Override
    public void marcarIncompleto(Cuestionario cuestionario) {
        cuestionario.cambiarEstado(new EstadoIncompleto());
    }

    @Override
    public void marcarSinContestar(Cuestionario cuestionario) {
        throw new ReglaNegocioException("Un cuestionario EN_CURSO no puede pasar a SIN_CONTESTAR.");
    }
}
