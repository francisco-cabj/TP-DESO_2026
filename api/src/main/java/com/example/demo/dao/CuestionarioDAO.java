package com.example.demo.dao;

import com.example.demo.model.Cuestionario;
import java.util.List;

public interface CuestionarioDAO {
    List<Cuestionario> buscarPorPuesto(String codigoPuesto);
    List<Cuestionario> buscarPorPuestoYEvaluacion(String codigoPuesto, Long idEvaluacion);
    List<Cuestionario> buscarPorCandidatos(List<Long> nrosCandidatos);
    Cuestionario guardar(Cuestionario cuestionario);
    boolean existeClaveVigente(String claveIngreso);
}
