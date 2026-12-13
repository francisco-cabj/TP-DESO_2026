package com.example.demo.state;

import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.Cuestionario;

public class EstadoCompletado implements EstadoCuestionario {

    @Override
    public String getNombreEstado() {
        return "COMPLETADO";
    }

    @Override
    public boolean bloqueaNuevaEvaluacion() {
        return false;
    }

    @Override
    public void iniciar(Cuestionario cuestionario) {
        throw new ReglaNegocioException("Un cuestionario COMPLETADO no puede reiniciarse.");
    }

    @Override
    public void completar(Cuestionario cuestionario) {
        throw new ReglaNegocioException("El cuestionario ya está COMPLETADO.");
    }

    @Override
    public void marcarIncompleto(Cuestionario cuestionario) {
        throw new ReglaNegocioException("Un cuestionario COMPLETADO no puede marcarse como INCOMPLETO.");
    }

    @Override
    public void marcarSinContestar(Cuestionario cuestionario) {
        throw new ReglaNegocioException("Un cuestionario COMPLETADO no puede marcarse como SIN_CONTESTAR.");
    }
}
