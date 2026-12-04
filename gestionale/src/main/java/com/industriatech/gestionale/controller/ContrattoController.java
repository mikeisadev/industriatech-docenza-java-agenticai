package com.industriatech.gestionale.controller;

import java.time.LocalDate;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.industriatech.gestionale.entity.Contratto;
import com.industriatech.gestionale.entity.CambioStato;
import com.industriatech.gestionale.service.ContrattoService;

@RestController
@RequestMapping("/api/contratti")
public class ContrattoController {

    private final ContrattoService service;

    public ContrattoController(ContrattoService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("@permissionService.can(authentication, 'CONTRATTO', 'READ')")
    public ResponseEntity<List<ContrattoView>> list(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int dimensione) {
        if (!validPagination(pagina, dimensione)) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(service.findAll(PageRequest.of(pagina, dimensione)).stream()
                .map(this::toView)
                .toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@permissionService.can(authentication, 'CONTRATTO', 'READ')")
    public ContrattoView get(@PathVariable Long id) {
        return toView(service.findById(id));
    }

    @GetMapping("/{id}/storico")
    @PreAuthorize("@permissionService.can(authentication, 'CONTRATTO', 'READ')")
    public List<StatoStoricoView> storico(@PathVariable Long id) {
        return service.findStatusHistory(id).stream()
                .map(cambio -> new StatoStoricoView(
                        cambio.getStato(),
                        cambio.getCambiatoIl(),
                        cambio.getCambiatoDa()))
                .toList();
    }

    @PostMapping
    @PreAuthorize("@permissionService.can(authentication, 'CONTRATTO', 'CREATE')")
    public ResponseEntity<ContrattoView> create(@Valid @RequestBody ContrattoRequest request) {
        Contratto created = service.create(
                request.tipo(),
                request.stato(),
                request.dataInizio(),
                request.dataFine(),
                request.dipendenteId(),
                request.fornitoreId(),
                request.fatturaId(),
                request.documentoUuid());
        return ResponseEntity.status(HttpStatus.CREATED).body(toView(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("@permissionService.can(authentication, 'CONTRATTO', 'UPDATE')")
    public ContrattoView update(@PathVariable Long id, @Valid @RequestBody ContrattoRequest request) {
        return toView(service.update(
                id,
                request.tipo(),
                request.stato(),
                request.dataInizio(),
                request.dataFine(),
                request.dipendenteId(),
                request.fornitoreId(),
                request.fatturaId(),
                request.documentoUuid()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@permissionService.can(authentication, 'CONTRATTO', 'DELETE')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    private boolean validPagination(int pagina, int dimensione) {
        return pagina >= 0 && dimensione >= 1 && dimensione <= 100;
    }

    private ContrattoView toView(Contratto contratto) {
        return new ContrattoView(
                contratto.getId(),
                contratto.getPublicId(),
                contratto.getTipo(),
                contratto.getStato(),
                contratto.getDataInizio(),
                contratto.getDataFine(),
                contratto.getDipendente() == null ? null : contratto.getDipendente().getId(),
                contratto.getFornitore() == null ? null : contratto.getFornitore().getId(),
                contratto.getFattura() == null ? null : contratto.getFattura().getId(),
                contratto.getDocumentoUuid());
    }

    public record ContrattoRequest(
            @NotNull Contratto.Tipo tipo,
            @NotBlank @Size(max = 40) String stato,
            @NotNull LocalDate dataInizio,
            LocalDate dataFine,
            Long dipendenteId,
            Long fornitoreId,
            Long fatturaId,
            @Size(max = 36) String documentoUuid) {
    }

    public record ContrattoView(
            Long id,
            UUID publicId,
            Contratto.Tipo tipo,
            String stato,
            LocalDate dataInizio,
            LocalDate dataFine,
            Long dipendenteId,
            Long fornitoreId,
            Long fatturaId,
            String documentoUuid) {
    }

    public record StatoStoricoView(String stato, Instant cambiatoIl, String cambiatoDa) {
    }
}
