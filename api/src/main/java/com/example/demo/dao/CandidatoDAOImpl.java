package com.example.demo.dao;

import com.example.demo.model.Candidato;
import com.example.demo.repository.CandidatoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CandidatoDAOImpl implements CandidatoDAO {

    private final CandidatoRepository candidatoRepository;

   @Override
public List<Candidato> buscarCandidatos(String apellido, String nombre, Long nroCandidato) {
    String filtroApellido = (apellido == null) ? "" : apellido.trim();
    String filtroNombre = (nombre == null) ? "" : nombre.trim();
    return candidatoRepository.buscarActivos(filtroApellido, filtroNombre, nroCandidato);
}

    @Override
    public List<Candidato> buscarPorNumeros(List<Long> nrosCandidatos) {
        if (nrosCandidatos == null || nrosCandidatos.isEmpty()) {
            return List.of();
        }
        return candidatoRepository.findByNroCandidatoInAndEliminadoFalse(nrosCandidatos);
    }

    @Override
    public List<Candidato> buscarExistentesPorNumeros(List<Long> nrosCandidatos) {
        if (nrosCandidatos == null || nrosCandidatos.isEmpty()) {
            return List.of();
        }
        return candidatoRepository.findAllById(nrosCandidatos);
    }

    @Override
    public List<Candidato> guardarTodos(List<Candidato> candidatos) {
        return candidatoRepository.saveAll(candidatos);
    }
}
