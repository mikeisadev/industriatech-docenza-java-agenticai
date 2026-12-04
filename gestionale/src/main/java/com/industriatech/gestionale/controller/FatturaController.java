package com.industriatech.gestionale.controller;

import java.net.URI;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.PositiveOrZero;
import com.industriatech.gestionale.entity.Cliente;
import com.industriatech.gestionale.entity.Fattura;
import com.industriatech.gestionale.entity.Pagamento;
import com.industriatech.gestionale.entity.CambioStato;
import com.industriatech.gestionale.service.FatturaService;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/fatture")
public class FatturaController {

    private final FatturaService fatturaService;

    public FatturaController(FatturaService fatturaService) {
        this.fatturaService = fatturaService;
    }

    @GetMapping
    @PreAuthorize("@permissionService.can(authentication, 'FATTURA', 'READ')")
    public ResponseEntity<List<FatturaView>> ottieniFatture(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int dimensione) {
        if (!parametriPaginazioneValidi(pagina, dimensione)) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(fatturaService.findAll(PageRequest.of(pagina, dimensione)).stream()
                .map(this::toView)
                .toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@permissionService.can(authentication, 'FATTURA', 'READ')")
    public ResponseEntity<FatturaView> ottieniFattura(@PathVariable Long id) {
        return ResponseEntity.ok(toView(fatturaService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("@permissionService.can(authentication, 'FATTURA', 'CREATE')")
    public ResponseEntity<FatturaView> creaFattura(@Valid @RequestBody FatturaRequest request) {
        Fattura creata = fatturaService.create(toEntity(request));
        return ResponseEntity.created(URI.create("/api/fatture/" + creata.getId())).body(toView(creata));
    }

    @PutMapping("/{id}")
    @PreAuthorize("@permissionService.can(authentication, 'FATTURA', 'UPDATE')")
    public ResponseEntity<FatturaView> aggiornaFattura(
            @PathVariable Long id,
            @Valid @RequestBody FatturaRequest request) {
        return ResponseEntity.ok(toView(fatturaService.update(id, toEntity(request))));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@permissionService.can(authentication, 'FATTURA', 'DELETE')")
    public ResponseEntity<Void> eliminaFattura(@PathVariable Long id) {
        fatturaService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/stato")
    @PreAuthorize("@permissionService.can(authentication, 'FATTURA', 'UPDATE')")
    public ResponseEntity<FatturaView> aggiornaStato(
            @PathVariable Long id,
            @Valid @RequestBody StatoFatturaRequest request) {
        return ResponseEntity.ok(toView(fatturaService.changeStatus(id, request.stato())));
    }

    @GetMapping("/{id}/pagamenti")
    @PreAuthorize("@permissionService.can(authentication, 'FATTURA', 'READ')")
    public ResponseEntity<List<PagamentoView>> ottieniPagamenti(@PathVariable Long id) {
        return ResponseEntity.ok(fatturaService.findPayments(id).stream()
                .map(this::toPagamentoView)
                .toList());
    }

    @GetMapping("/{id}/storico")
    @PreAuthorize("@permissionService.can(authentication, 'FATTURA', 'READ')")
    public ResponseEntity<List<StatoStoricoView>> storico(@PathVariable Long id) {
        return ResponseEntity.ok(fatturaService.findStatusHistory(id).stream()
                .map(this::toStatusHistoryView)
                .toList());
    }

    @PostMapping("/{id}/pagamenti")
    @PreAuthorize("@permissionService.can(authentication, 'FATTURA', 'UPDATE')")
    public ResponseEntity<PagamentoView> registraPagamento(
            @PathVariable Long id,
            @Valid @RequestBody PagamentoRequest request) {
        Pagamento pagamento = fatturaService.registerPayment(
                id,
                request.importo(),
                request.dataPagamento(),
                request.note());
        return ResponseEntity.created(URI.create("/api/fatture/" + id + "/pagamenti/" + pagamento.getId()))
                .body(toPagamentoView(pagamento));
    }

    private PagamentoView toPagamentoView(Pagamento pagamento) {
        return new PagamentoView(
                pagamento.getId(),
                pagamento.getPublicId(),
                pagamento.getImporto(),
                pagamento.getDataPagamento(),
                pagamento.getNote());
    }

    private StatoStoricoView toStatusHistoryView(CambioStato cambioStato) {
        return new StatoStoricoView(cambioStato.getStato(), cambioStato.getCambiatoIl(), cambioStato.getCambiatoDa());
    }

    private Fattura toEntity(FatturaRequest request) {
        Fattura fattura = new Fattura();
        fattura.setNumero(request.numero().trim());
        fattura.setDataEmissione(request.dataEmissione());
        fattura.setDataScadenza(request.dataScadenza());
        fattura.setImponibile(request.imponibile());
        fattura.setIva(request.iva());
        fattura.setTotale(request.totale());
        fattura.setNote(request.note());
        Cliente cliente = new Cliente();
        cliente.setId(request.clienteId());
        fattura.setCliente(cliente);
        return fattura;
    }

    private FatturaView toView(Fattura fattura) {
        return new FatturaView(
                fattura.getId(),
                fattura.getPublicId(),
                fattura.getNumero(),
                fattura.getDataEmissione(),
                fattura.getDataScadenza(),
                fattura.getImponibile(),
                fattura.getIva(),
                fattura.getTotale(),
                fattura.getStato(),
                fattura.getNote(),
                fattura.getCliente().getId());
    }

    private boolean parametriPaginazioneValidi(int pagina, int dimensione) {
        return pagina >= 0 && dimensione >= 1 && dimensione <= 100;
    }

    public record StatoFatturaRequest(@NotNull Fattura.StatoFattura stato) {
    }

    public record FatturaRequest(
            @NotBlank @Size(max = 20) String numero,
            @NotNull LocalDate dataEmissione,
            LocalDate dataScadenza,
            @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal imponibile,
            @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal iva,
            @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal totale,
            @Size(max = 500) String note,
            @NotNull Long clienteId) {
    }

    public record FatturaView(
            Long id,
            UUID publicId,
            String numero,
            LocalDate dataEmissione,
            LocalDate dataScadenza,
            BigDecimal imponibile,
            BigDecimal iva,
            BigDecimal totale,
            Fattura.StatoFattura stato,
            String note,
            Long clienteId) {
    }

    public record PagamentoRequest(
            @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal importo,
            @NotNull LocalDate dataPagamento,
            @Size(max = 500) String note) {
    }

    public record PagamentoView(
            Long id,
            UUID publicId,
            BigDecimal importo,
            LocalDate dataPagamento,
            String note) {
    }

    public record StatoStoricoView(String stato, Instant cambiatoIl, String cambiatoDa) {
    }
}
