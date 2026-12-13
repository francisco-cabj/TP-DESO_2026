package com.example.demo.dao;

import com.example.demo.model.Evaluacion;
import java.util.List;
import java.util.Optional;

public interface EvaluacionDAO {
    List<Evaluacion> listarPorPuesto(String codigoPuesto);
    Optional<Evaluacion> buscarPorId(Long idEvaluacion);
    Evaluacion guardar(Evaluacion evaluacion);
}
