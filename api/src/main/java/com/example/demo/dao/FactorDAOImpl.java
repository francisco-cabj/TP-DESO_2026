package com.example.demo.dao;

import com.example.demo.model.Factor;
import com.example.demo.repository.FactorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FactorDAOImpl implements FactorDAO {

    private final FactorRepository factorRepository;

    @Override
    public void crearFactor(Factor f) {
        factorRepository.save(f);
    }

    @Override
    public void modificarFactor(Factor f) {
        factorRepository.save(f);
    }

    @Override
    public void eliminarFactor(Long id) {
        factorRepository.findById(id).ifPresent(f -> {
            f.setActivo(false);
            factorRepository.save(f);
        });
    }

    @Override
    public Optional<Factor> obtenerPorId(Long id) {
        return factorRepository.findById(id);
    }

    @Override
    public List<Factor> obtenerFactoresPorCompetencia(Long idCompetencia) {
        return factorRepository.findByCompetenciaIdAndActivoTrueOrderByNroOrdenAsc(idCompetencia);
    }

    @Override
    public List<Factor> buscarFactor(String nombreCompetencia, String nombreFactor) {
        return factorRepository.buscarFactor(nombreCompetencia, nombreFactor);
    }

    @Override
    public boolean existePorNombre(String nombre) {
        return factorRepository.existsByNombreIgnoreCaseAndActivoTrue(nombre);
    }

    @Override
    public boolean existeNroOrdenEnCompetencia(Long idCompetencia, Integer nroOrden) {
        return factorRepository.existsByCompetenciaIdAndNroOrdenAndActivoTrue(idCompetencia, nroOrden);
    }
}