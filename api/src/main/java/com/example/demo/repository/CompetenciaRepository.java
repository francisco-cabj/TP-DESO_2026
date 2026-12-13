package com.example.demo.repository;

import com.example.demo.model.Competencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompetenciaRepository extends JpaRepository<Competencia, Long> {
    List<Competencia> findByActivoTrueOrderByNombreAsc();
    List<Competencia> findByActivoTrueOrderByCodigoAsc();
    List<Competencia> findByActivoTrueAndNombreContainingIgnoreCaseOrderByCodigoAsc(String nombre);
    boolean existsByCodigoIgnoreCase(String codigo);
    boolean existsByNombreIgnoreCase(String nombre);
}