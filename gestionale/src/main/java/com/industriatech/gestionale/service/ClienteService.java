package com.industriatech.gestionale.service;

import java.util.List;
import java.time.LocalDateTime;

import com.industriatech.gestionale.entity.Cliente;
import com.industriatech.gestionale.repository.ClienteRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public List<Cliente> findAll(Pageable pageable) {
        return clienteRepository.findAllByArchiviatoAtIsNull(pageable).getContent();
    }

    public Cliente findById(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente non trovato"));
    }

    @Transactional
    public Cliente create(Cliente cliente) {
        cliente.setId(null);
        return clienteRepository.save(cliente);
    }

    @Transactional
    public Cliente update(Long id, Cliente cliente) {
        Cliente existing = findById(id);
        if (existing.getArchiviatoAt() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un cliente archiviato non può essere modificato");
        }
        existing.setRagioneSociale(cliente.getRagioneSociale());
        existing.setPartitaIva(cliente.getPartitaIva());
        existing.setCodiceFiscale(cliente.getCodiceFiscale());
        existing.setEmail(cliente.getEmail());
        existing.setTipoCliente(cliente.getTipoCliente());
        existing.setTelefono(cliente.getTelefono());
        existing.setIndirizzo(cliente.getIndirizzo());
        existing.setCitta(cliente.getCitta());
        existing.setCap(cliente.getCap());
        existing.setProvincia(cliente.getProvincia());
        return clienteRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Cliente cliente = findById(id);
        if (cliente.getArchiviatoAt() == null) {
            cliente.setArchiviatoAt(LocalDateTime.now());
            clienteRepository.save(cliente);
        }
    }
}
