package com.example.demo.dao;

import com.example.demo.model.Factor;
import java.util.List;
import java.util.Optional;

public interface FactorDAO {
    void crearFactor(Factor f);
    void modificarFactor(Factor f);
    void eliminarFactor(Long id);
    Optional<Factor> obtenerPorId(Long id);
    List<Factor> obtenerFactoresPorCompetencia(Long idCompetencia);
    List<Factor> buscarFactor(String nombreCompetencia, String nombreFactor);
    boolean existePorNombre(String nombre);
    boolean existeNroOrdenEnCompetencia(Long idCompetencia, Integer nroOrden);
}