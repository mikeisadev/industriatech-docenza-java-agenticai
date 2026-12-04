package com.industriatech.gestionale.controller;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import com.industriatech.gestionale.entity.Cliente;
import com.industriatech.gestionale.service.ClienteService;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/clienti")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    @PreAuthorize("@permissionService.can(authentication, 'CLIENTE', 'READ')")
    public ResponseEntity<List<ClienteView>> ottieniClienti(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int dimensione) {
        if (!parametriPaginazioneValidi(pagina, dimensione)) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(clienteService.findAll(PageRequest.of(pagina, dimensione)).stream()
                .map(this::toView)
                .toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@permissionService.can(authentication, 'CLIENTE', 'READ')")
    public ResponseEntity<ClienteView> ottieniCliente(@PathVariable Long id) {
        return ResponseEntity.ok(toView(clienteService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("@permissionService.can(authentication, 'CLIENTE', 'CREATE')")
    public ResponseEntity<ClienteView> creaCliente(@Valid @RequestBody ClienteRequest request) {
        Cliente creato = clienteService.create(toEntity(request));
        return ResponseEntity.created(URI.create("/api/clienti/" + creato.getId())).body(toView(creato));
    }

    @PutMapping("/{id}")
    @PreAuthorize("@permissionService.can(authentication, 'CLIENTE', 'UPDATE')")
    public ResponseEntity<ClienteView> aggiornaCliente(
            @PathVariable Long id,
            @Valid @RequestBody ClienteRequest request) {
        return ResponseEntity.ok(toView(clienteService.update(id, toEntity(request))));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@permissionService.can(authentication, 'CLIENTE', 'DELETE')")
    public ResponseEntity<Void> eliminaCliente(@PathVariable Long id) {
        clienteService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private boolean parametriPaginazioneValidi(int pagina, int dimensione) {
        return pagina >= 0 && dimensione >= 1 && dimensione <= 100;
    }

    private Cliente toEntity(ClienteRequest request) {
        Cliente cliente = new Cliente();
        cliente.setRagioneSociale(request.ragioneSociale().trim());
        cliente.setPartitaIva(blankToNull(request.partitaIva()));
        cliente.setCodiceFiscale(blankToNull(request.codiceFiscale()));
        cliente.setEmail(blankToNull(request.email()));
        cliente.setTipoCliente(request.tipoCliente());
        cliente.setTelefono(blankToNull(request.telefono()));
        cliente.setIndirizzo(blankToNull(request.indirizzo()));
        cliente.setCitta(blankToNull(request.citta()));
        cliente.setCap(blankToNull(request.cap()));
        cliente.setProvincia(blankToNull(request.provincia()));
        return cliente;
    }

    private ClienteView toView(Cliente cliente) {
        return new ClienteView(
                cliente.getId(),
                cliente.getPublicId(),
                cliente.getRagioneSociale(),
                cliente.getPartitaIva(),
                cliente.getCodiceFiscale(),
                cliente.getEmail(),
                cliente.getTipoCliente(),
                cliente.getTelefono(),
                cliente.getIndirizzo(),
                cliente.getCitta(),
                cliente.getCap(),
                cliente.getProvincia(),
                cliente.getArchiviatoAt() != null);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public record ClienteRequest(
            @NotBlank @Size(max = 150) String ragioneSociale,
            @Size(max = 16) String partitaIva,
            @Size(max = 16) String codiceFiscale,
            @Email @Size(max = 254) String email,
            @NotNull Cliente.TipoCliente tipoCliente,
            @Size(max = 20) String telefono,
            @Size(max = 200) String indirizzo,
            @Size(max = 100) String citta,
            @Size(max = 5) String cap,
            @Size(max = 2) String provincia) {
    }

    public record ClienteView(
            Long id,
            UUID publicId,
            String ragioneSociale,
            String partitaIva,
            String codiceFiscale,
            String email,
            Cliente.TipoCliente tipoCliente,
            String telefono,
            String indirizzo,
            String citta,
            String cap,
            String provincia,
            boolean archiviato) {
    }
}
