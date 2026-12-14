package com.example.demo.dao;

import com.example.demo.model.Competencia;
import com.example.demo.model.Factor;
import com.example.demo.model.Pregunta;
import com.example.demo.repository.PreguntaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PreguntaDAOImpl implements PreguntaDAO {

    private static final long SIN_FILTRO = 0L;

    private final PreguntaRepository preguntaRepository;

    @Override
    public void crearPregunta(Pregunta p) {
        preguntaRepository.save(p);
    }

    @Override
    public void modificarPregunta(Pregunta p) {
        preguntaRepository.save(p);
    }

    @Override
    @Transactional
    public void eliminarPregunta(Long id) {
        obtenerPorId(id)
                .filter(pregunta -> Boolean.TRUE.equals(pregunta.getActivo()))
                .ifPresent(pregunta -> {
                    pregunta.setActivo(false);
                    preguntaRepository.save(pregunta);
                });
    }

    @Override
    public Optional<Pregunta> obtenerPorId(Long id) {
        return id == null ? Optional.empty() : preguntaRepository.findById(id);
    }

    @Override
    public List<Pregunta> obtenerPreguntasPorFactor(Long idFactor) {
        return obtenerPreguntasActivasPorFactor(idFactor);
    }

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

    @Override
    public List<Pregunta> buscarPregunta(Competencia competencia, Factor factor, String nombrePregunta) {
        Long idCompetencia = competencia != null && competencia.getId() != null ? competencia.getId() : SIN_FILTRO;
        Long idFactor = factor != null && factor.getId() != null ? factor.getId() : SIN_FILTRO;
        String nombre = nombrePregunta == null ? "" : nombrePregunta.trim();
        return preguntaRepository.buscarPregunta(idCompetencia, idFactor, nombre);
    }

    @Override
    public boolean existePorNombreEnFactor(Long idFactor, String nombre) {
        return preguntaRepository.existsByFactorIdAndNombreIgnoreCaseAndActivoTrue(idFactor, nombre);
    }

    @Override
    public boolean existePorEnunciadoEnFactor(Long idFactor, String enunciado) {
        return preguntaRepository.existsByFactorIdAndEnunciadoIgnoreCaseAndActivoTrue(idFactor, enunciado);
    }

    @Override
    public boolean existeOtraConNombreEnFactor(Long idFactor, String nombre, Long idPregunta) {
        return preguntaRepository.existeOtraConNombreEnFactor(idFactor, nombre, idPregunta);
    }

    @Override
    public boolean existeOtraConEnunciadoEnFactor(Long idFactor, String enunciado, Long idPregunta) {
        return preguntaRepository.existeOtraConEnunciadoEnFactor(idFactor, enunciado, idPregunta);
    }

    @Override
    public List<Pregunta> buscarPreguntaPorTexto(String competencia, String factor, String nombrePregunta) {
        return preguntaRepository.buscarPreguntaPorTexto(competencia, factor, nombrePregunta);
    }
}
