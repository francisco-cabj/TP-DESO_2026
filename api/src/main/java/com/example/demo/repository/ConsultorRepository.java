package com.example.demo.repository;

import com.example.demo.model.Consultor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConsultorRepository extends JpaRepository<Consultor, Long> {
    Optional<Consultor> findByNombreUsuarioIgnoreCase(String nombreUsuario);
    Optional<Consultor> findFirstByOrderByIdAsc();
}
