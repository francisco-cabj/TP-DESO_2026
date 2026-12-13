package com.example.demo.state;

import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.Cuestionario;
import java.time.LocalDateTime;

public class EstadoActivo implements EstadoCuestionario {

    @Override
    public String getNombreEstado() {
        return "ACTIVO";
    }

    @Override
    public boolean bloqueaNuevaEvaluacion() {
        return true;
    }

    @Override
    public void iniciar(Cuestionario cuestionario) {
        cuestionario.setFechaInicio(LocalDateTime.now());
        cuestionario.cambiarEstado(new EstadoEnCurso());
    }

    @Override
    public void completar(Cuestionario cuestionario) {
        throw new ReglaNegocioException("Un cuestionario ACTIVO no puede pasar directamente a COMPLETADO.");
    }

    @Override
    public void marcarIncompleto(Cuestionario cuestionario) {
        throw new ReglaNegocioException("Un cuestionario ACTIVO no puede pasar directamente a INCOMPLETO.");
    }

    @Override
    public void marcarSinContestar(Cuestionario cuestionario) {
        cuestionario.cambiarEstado(new EstadoSinContestar());
    }
}
