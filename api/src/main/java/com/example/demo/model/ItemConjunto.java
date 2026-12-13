package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;

/** Elemento ordenado de un {@link ConjuntoOpciones}. */
@Entity
@Table(name = "item_conjunto")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemConjunto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_item_conjunto")
    private Long id;

    @Column(name = "orden", nullable = false)
    private Integer orden;

    @Column(name = "descripcion", nullable = false, length = 500)
    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_conjunto_opciones", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private ConjuntoOpciones conjuntoOpciones;
}
