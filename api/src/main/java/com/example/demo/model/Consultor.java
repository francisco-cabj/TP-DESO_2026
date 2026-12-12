package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "consultor")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Consultor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_consultor")
    private Long id;

    @Column(name = "nombre_usuario", nullable = false, unique = true, length = 15)
    private String nombreUsuario;

    @Column(name = "contrasenia", nullable = false, length = 100)
    private String contrasenia;

    @Column(name = "tipo_acceso", nullable = false, length = 30)
    @Builder.Default
    private String tipoAcceso = "CONSULTOR";
}