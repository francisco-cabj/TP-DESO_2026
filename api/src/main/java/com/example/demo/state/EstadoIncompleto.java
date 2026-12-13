package com.example.demo.state;

import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.Cuestionario;

public class EstadoIncompleto implements EstadoCuestionario {

    @Override
    public String getNombreEstado() {
        return "INCOMPLETO";
    }

    @Override
    public boolean bloqueaNuevaEvaluacion() {
        return false;
    }

    @Override
    public void iniciar(Cuestionario cuestionario) {
        throw new ReglaNegocioException("Un cuestionario INCOMPLETO no puede reiniciarse.");
    }

    @Override
    public void completar(Cuestionario cuestionario) {
        throw new ReglaNegocioException("Un cuestionario INCOMPLETO no puede completarse.");
    }

    @Override
    public void marcarIncompleto(Cuestionario cuestionario) {
        throw new ReglaNegocioException("El cuestionario ya está INCOMPLETO.");
    }

    @Override
    public void marcarSinContestar(Cuestionario cuestionario) {
        throw new ReglaNegocioException("Un cuestionario INCOMPLETO no puede pasar a SIN_CONTESTAR.");
    }
}
