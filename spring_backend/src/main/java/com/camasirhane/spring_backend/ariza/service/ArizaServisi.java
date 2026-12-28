package com.camasirhane.spring_backend.ariza.service;

import com.camasirhane.spring_backend.ariza.dto.ArizaCevabi;
import com.camasirhane.spring_backend.ariza.dto.ArizaIstegi;
import com.camasirhane.spring_backend.ariza.dto.BakimIstegi;
import com.camasirhane.spring_backend.ariza.repository.ArizaKayitlari;
import com.camasirhane.spring_backend.kullanici.KullaniciRolu;
import com.camasirhane.spring_backend.kullanici.OturumSorgusu;
import com.camasirhane.spring_backend.makine.MakineDurumIslemleri;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

/** Arıza ve bakım kayıtlarını makine durum geçişiyle aynı transaction içinde işler. */
@Service
@Validated
public class ArizaServisi {

    private final OturumSorgusu oturumlar;
    private final MakineDurumIslemleri makineDurumlari;
    private final ArizaKayitlari kayitlar;

    public ArizaServisi(OturumSorgusu oturumlar, MakineDurumIslemleri makineDurumlari, ArizaKayitlari kayitlar) {
        this.oturumlar = oturumlar;
        this.makineDurumlari = makineDurumlari;
        this.kayitlar = kayitlar;
    }

    @Transactional
    public ArizaCevabi arizaAc(String authorization, @NotNull @Valid ArizaIstegi istek) {
        var kimlik = oturumlar.kimlikGetir(authorization);
        kimlik.rolDogrula(KullaniciRolu.OGRENCI);

        makineDurumlari.arizaAc(istek.makineId(), kimlik.kullaniciId());
        long arizaId = kayitlar.arizaOlustur(istek.makineId(), kimlik.kullaniciId(), istek.aciklama());
        return new ArizaCevabi(arizaId, istek.makineId(), istek.aciklama());
    }

    @Transactional
    public void bakimKaydet(String authorization, @Positive long arizaId, @NotNull @Valid BakimIstegi istek) {
        var kimlik = oturumlar.kimlikGetir(authorization);
        kimlik.rolDogrula(KullaniciRolu.GOREVLI, KullaniciRolu.YONETICI);

        var yer = kayitlar.yeriBul(arizaId);
        kimlik.camasirhaneYetkisiDogrula(yer.camasirhaneId(), yer.yurtId());

        kayitlar.bakimKaydet(arizaId, kimlik.kullaniciId(), istek.aciklama())
                .ifPresent(makineId -> makineDurumlari.bakimKapat(makineId, kimlik.kullaniciId()));
    }
}
