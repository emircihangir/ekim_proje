package com.camasirhane.spring_backend.ceza.repository;

import com.camasirhane.spring_backend.ceza.entity.Ceza;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CezaRepository extends JpaRepository<Ceza, Long> {

    List<Ceza> findByKullaniciIdOrderByIdDesc(Long kullaniciId);
}
