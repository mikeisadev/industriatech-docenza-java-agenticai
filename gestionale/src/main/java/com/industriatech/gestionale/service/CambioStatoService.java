package com.industriatech.gestionale.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.industriatech.gestionale.entity.CambioStato;
import com.industriatech.gestionale.repository.CambioStatoRepository;

@Service
@Transactional
public class CambioStatoService {

    private final CambioStatoRepository repository;

    public CambioStatoService(CambioStatoRepository repository) {
        this.repository = repository;
    }

    public void record(CambioStato.TipoEntita tipo, Long entityId, String state) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "È necessario autenticarsi per cambiare lo stato");
        }

        CambioStato record = new CambioStato();
        record.setTipoEntita(tipo);
        record.setEntitaId(entityId);
        record.setStato(state);
        record.setCambiatoDa(authentication.getName());
        repository.save(record);
    }

    @Transactional(readOnly = true)
    public List<CambioStato> findAll(CambioStato.TipoEntita tipo, Long entityId) {
        return repository.findAllByTipoEntitaAndEntitaIdOrderByCambiatoIlAsc(tipo, entityId);
    }
}
