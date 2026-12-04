package com.industriatech.gestionale.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.industriatech.gestionale.entity.Dipendente;

public interface DipendenteRepository extends JpaRepository<Dipendente, Long> {
}
