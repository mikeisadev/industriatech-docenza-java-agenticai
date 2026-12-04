package com.industriatech.gestionale.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.industriatech.gestionale.entity.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    Page<Cliente> findAllByArchiviatoAtIsNull(Pageable pageable);

    boolean existsByIdAndArchiviatoAtIsNull(Long id);
}
