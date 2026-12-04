package com.industriatech.gestionale.entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "fornitori")
@Getter
@Setter
@NoArgsConstructor
public class Fornitore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_id", unique = true, nullable = false, updatable = false)
    private UUID publicId = UUID.randomUUID();

    @Column(name = "ragione_sociale", nullable = false, length = 150)
    private String ragioneSociale;

    @Column(name = "partita_iva", unique = true, length = 16)
    private String partitaIva;

    @Column(name = "codice_fiscale", unique = true, length = 16)
    private String codiceFiscale;

    @Column(unique = true, length = 254)
    private String email;

    @Column(length = 20)
    private String telefono;
}
