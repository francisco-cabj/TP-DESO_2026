package com.example.demo.dao;

import com.example.demo.model.Competencia;
import com.example.demo.repository.CompetenciaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CompetenciaDAOImpl implements CompetenciaDAO {

    private final CompetenciaRepository competenciaRepository;

    @Override
    public List<Competencia> listarActivas() {
        return competenciaRepository.findByActivoTrueOrderByNombreAsc();
    }

    @Override
    public Optional<Competencia> buscarPorId(Long idCompetencia) {
        if (idCompetencia == null) {
            return Optional.empty();
        }
        return competenciaRepository.findById(idCompetencia);
    }
}