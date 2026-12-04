package com.industriatech.gestionale.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.industriatech.gestionale.entity.Contratto;
import com.industriatech.gestionale.entity.CambioStato;
import com.industriatech.gestionale.entity.Dipendente;
import com.industriatech.gestionale.entity.Fattura;
import com.industriatech.gestionale.entity.Fornitore;
import com.industriatech.gestionale.repository.ContrattoRepository;
import com.industriatech.gestionale.repository.DipendenteRepository;
import com.industriatech.gestionale.repository.FatturaRepository;
import com.industriatech.gestionale.repository.FornitoreRepository;

@Service
@Transactional(readOnly = true)
public class ContrattoService {

    private final ContrattoRepository repository;
    private final DipendenteRepository dipendenteRepository;
    private final FornitoreRepository fornitoreRepository;
    private final FatturaRepository fatturaRepository;
    private final CambioStatoService cambioStatoService;

    public ContrattoService(
            ContrattoRepository repository,
            DipendenteRepository dipendenteRepository,
            FornitoreRepository fornitoreRepository,
            FatturaRepository fatturaRepository,
            CambioStatoService cambioStatoService) {
        this.repository = repository;
        this.dipendenteRepository = dipendenteRepository;
        this.fornitoreRepository = fornitoreRepository;
        this.fatturaRepository = fatturaRepository;
        this.cambioStatoService = cambioStatoService;
    }

    public List<Contratto> findAll(Pageable pageable) {
        return repository.findAll(pageable).getContent();
    }

    public Contratto findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contratto non trovato"));
    }

    @Transactional
    public Contratto create(
            Contratto.Tipo tipo,
            String stato,
            LocalDate dataInizio,
            LocalDate dataFine,
            Long dipendenteId,
            Long fornitoreId,
            Long fatturaId,
            String documentoUuid) {
        Contratto contratto = new Contratto();
        apply(contratto, tipo, stato, dataInizio, dataFine, dipendenteId, fornitoreId, fatturaId, documentoUuid);
        Contratto saved = repository.save(contratto);
        cambioStatoService.record(CambioStato.TipoEntita.CONTRATTO, saved.getId(), saved.getStato());
        return saved;
    }

    @Transactional
    public Contratto update(
            Long id,
            Contratto.Tipo tipo,
            String stato,
            LocalDate dataInizio,
            LocalDate dataFine,
            Long dipendenteId,
            Long fornitoreId,
            Long fatturaId,
            String documentoUuid) {
        Contratto contratto = findById(id);
        String oldStatus = contratto.getStato();
        apply(contratto, tipo, stato, dataInizio, dataFine, dipendenteId, fornitoreId, fatturaId, documentoUuid);
        Contratto saved = repository.save(contratto);
        if (!oldStatus.equals(saved.getStato())) {
            cambioStatoService.record(CambioStato.TipoEntita.CONTRATTO, id, saved.getStato());
        }
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Contratto non trovato");
        }
        repository.deleteById(id);
    }

    public List<CambioStato> findStatusHistory(Long id) {
        findById(id);
        return cambioStatoService.findAll(CambioStato.TipoEntita.CONTRATTO, id);
    }

    private void apply(
            Contratto contratto,
            Contratto.Tipo tipo,
            String stato,
            LocalDate dataInizio,
            LocalDate dataFine,
            Long dipendenteId,
            Long fornitoreId,
            Long fatturaId,
            String documentoUuid) {
        if (dataFine != null && dataFine.isBefore(dataInizio)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La data finale precede quella iniziale");
        }
        boolean isLabor = tipo == Contratto.Tipo.LAVORO;
        if ((isLabor && (dipendenteId == null || fornitoreId != null))
                || (!isLabor && (fornitoreId == null || dipendenteId != null))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Il contratto deve essere collegato al dipendente o al fornitore coerente con la tipologia");
        }

        Dipendente dipendente = dipendenteId == null ? null : dipendenteRepository.findById(dipendenteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Dipendente non trovato"));
        Fornitore fornitore = fornitoreId == null ? null : fornitoreRepository.findById(fornitoreId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Fornitore non trovato"));
        Fattura fattura = fatturaId == null ? null : fatturaRepository.findById(fatturaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Fattura non trovata"));

        contratto.setTipo(tipo);
        contratto.setStato(stato.trim());
        contratto.setDataInizio(dataInizio);
        contratto.setDataFine(dataFine);
        contratto.setDipendente(dipendente);
        contratto.setFornitore(fornitore);
        contratto.setFattura(fattura);
        contratto.setDocumentoUuid(documentoUuid == null || documentoUuid.isBlank() ? null : documentoUuid.trim());
    }
}
