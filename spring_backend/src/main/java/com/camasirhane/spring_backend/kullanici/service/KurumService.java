package com.camasirhane.spring_backend.kullanici.service;

import com.camasirhane.spring_backend.kullanici.dto.KurumKayitCevabi;
import com.camasirhane.spring_backend.kullanici.dto.KurumKayitIstegi;
import com.camasirhane.spring_backend.kullanici.repository.KullaniciRepository;
import com.camasirhane.spring_backend.kullanici.repository.KurumRepository;

import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class KurumService {

  private final KurumRepository kurumlar;
  private final KullaniciRepository kullanicilar;
  private final Pbkdf2PasswordEncoder parolalar;

  public KurumService(
      KurumRepository kurumlar,
      KullaniciRepository kullanicilar,
      Pbkdf2PasswordEncoder parolalar) {
    this.kurumlar = kurumlar;
    this.kullanicilar = kullanicilar;
    this.parolalar = parolalar;
  }

  /** Kurumu ilk blok, oda, çamaşırhane ve yöneticisiyle ekler. Biri eklenemezse hiçbiri kalmaz. */
  @Transactional
  public KurumKayitCevabi kaydet(KurumKayitIstegi istek) {
    String sifreHash = parolalar.encode(istek.sifre());

    long yurtId =
        kurumlar.yurtEkle(
            istek.tur(), istek.ad(), istek.adres(), istek.kapasite().intValueExact());
    long blokId = kurumlar.ilkBlokEkle(yurtId, istek.blokAdi());
    kurumlar.ilkOdaEkle(blokId, istek.odaNo());
    kurumlar.ilkCamasirhaneEkle(blokId, istek.camasirhaneAdi());
    long kullaniciId =
        kullanicilar.yoneticiEkle(
            yurtId, istek.yoneticiAd(), istek.yoneticiSoyad(), istek.eposta(), sifreHash);

    return new KurumKayitCevabi(yurtId, kullaniciId);
  }
}
