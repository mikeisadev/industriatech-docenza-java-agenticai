package com.industriatech.gestionale.service;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.industriatech.gestionale.entity.Dipendente;
import com.industriatech.gestionale.repository.DipendenteRepository;

@Service
@Transactional(readOnly = true)
public class DipendenteService {

    private final DipendenteRepository repository;

    public DipendenteService(DipendenteRepository repository) {
        this.repository = repository;
    }

    public List<Dipendente> findAll(Pageable pageable) {
        return repository.findAll(pageable).getContent();
    }

    public Dipendente findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Dipendente non trovato"));
    }

    @Transactional
    public Dipendente create(String nome, String cognome) {
        Dipendente dipendente = new Dipendente();
        dipendente.setNome(nome.trim());
        dipendente.setCognome(cognome.trim());
        return repository.save(dipendente);
    }

    @Transactional
    public Dipendente update(Long id, String nome, String cognome) {
        Dipendente dipendente = findById(id);
        dipendente.setNome(nome.trim());
        dipendente.setCognome(cognome.trim());
        return repository.save(dipendente);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Dipendente non trovato");
        }
        repository.deleteById(id);
    }
}
