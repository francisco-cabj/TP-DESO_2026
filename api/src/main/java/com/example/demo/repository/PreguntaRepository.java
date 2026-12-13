package com.example.demo.repository;

import com.example.demo.model.Pregunta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PreguntaRepository extends JpaRepository<Pregunta, Long> {
    List<Pregunta> findByFactorIdAndActivoTrue(Long idFactor);
    long countByFactorIdAndActivoTrue(Long idFactor);
}
