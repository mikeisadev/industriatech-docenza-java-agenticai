package com.industriatech.gestionale.controller;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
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

import com.industriatech.gestionale.entity.Dipendente;
import com.industriatech.gestionale.service.DipendenteService;

@RestController
@RequestMapping("/api/dipendenti")
public class DipendenteController {

    private final DipendenteService service;

    public DipendenteController(DipendenteService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("@permissionService.can(authentication, 'DIPENDENTE', 'READ')")
    public ResponseEntity<List<DipendenteView>> list(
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
    @PreAuthorize("@permissionService.can(authentication, 'DIPENDENTE', 'READ')")
    public DipendenteView get(@PathVariable Long id) {
        return toView(service.findById(id));
    }

    @PostMapping
    @PreAuthorize("@permissionService.can(authentication, 'DIPENDENTE', 'CREATE')")
    public ResponseEntity<DipendenteView> create(@Valid @RequestBody DipendenteRequest request) {
        Dipendente created = service.create(request.nome(), request.cognome());
        return ResponseEntity.status(HttpStatus.CREATED).body(toView(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("@permissionService.can(authentication, 'DIPENDENTE', 'UPDATE')")
    public DipendenteView update(@PathVariable Long id, @Valid @RequestBody DipendenteRequest request) {
        return toView(service.update(id, request.nome(), request.cognome()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@permissionService.can(authentication, 'DIPENDENTE', 'DELETE')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    private boolean validPagination(int pagina, int dimensione) {
        return pagina >= 0 && dimensione >= 1 && dimensione <= 100;
    }

    private DipendenteView toView(Dipendente dipendente) {
        return new DipendenteView(
                dipendente.getId(),
                dipendente.getPublicId(),
                dipendente.getNome(),
                dipendente.getCognome());
    }

    public record DipendenteRequest(
            @NotBlank @Size(max = 100) String nome,
            @NotBlank @Size(max = 100) String cognome) {
    }

    public record DipendenteView(Long id, UUID publicId, String nome, String cognome) {
    }
}
