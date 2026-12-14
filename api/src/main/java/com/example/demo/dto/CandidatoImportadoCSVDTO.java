package com.example.demo.dto;

import lombok.Data;

@Data
public class CandidatoImportadoCSVDTO {
    private Long nroCandidato;
    private String apellido;
    private String nombre;
    private String nroDocumento;
    private String tipoDocumento;
    private String fechaNacimiento;
    private String genero;
    private String nacionalidad;
    private String email;
    private String escolaridad;
    private Boolean eliminado;
}

