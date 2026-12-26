package com.camasirhane.spring_backend.rezervasyon.repository;

import com.camasirhane.spring_backend.rezervasyon.entity.Rezervasyon;
import com.camasirhane.spring_backend.rezervasyon.entity.RezervasyonDurumu;

import jakarta.persistence.LockModeType;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface RezervasyonRepository extends JpaRepository<Rezervasyon, Long> {
    interface MakineSlotSatiri {
        Long getMakineId();

        Long getSlotId();

        OffsetDateTime getBaslangic();

        OffsetDateTime getBitis();
    }

    @Query("""
            select s.makineId as makineId,
                   s.id as slotId,
                   s.baslangic as baslangic,
                   s.bitis as bitis
            from Rezervasyon r
            join r.slot s
            where s.makineId in :makineIdleri
              and r.durum = :durum
              and s.bitis > :simdi
            order by s.makineId, s.baslangic, s.id
            """)
    List<MakineSlotSatiri> aktifMakineSlotlariniListele(
            @Param("makineIdleri") Collection<Long> makineIdleri,
            @Param("durum") RezervasyonDurumu durum,
            @Param("simdi") OffsetDateTime simdi);

    boolean existsBySlotIdAndDurum(long slotId, RezervasyonDurumu durum);

    @EntityGraph(attributePaths = "slot")
    List<Rezervasyon> findByKullaniciIdOrderByIdDesc(long kullaniciId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Rezervasyon r where r.id = :id")
    Optional<Rezervasyon> kilitle(@Param("id") long id);

    @Query("select r.kullaniciId from Rezervasyon r where r.id = :id")
    Optional<Long> sahip(@Param("id") long id);
}
