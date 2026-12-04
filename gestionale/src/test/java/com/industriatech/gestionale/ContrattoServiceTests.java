package com.industriatech.gestionale;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import com.industriatech.gestionale.entity.Contratto;
import com.industriatech.gestionale.entity.Fattura;
import com.industriatech.gestionale.entity.Fornitore;
import com.industriatech.gestionale.repository.ContrattoRepository;
import com.industriatech.gestionale.repository.DipendenteRepository;
import com.industriatech.gestionale.repository.FatturaRepository;
import com.industriatech.gestionale.repository.FornitoreRepository;
import com.industriatech.gestionale.service.CambioStatoService;
import com.industriatech.gestionale.service.ContrattoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContrattoServiceTests {

    @Mock
    private ContrattoRepository contrattoRepository;

    @Mock
    private DipendenteRepository dipendenteRepository;

    @Mock
    private FornitoreRepository fornitoreRepository;

    @Mock
    private FatturaRepository fatturaRepository;

    @Mock
    private CambioStatoService cambioStatoService;

    @InjectMocks
    private ContrattoService contrattoService;

    @Test
    void creaContrattoDiFornituraCollegatoAllaFattura() {
        Fornitore fornitore = new Fornitore();
        Fattura fattura = new Fattura();
        when(fornitoreRepository.findById(4L)).thenReturn(Optional.of(fornitore));
        when(fatturaRepository.findById(7L)).thenReturn(Optional.of(fattura));
        when(contrattoRepository.save(any(Contratto.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Contratto created = contrattoService.create(
                Contratto.Tipo.FORNITURA,
                "IN_CORSO",
                LocalDate.of(2026, 1, 1),
                null,
                null,
                4L,
                7L,
                null);

        assertSame(fattura, created.getFattura());
    }
}
