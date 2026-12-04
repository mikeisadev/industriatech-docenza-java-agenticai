package com.industriatech.gestionale.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "clienti")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cliente {

    public enum TipoCliente {
        PRIVATO,
        AZIENDA
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Builder.Default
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

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_cliente", nullable = false, length = 20)
    private TipoCliente tipoCliente = TipoCliente.AZIENDA;

    @Column(length = 20)
    private String telefono;

    @Column(length = 200)
    private String indirizzo;

    @Column(length = 100)
    private String citta;

    @Column(length = 5)
    private String cap;

    @Column(length = 2)
    private String provincia;

    @Column(name = "data_creazione", nullable = false, updatable = false)
    private LocalDateTime dataCreazione;

    @ToString.Exclude
    @JsonIgnore
    @Builder.Default
    @OneToMany(mappedBy = "cliente")
    private List<Fattura> fatture = new ArrayList<>();

    @Column(name = "archiviato_at")
    private LocalDateTime archiviatoAt;

    @jakarta.persistence.PrePersist
    private void prePersist() {
        if (dataCreazione == null) {
            dataCreazione = LocalDateTime.now();
        }
    }
}
