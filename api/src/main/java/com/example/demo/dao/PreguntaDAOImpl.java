package com.example.demo.dao;

import com.example.demo.model.Pregunta;
import com.example.demo.repository.PreguntaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PreguntaDAOImpl implements PreguntaDAO {

    private final PreguntaRepository preguntaRepository;

    @Override
    public List<Pregunta> obtenerPreguntasActivasPorFactor(Long idFactor) {
        if (idFactor == null) {
            return List.of();
        }
        return preguntaRepository.findByFactorIdAndActivoTrue(idFactor);
    }

    @Override
    public long contarPreguntasActivasPorFactor(Long idFactor) {
        if (idFactor == null) {
            return 0;
        }
        return preguntaRepository.countByFactorIdAndActivoTrue(idFactor);
    }
}
