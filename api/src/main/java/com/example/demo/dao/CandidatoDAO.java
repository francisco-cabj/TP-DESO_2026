package com.example.demo.dao;

import com.example.demo.model.Candidato;
import java.util.List;

public interface CandidatoDAO {
    List<Candidato> buscarCandidatos(String apellido, String nombre, Long nroCandidato);
    List<Candidato> buscarPorNumeros(List<Long> nrosCandidatos);
    List<Candidato> buscarExistentesPorNumeros(List<Long> nrosCandidatos);
    List<Candidato> guardarTodos(List<Candidato> candidatos);
}
