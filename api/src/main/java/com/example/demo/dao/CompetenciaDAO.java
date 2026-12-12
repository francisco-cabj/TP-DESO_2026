package com.example.demo.dao;

import com.example.demo.model.Competencia;
import java.util.List;
import java.util.Optional;

public interface CompetenciaDAO {
    Competencia guardar(Competencia competencia);
    Optional<Competencia> buscarPorId(Long id);
    List<Competencia> listarActivas();
    List<Competencia> buscarTodasActivas();
    List<Competencia> buscarPorNombreContiene(String nombre);
    boolean existePorCodigo(String codigo);
    boolean existePorNombre(String nombre);
}