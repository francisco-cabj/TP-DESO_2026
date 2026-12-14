package com.example.demo.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** Operación realizada por un consultor sobre una entidad del sistema. */
@Entity
@Table(name = "registro_auditoria")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RegistroAuditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_registro_auditoria")
    private Long id;

    @Column(name = "fecha_hora", nullable = false, updatable = false)
    private LocalDateTime fechaHora;

    @Column(name = "detalle_operacion", nullable = false, updatable = false, columnDefinition = "TEXT")
    private String detalleOperacion;

    @Column(name = "entidad_afectada", nullable = false, updatable = false, columnDefinition = "TEXT")
    private String entidadAfectada;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_consultor", nullable = false, updatable = false)
    private Consultor consultor;

    @Builder
    public RegistroAuditoria(String detalleOperacion, String entidadAfectada, Consultor consultor) {
        this.fechaHora = LocalDateTime.now();
        this.detalleOperacion = detalleOperacion;
        this.entidadAfectada = entidadAfectada;
        this.consultor = consultor;
    }
}
