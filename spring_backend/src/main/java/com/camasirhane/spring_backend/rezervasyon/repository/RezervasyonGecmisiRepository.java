package com.camasirhane.spring_backend.rezervasyon.repository;

import com.camasirhane.spring_backend.rezervasyon.entity.RezervasyonGecmisi;

import java.util.List;

import org.springframework.data.repository.Repository;

/** Geçmiş yalnızca okunur; yazma işi PostgreSQL trigger'ına aittir. */
public interface RezervasyonGecmisiRepository extends Repository<RezervasyonGecmisi, Long> {
    List<RezervasyonGecmisi> findByRezervasyonIdOrderById(long rezervasyonId);
}
