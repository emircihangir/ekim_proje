package com.camasirhane.spring_backend.rezervasyon.repository;

import com.camasirhane.spring_backend.rezervasyon.entity.Slot;

import jakarta.persistence.LockModeType;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SlotRepository extends JpaRepository<Slot, Long> {

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select s from Slot s where s.id = :id")
  Optional<Slot> kilitle(@Param("id") long id);

  @Query("""
      select s from Slot s
      where s.makineId = :makineId
        and s.baslangic >= :gunBaslangici
        and s.baslangic < :ertesiGunBaslangici
        and not exists (
            select r.id from Rezervasyon r
            where r.slot = s
              and r.durum = com.camasirhane.spring_backend.rezervasyon.entity.RezervasyonDurumu.AKTIF
        )
      order by s.baslangic, s.id
      """)
  List<Slot> bosSlotlariListele(
      @Param("makineId") Long makineId,
      @Param("gunBaslangici") OffsetDateTime gunBaslangici,
      @Param("ertesiGunBaslangici") OffsetDateTime ertesiGunBaslangici);
}
