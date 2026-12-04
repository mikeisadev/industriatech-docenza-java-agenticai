package com.industriatech.gestionale.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.industriatech.gestionale.entity.Pagamento;

public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {
    List<Pagamento> findAllByFatturaIdOrderByDataPagamentoAsc(Long fatturaId);

    @Query("select coalesce(sum(p.importo), 0) from Pagamento p where p.fattura.id = :fatturaId")
    BigDecimal sumImportoByFatturaId(@Param("fatturaId") Long fatturaId);

    boolean existsByFatturaId(Long fatturaId);
}
