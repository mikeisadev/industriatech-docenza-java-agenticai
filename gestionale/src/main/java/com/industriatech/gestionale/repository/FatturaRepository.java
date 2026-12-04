package com.industriatech.gestionale.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.industriatech.gestionale.entity.Fattura;

public interface FatturaRepository extends JpaRepository<Fattura, Long> {

    
} 
