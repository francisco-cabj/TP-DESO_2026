package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

/** Conjunto con nombre de opciones de respuesta ordenadas, reutilizable por varias preguntas. */
@Entity
@Table(name = "conjunto_opciones")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConjuntoOpciones {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_conjunto_opciones")
    private Long id;

    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Column(name = "descripcion", nullable = false, length = 500)
    private String descripcion;

    @Column(name = "activo", nullable = false)
    @Builder.Default
    private Boolean activo = true;

    @OneToMany(mappedBy = "conjuntoOpciones", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orden ASC")
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<ItemConjunto> items = new ArrayList<>();

    /** Agrega el item y lo vincula a este conjunto. */
    public void agregarItem(ItemConjunto item) {
        items.add(item);
        item.setConjuntoOpciones(this);
    }
}
