package com.camasirhane.spring_backend.bildirim.repository;

import com.camasirhane.spring_backend.bildirim.entity.Bildirim;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.query.Param;

public interface BildirimRepository extends JpaRepository<Bildirim, Long> {

    boolean existsByKullaniciIdAndSlotIdAndBildirimTuruId(
            Long kullaniciId,
            Long slotId,
            Long bildirimTuruId);

    List<Bildirim> findByKullaniciIdOrderByOlusturmaZamaniDescIdDesc(Long kullaniciId);

    long countByKullaniciIdAndSlotId(Long kullaniciId, Long slotId);

    @Modifying
    @NativeQuery("""
            insert into bildirim (kullanici_id, slot_id, bildirim_turu_id, mesaj)
            values (:kullaniciId, :slotId, :turId, :mesaj)
            on conflict (kullanici_id, slot_id, bildirim_turu_id)
            where slot_id is not null and okundu = false do nothing
            """)
    void bildirimEkle(@Param("kullaniciId") long kullaniciId, @Param("slotId") long slotId,
                      @Param("turId") long turId, @Param("mesaj") String mesaj);
}
