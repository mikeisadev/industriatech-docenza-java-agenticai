package com.industriatech.gestionale.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.industriatech.gestionale.entity.Contratto;

public interface ContrattoRepository extends JpaRepository<Contratto, Long> {
}
