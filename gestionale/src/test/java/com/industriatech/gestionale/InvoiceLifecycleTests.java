package com.industriatech.gestionale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.industriatech.gestionale.entity.Cliente;
import com.industriatech.gestionale.entity.Fattura;
import com.industriatech.gestionale.repository.ClienteRepository;
import com.industriatech.gestionale.repository.FatturaRepository;
import com.industriatech.gestionale.repository.PagamentoRepository;
import com.industriatech.gestionale.repository.UserPermissionRepository;
import com.industriatech.gestionale.repository.UserRepository;
import com.industriatech.gestionale.service.ClienteService;
import com.industriatech.gestionale.service.FatturaService;

@SpringBootTest
@Transactional
class InvoiceLifecycleTests {

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private FatturaService fatturaService;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private FatturaRepository fatturaRepository;

    @Autowired
    private PagamentoRepository pagamentoRepository;

    @Autowired
    private UserPermissionRepository userPermissionRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void clearData() {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(
                        "admin@example.test",
                        "test",
                        java.util.List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
        pagamentoRepository.deleteAll();
        fatturaRepository.deleteAll();
        clienteRepository.deleteAll();
        userPermissionRepository.deleteAll();
        userRepository.deleteAll();
    }

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void invoiceBecomesPaidOnlyAfterRecordedPaymentsCoverTotal() {
        Cliente cliente = createClient();
        Fattura fattura = createInvoice(cliente);

        assertThat(fattura.getStato()).isEqualTo(Fattura.StatoFattura.BOZZA);
        fatturaService.changeStatus(fattura.getId(), Fattura.StatoFattura.EMESSA);

        fatturaService.registerPayment(
                fattura.getId(),
                new BigDecimal("40.00"),
                LocalDate.of(2026, 12, 1),
                "Acconto demo");
        assertThat(fatturaService.findById(fattura.getId()).getStato())
                .isEqualTo(Fattura.StatoFattura.EMESSA);

        fatturaService.registerPayment(
                fattura.getId(),
                new BigDecimal("82.00"),
                LocalDate.of(2026, 12, 2),
                "Saldo demo");
        assertThat(fatturaService.findById(fattura.getId()).getStato())
                .isEqualTo(Fattura.StatoFattura.PAGATA);
        assertThat(fatturaService.findPayments(fattura.getId())).hasSize(2);
    }

    @Test
    void cancellationIsRejectedAfterAnyPayment() {
        Cliente cliente = createClient();
        Fattura fattura = createInvoice(cliente);
        fatturaService.changeStatus(fattura.getId(), Fattura.StatoFattura.EMESSA);
        fatturaService.registerPayment(
                fattura.getId(),
                new BigDecimal("20.00"),
                LocalDate.of(2026, 12, 1),
                null);

        assertThatThrownBy(() -> fatturaService.changeStatus(fattura.getId(), Fattura.StatoFattura.ANNULLATA))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(error -> ((ResponseStatusException) error).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void archivingClientPreservesLinkedInvoices() {
        Cliente cliente = createClient();
        Fattura fattura = createInvoice(cliente);

        clienteService.delete(cliente.getId());

        assertThat(clienteRepository.findById(cliente.getId()).orElseThrow().getArchiviatoAt()).isNotNull();
        assertThat(fatturaRepository.findById(fattura.getId())).isPresent();
    }

    private Cliente createClient() {
        Cliente cliente = new Cliente();
        cliente.setRagioneSociale("Cliente Demo");
        cliente.setTipoCliente(Cliente.TipoCliente.AZIENDA);
        return clienteService.create(cliente);
    }

    private Fattura createInvoice(Cliente cliente) {
        Fattura fattura = new Fattura();
        fattura.setNumero("DEMO-" + System.nanoTime());
        fattura.setDataEmissione(LocalDate.of(2026, 11, 30));
        fattura.setImponibile(new BigDecimal("100.00"));
        fattura.setIva(new BigDecimal("22.00"));
        fattura.setTotale(new BigDecimal("122.00"));
        fattura.setCliente(cliente);
        return fatturaService.create(fattura);
    }
}
