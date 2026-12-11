package com.example.demo.dao;

import com.example.demo.model.Cuestionario;
import com.example.demo.repository.CuestionarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CuestionarioDAOImpl implements CuestionarioDAO {

    private final CuestionarioRepository cuestionarioRepository;

    @Override
    public List<Cuestionario> buscarPorPuesto(String codigoPuesto) {
        if (codigoPuesto == null || codigoPuesto.isBlank()) {
            return List.of();
        }
        return cuestionarioRepository.findByCodigoPuesto(codigoPuesto.trim());
    }

    @Override
    public List<Cuestionario> buscarPorPuestoYEvaluacion(String codigoPuesto, Long idEvaluacion) {
        if (codigoPuesto == null || codigoPuesto.isBlank()) {
            return List.of();
        }
        if (idEvaluacion == null) {
            return buscarPorPuesto(codigoPuesto);
        }
        return cuestionarioRepository.findByCodigoPuestoAndEvaluacion(codigoPuesto.trim(), idEvaluacion);
    }
}