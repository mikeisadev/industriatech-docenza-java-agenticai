package com.industriatech.gestionale.controller;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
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

import com.industriatech.gestionale.entity.Fornitore;
import com.industriatech.gestionale.service.FornitoreService;

@RestController
@RequestMapping("/api/fornitori")
public class FornitoreController {

    private final FornitoreService service;

    public FornitoreController(FornitoreService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("@permissionService.can(authentication, 'FORNITORE', 'READ')")
    public ResponseEntity<List<FornitoreView>> list(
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
    @PreAuthorize("@permissionService.can(authentication, 'FORNITORE', 'READ')")
    public FornitoreView get(@PathVariable Long id) {
        return toView(service.findById(id));
    }

    @PostMapping
    @PreAuthorize("@permissionService.can(authentication, 'FORNITORE', 'CREATE')")
    public ResponseEntity<FornitoreView> create(@Valid @RequestBody FornitoreRequest request) {
        Fornitore created = service.create(
                request.ragioneSociale(),
                request.partitaIva(),
                request.codiceFiscale(),
                request.email(),
                request.telefono());
        return ResponseEntity.status(HttpStatus.CREATED).body(toView(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("@permissionService.can(authentication, 'FORNITORE', 'UPDATE')")
    public FornitoreView update(@PathVariable Long id, @Valid @RequestBody FornitoreRequest request) {
        return toView(service.update(
                id,
                request.ragioneSociale(),
                request.partitaIva(),
                request.codiceFiscale(),
                request.email(),
                request.telefono()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@permissionService.can(authentication, 'FORNITORE', 'DELETE')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    private boolean validPagination(int pagina, int dimensione) {
        return pagina >= 0 && dimensione >= 1 && dimensione <= 100;
    }

    private FornitoreView toView(Fornitore fornitore) {
        return new FornitoreView(
                fornitore.getId(),
                fornitore.getPublicId(),
                fornitore.getRagioneSociale(),
                fornitore.getPartitaIva(),
                fornitore.getCodiceFiscale(),
                fornitore.getEmail(),
                fornitore.getTelefono());
    }

    public record FornitoreRequest(
            @NotBlank @Size(max = 150) String ragioneSociale,
            @Size(max = 16) String partitaIva,
            @Size(max = 16) String codiceFiscale,
            @Email @Size(max = 254) String email,
            @Size(max = 20) String telefono) {
    }

    public record FornitoreView(
            Long id,
            UUID publicId,
            String ragioneSociale,
            String partitaIva,
            String codiceFiscale,
            String email,
            String telefono) {
    }
}
