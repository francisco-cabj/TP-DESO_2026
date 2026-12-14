package com.example.demo.service;

import com.example.demo.dao.DAOFactory;
import com.example.demo.exception.ReglaNegocioException;
import com.example.demo.model.Consultor;
import com.example.demo.model.RegistroAuditoria;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ServicioAuditoria {

    private final DAOFactory daoFactory;

    /** Registra al consultor responsable en la misma transacción que la operación auditada. */
    @Transactional
    public void registrarAuditoria(String detalleOperacion, String entidadAfectada, String usuario) {
        if (usuario == null || usuario.isBlank()) {
            throw new ReglaNegocioException("Debe indicar el usuario responsable de la operación.");
        }
        if (detalleOperacion == null || detalleOperacion.isBlank()) {
            throw new ReglaNegocioException("El detalle de la operación es obligatorio.");
        }
        if (entidadAfectada == null || entidadAfectada.isBlank()) {
            throw new ReglaNegocioException("La entidad afectada es obligatoria.");
        }

        Consultor consultor = daoFactory.crearConsultorDAO().buscarPorNombreUsuario(usuario.strip())
                .orElseThrow(() -> new ReglaNegocioException("No se encontró al consultor responsable de la operación."));

        RegistroAuditoria registro = new RegistroAuditoria(detalleOperacion.strip(), entidadAfectada.strip(), consultor);
        daoFactory.crearAuditoriaDAO().registrarAuditoria(registro);
    }
}
