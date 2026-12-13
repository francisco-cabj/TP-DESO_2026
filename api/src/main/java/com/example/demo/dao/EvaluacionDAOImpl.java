package com.example.demo.dao;

import com.example.demo.model.Evaluacion;
import com.example.demo.repository.EvaluacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class EvaluacionDAOImpl implements EvaluacionDAO {

    private final EvaluacionRepository evaluacionRepository;

    @Override
    public List<Evaluacion> listarPorPuesto(String codigoPuesto) {
        if (codigoPuesto == null || codigoPuesto.isBlank()) {
            return List.of();
        }
        return evaluacionRepository.findByPuestoCodigoIgnoreCaseOrderByFechaCreacionDesc(codigoPuesto.trim());
    }

    @Override
    public Optional<Evaluacion> buscarPorId(Long idEvaluacion) {
        if (idEvaluacion == null) {
            return Optional.empty();
        }
        return evaluacionRepository.findById(idEvaluacion);
    }

    @Override
    public Evaluacion guardar(Evaluacion evaluacion) {
        return evaluacionRepository.save(evaluacion);
    }
}
