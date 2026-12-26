package com.camasirhane.spring_backend.bildirim.repository;

import com.camasirhane.spring_backend.bildirim.entity.BildirimTuru;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.query.Param;

public interface BildirimTuruRepository extends JpaRepository<BildirimTuru, Long> {

    Optional<BildirimTuru> findByKod(String kod);

    @Modifying
    @NativeQuery("""
            insert into bildirim_turu (kod, ad) values (:kod, :ad)
            on conflict (kod) do nothing
            """)
    void turuEkle(@Param("kod") String kod, @Param("ad") String ad);
}
