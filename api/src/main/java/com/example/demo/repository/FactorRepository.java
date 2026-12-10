package com.example.demo.repository;

import com.example.demo.model.Factor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FactorRepository extends JpaRepository<Factor, Long> {

    boolean existsByNombreIgnoreCaseAndActivoTrue(String nombre);

    boolean existsByCompetenciaIdAndNroOrdenAndActivoTrue(Long idCompetencia, Integer nroOrden);

    List<Factor> findByCompetenciaIdAndActivoTrueOrderByNroOrdenAsc(Long idCompetencia);

    @Query("""
           SELECT f FROM Factor f
           JOIN FETCH f.competencia c
           WHERE f.activo = true
             AND (:nombreCompetencia IS NULL OR LOWER(c.nombre) LIKE LOWER(CONCAT('%', :nombreCompetencia, '%')))
             AND (:nombreFactor IS NULL OR LOWER(f.nombre) LIKE LOWER(CONCAT('%', :nombreFactor, '%')))
           ORDER BY f.nombre ASC
           """)
    List<Factor> buscarFactor(@Param("nombreCompetencia") String nombreCompetencia,
                              @Param("nombreFactor") String nombreFactor);
}