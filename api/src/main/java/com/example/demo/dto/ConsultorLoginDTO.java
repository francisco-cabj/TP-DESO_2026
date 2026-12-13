package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ConsultorLoginDTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConsultorLoginDTO {
    private String usuario;
    private String password;
}
