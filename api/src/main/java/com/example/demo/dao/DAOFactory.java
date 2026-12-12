package com.example.demo.dao;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DAOFactory {

    private final FactorDAO factorDAO;
    private final PuestoDAO puestoDAO;
    private final CompetenciaDAO competenciaDAO;
    private final EvaluacionDAO evaluacionDAO;
    private final CuestionarioDAO cuestionarioDAO;
    private final OpcionRespuestaDAO opcionRespuestaDAO;
    private final PreguntaDAO preguntaDAO;

    public FactorDAO crearFactorDAO() {
        return factorDAO;
    }

    public PuestoDAO crearPuestoDAO() {
        return puestoDAO;
    }

    public CompetenciaDAO crearCompetenciaDAO() {
        return competenciaDAO;
    }

    public EvaluacionDAO crearEvaluacionDAO() {
        return evaluacionDAO;
    }

    public CuestionarioDAO crearCuestionarioDAO() {
        return cuestionarioDAO;
    }

    public OpcionRespuestaDAO crearOpcionRespuestaDAO() {
        return opcionRespuestaDAO;
    }

    public PreguntaDAO crearPreguntaDAO() {
        return preguntaDAO;
    }
}
