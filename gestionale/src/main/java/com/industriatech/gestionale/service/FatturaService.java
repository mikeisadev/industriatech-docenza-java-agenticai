package com.industriatech.gestionale.service;

import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDate;

import com.industriatech.gestionale.entity.Cliente;
import com.industriatech.gestionale.entity.CambioStato;
import com.industriatech.gestionale.entity.Fattura;
import com.industriatech.gestionale.entity.Pagamento;
import com.industriatech.gestionale.repository.ClienteRepository;
import com.industriatech.gestionale.repository.FatturaRepository;
import com.industriatech.gestionale.repository.PagamentoRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class FatturaService {

    private final FatturaRepository fatturaRepository;
    private final ClienteRepository clienteRepository;
    private final PagamentoRepository pagamentoRepository;
    private final CambioStatoService cambioStatoService;

    public FatturaService(
            FatturaRepository fatturaRepository,
            ClienteRepository clienteRepository,
            PagamentoRepository pagamentoRepository,
            CambioStatoService cambioStatoService) {
        this.fatturaRepository = fatturaRepository;
        this.clienteRepository = clienteRepository;
        this.pagamentoRepository = pagamentoRepository;
        this.cambioStatoService = cambioStatoService;
    }

    public List<Fattura> findAll(Pageable pageable) {
        return fatturaRepository.findAll(pageable).getContent();
    }

    public Fattura findById(Long id) {
        return fatturaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Fattura non trovata"));
    }

    @Transactional
    public Fattura create(Fattura fattura) {
        fattura.setId(null);
        fattura.setStato(Fattura.StatoFattura.BOZZA);
        fattura.setCliente(resolveCliente(fattura));
        Fattura saved = fatturaRepository.save(fattura);
        cambioStatoService.record(CambioStato.TipoEntita.FATTURA, saved.getId(), saved.getStato().name());
        return saved;
    }

    @Transactional
    public Fattura update(Long id, Fattura fattura) {
        Fattura existing = findById(id);
        if (existing.getStato() != Fattura.StatoFattura.BOZZA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo le fatture in bozza possono essere modificate");
        }
        existing.setNumero(fattura.getNumero());
        existing.setDataEmissione(fattura.getDataEmissione());
        existing.setDataScadenza(fattura.getDataScadenza());
        existing.setImponibile(fattura.getImponibile());
        existing.setIva(fattura.getIva());
        existing.setTotale(fattura.getTotale());
        existing.setNote(fattura.getNote());
        existing.setCliente(resolveCliente(fattura));
        return fatturaRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        changeStatus(id, Fattura.StatoFattura.ANNULLATA);
    }

    @Transactional
    public Fattura changeStatus(Long id, Fattura.StatoFattura requestedStatus) {
        Fattura fattura = findById(id);
        if (requestedStatus == Fattura.StatoFattura.PAGATA) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Una fattura diventa pagata tramite la registrazione dei pagamenti");
        }
        if (requestedStatus == Fattura.StatoFattura.EMESSA
                && fattura.getStato() == Fattura.StatoFattura.BOZZA) {
            fattura.setStato(Fattura.StatoFattura.EMESSA);
            cambioStatoService.record(CambioStato.TipoEntita.FATTURA, id, fattura.getStato().name());
            return fatturaRepository.save(fattura);
        }
        if (requestedStatus == Fattura.StatoFattura.ANNULLATA
                && (fattura.getStato() == Fattura.StatoFattura.BOZZA
                        || fattura.getStato() == Fattura.StatoFattura.EMESSA)
                && !pagamentoRepository.existsByFatturaId(id)) {
            fattura.setStato(Fattura.StatoFattura.ANNULLATA);
            cambioStatoService.record(CambioStato.TipoEntita.FATTURA, id, fattura.getStato().name());
            return fatturaRepository.save(fattura);
        }
        throw new ResponseStatusException(HttpStatus.CONFLICT, "Transizione di stato fattura non consentita");
    }

    @Transactional
    public Pagamento registerPayment(
            Long fatturaId,
            BigDecimal importo,
            LocalDate dataPagamento,
            String note) {
        Fattura fattura = findById(fatturaId);
        if (fattura.getStato() != Fattura.StatoFattura.EMESSA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "I pagamenti richiedono una fattura emessa");
        }
        if (importo == null || importo.signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'importo del pagamento deve essere positivo");
        }
        BigDecimal pagato = pagamentoRepository.sumImportoByFatturaId(fatturaId);
        if (pagato.add(importo).compareTo(fattura.getTotale()) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Il pagamento supera il saldo residuo");
        }

        Pagamento pagamento = new Pagamento();
        pagamento.setFattura(fattura);
        pagamento.setImporto(importo);
        pagamento.setDataPagamento(dataPagamento);
        pagamento.setNote(note);
        Pagamento saved = pagamentoRepository.save(pagamento);
        if (pagato.add(importo).compareTo(fattura.getTotale()) == 0) {
            fattura.setStato(Fattura.StatoFattura.PAGATA);
            fatturaRepository.save(fattura);
            cambioStatoService.record(CambioStato.TipoEntita.FATTURA, fatturaId, fattura.getStato().name());
        }
        return saved;
    }

    public List<Pagamento> findPayments(Long fatturaId) {
        findById(fatturaId);
        return pagamentoRepository.findAllByFatturaIdOrderByDataPagamentoAsc(fatturaId);
    }

    public List<CambioStato> findStatusHistory(Long fatturaId) {
        findById(fatturaId);
        return cambioStatoService.findAll(CambioStato.TipoEntita.FATTURA, fatturaId);
    }

    private Cliente resolveCliente(Fattura fattura) {
        if (fattura.getCliente() == null || fattura.getCliente().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fattura deve riferirsi a un cliente");
        }
        Long clienteId = fattura.getCliente().getId();
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente non trovato"));
        if (cliente.getArchiviatoAt() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Non è possibile collegare un cliente archiviato");
        }
        return cliente;
    }
}
