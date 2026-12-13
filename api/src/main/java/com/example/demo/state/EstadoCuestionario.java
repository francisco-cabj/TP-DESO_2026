package com.example.demo.state;

import com.example.demo.model.Cuestionario;

public interface EstadoCuestionario {
    String getNombreEstado();
    boolean bloqueaNuevaEvaluacion();
    void iniciar(Cuestionario cuestionario);
    void completar(Cuestionario cuestionario);
    void marcarIncompleto(Cuestionario cuestionario);
    void marcarSinContestar(Cuestionario cuestionario);
}
