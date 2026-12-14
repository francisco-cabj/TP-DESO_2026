package com.example.demo.dao;

import com.example.demo.model.RegistroAuditoria;
import com.example.demo.repository.RegistroAuditoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuditoriaDAOImpl implements AuditoriaDAO {

    private final RegistroAuditoriaRepository registroAuditoriaRepository;

    @Override
    public void registrarAuditoria(RegistroAuditoria registro) {
        registroAuditoriaRepository.save(registro);
    }
}
