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
    private final CandidatoDAO candidatoDAO;
    private final OpcionRespuestaDAO opcionRespuestaDAO;
    private final PreguntaDAO preguntaDAO;
    private final ConsultorDAO consultorDAO;
    private final AuditoriaDAO auditoriaDAO;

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

    public CandidatoDAO crearCandidatoDAO() {
        return candidatoDAO;
    }

    public OpcionRespuestaDAO crearOpcionRespuestaDAO() {
        return opcionRespuestaDAO;
    }

    public PreguntaDAO crearPreguntaDAO() {
        return preguntaDAO;
    }

    public ConsultorDAO crearConsultorDAO() {
        return consultorDAO;
    }

    public AuditoriaDAO crearAuditoriaDAO() {
        return auditoriaDAO;
    }
}
