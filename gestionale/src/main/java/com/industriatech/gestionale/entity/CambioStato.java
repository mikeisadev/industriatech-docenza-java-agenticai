package com.industriatech.gestionale.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "cambi_stato")
@Getter
@Setter
@NoArgsConstructor
public class CambioStato {

    public enum TipoEntita {
        FATTURA,
        CONTRATTO
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_entita", nullable = false, length = 20)
    private TipoEntita tipoEntita;

    @Column(name = "entita_id", nullable = false)
    private Long entitaId;

    @Column(name = "stato", nullable = false, length = 40)
    private String stato;

    @Column(name = "cambiato_il", nullable = false, updatable = false)
    private Instant cambiatoIl = Instant.now();

    @Column(name = "cambiato_da", nullable = false, length = 254)
    private String cambiatoDa;
}
