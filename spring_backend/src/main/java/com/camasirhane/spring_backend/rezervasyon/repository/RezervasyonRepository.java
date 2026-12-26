package com.camasirhane.spring_backend.rezervasyon.repository;

import com.camasirhane.spring_backend.rezervasyon.entity.Rezervasyon;
import com.camasirhane.spring_backend.rezervasyon.entity.RezervasyonDurumu;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface RezervasyonRepository extends JpaRepository<Rezervasyon, Long> {
    boolean existsBySlotIdAndDurum(long slotId, RezervasyonDurumu durum);

    @EntityGraph(attributePaths = "slot")
    List<Rezervasyon> findByKullaniciIdOrderByIdDesc(long kullaniciId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Rezervasyon r where r.id = :id")
    Optional<Rezervasyon> kilitle(@Param("id") long id);

    @Query("select r.kullaniciId from Rezervasyon r where r.id = :id")
    Optional<Long> sahip(@Param("id") long id);
}
