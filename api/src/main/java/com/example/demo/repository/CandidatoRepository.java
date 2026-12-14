package com.example.demo.repository;

import com.example.demo.model.Candidato;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CandidatoRepository extends JpaRepository<Candidato, Long> {

   @Query("SELECT c FROM Candidato c WHERE c.eliminado = false " +
       "AND (:apellido IS NULL OR UPPER(c.apellido) LIKE CONCAT('%', UPPER(CAST(:apellido AS String)), '%')) " +
       "AND (:nombre IS NULL OR UPPER(c.nombre) LIKE CONCAT('%', UPPER(CAST(:nombre AS String)), '%')) " +
       "AND (:nroCandidato IS NULL OR c.nroCandidato = :nroCandidato) " +
       "ORDER BY c.apellido, c.nombre")
List<Candidato> buscarActivos(@Param("apellido") String apellido,
                              @Param("nombre") String nombre,
                              @Param("nroCandidato") Integer nroCandidato);

    List<Candidato> findByNroCandidatoInAndEliminadoFalse(List<Long> nrosCandidatos);
}
