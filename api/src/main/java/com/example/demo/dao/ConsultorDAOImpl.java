package com.example.demo.dao;

import com.example.demo.model.Consultor;
import com.example.demo.repository.ConsultorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ConsultorDAOImpl implements ConsultorDAO {

    private final ConsultorRepository consultorRepository;

    @Override
    public Optional<Consultor> buscarPorId(Long idConsultor) {
        if (idConsultor == null) {
            return Optional.empty();
        }
        return consultorRepository.findById(idConsultor);
    }

    @Override
    public Optional<Consultor> buscarPorNombreUsuario(String nombreUsuario) {
        if (nombreUsuario == null || nombreUsuario.isBlank()) {
            return Optional.empty();
        }
        return consultorRepository.findByNombreUsuarioIgnoreCase(nombreUsuario);
    }

    @Override
    public Optional<Consultor> obtenerConsultorPorDefecto() {
        return consultorRepository.findByNombreUsuarioIgnoreCase("ADMIN")
                .or(consultorRepository::findFirstByOrderByIdAsc);
    }
}
