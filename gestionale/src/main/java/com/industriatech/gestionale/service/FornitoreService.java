package com.industriatech.gestionale.service;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.industriatech.gestionale.entity.Fornitore;
import com.industriatech.gestionale.repository.FornitoreRepository;

@Service
@Transactional(readOnly = true)
public class FornitoreService {

    private final FornitoreRepository repository;

    public FornitoreService(FornitoreRepository repository) {
        this.repository = repository;
    }

    public List<Fornitore> findAll(Pageable pageable) {
        return repository.findAll(pageable).getContent();
    }

    public Fornitore findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Fornitore non trovato"));
    }

    @Transactional
    public Fornitore create(
            String ragioneSociale,
            String partitaIva,
            String codiceFiscale,
            String email,
            String telefono) {
        Fornitore fornitore = new Fornitore();
        apply(fornitore, ragioneSociale, partitaIva, codiceFiscale, email, telefono);
        return repository.save(fornitore);
    }

    @Transactional
    public Fornitore update(
            Long id,
            String ragioneSociale,
            String partitaIva,
            String codiceFiscale,
            String email,
            String telefono) {
        Fornitore fornitore = findById(id);
        apply(fornitore, ragioneSociale, partitaIva, codiceFiscale, email, telefono);
        return repository.save(fornitore);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Fornitore non trovato");
        }
        repository.deleteById(id);
    }

    private void apply(
            Fornitore fornitore,
            String ragioneSociale,
            String partitaIva,
            String codiceFiscale,
            String email,
            String telefono) {
        fornitore.setRagioneSociale(ragioneSociale.trim());
        fornitore.setPartitaIva(blankToNull(partitaIva));
        fornitore.setCodiceFiscale(blankToNull(codiceFiscale));
        fornitore.setEmail(blankToNull(email));
        fornitore.setTelefono(blankToNull(telefono));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
