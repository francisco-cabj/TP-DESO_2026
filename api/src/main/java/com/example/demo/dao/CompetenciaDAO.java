package com.example.demo.dao;

import com.example.demo.model.Competencia;

import java.util.List;
import java.util.Optional;

public interface CompetenciaDAO {
    List<Competencia> listarActivas();
    Optional<Competencia> buscarPorId(Long idCompetencia);
}