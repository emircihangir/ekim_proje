package com.camasirhane.spring_backend.rezervasyon.repository;

import com.camasirhane.spring_backend.rezervasyon.entity.Slot;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SlotRepository extends JpaRepository<Slot, Long> {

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
