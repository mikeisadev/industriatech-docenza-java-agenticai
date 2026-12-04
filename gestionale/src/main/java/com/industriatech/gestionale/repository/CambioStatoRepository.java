package com.industriatech.gestionale.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.industriatech.gestionale.entity.CambioStato;

public interface CambioStatoRepository extends JpaRepository<CambioStato, Long> {
    List<CambioStato> findAllByTipoEntitaAndEntitaIdOrderByCambiatoIlAsc(
            CambioStato.TipoEntita tipoEntita,
            Long entitaId);
}
