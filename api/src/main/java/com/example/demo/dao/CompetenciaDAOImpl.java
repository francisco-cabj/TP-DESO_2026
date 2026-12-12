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
    public Competencia guardar(Competencia competencia) {
        return competenciaRepository.save(competencia);
    }

    @Override
    public Optional<Competencia> buscarPorId(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return competenciaRepository.findById(id);
    }

    @Override
    public List<Competencia> listarActivas() {
        return competenciaRepository.findByActivoTrueOrderByNombreAsc();
    }

    @Override
    public List<Competencia> buscarTodasActivas() {
        return competenciaRepository.findByActivoTrueOrderByCodigoAsc();
    }

    @Override
    public List<Competencia> buscarPorNombreContiene(String nombre) {
        return competenciaRepository.findByActivoTrueAndNombreContainingIgnoreCaseOrderByCodigoAsc(nombre);
    }

    @Override
    public boolean existePorCodigo(String codigo) {
        return competenciaRepository.existsByCodigoIgnoreCase(codigo);
    }

    @Override
    public boolean existePorNombre(String nombre) {
        return competenciaRepository.existsByNombreIgnoreCase(nombre);
    }
}