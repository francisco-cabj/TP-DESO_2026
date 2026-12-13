package com.example.demo.state;

import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.Cuestionario;

public class EstadoSinContestar implements EstadoCuestionario {

    @Override
    public String getNombreEstado() {
        return "SIN_CONTESTAR";
    }

    @Override
    public boolean bloqueaNuevaEvaluacion() {
        return false;
    }

    @Override
    public void iniciar(Cuestionario cuestionario) {
        throw new ReglaNegocioException("Un cuestionario SIN_CONTESTAR no puede iniciarse.");
    }

    @Override
    public void completar(Cuestionario cuestionario) {
        throw new ReglaNegocioException("Un cuestionario SIN_CONTESTAR no puede completarse.");
    }

    @Override
    public void marcarIncompleto(Cuestionario cuestionario) {
        throw new ReglaNegocioException("Un cuestionario SIN_CONTESTAR no puede marcarse como INCOMPLETO.");
    }

    @Override
    public void marcarSinContestar(Cuestionario cuestionario) {
        throw new ReglaNegocioException("El cuestionario ya está SIN_CONTESTAR.");
    }
}
