package com.camasirhane.spring_backend.kullanici.service;

import com.camasirhane.spring_backend.kullanici.KullaniciRolu;
import com.camasirhane.spring_backend.kullanici.dto.DavetliKayitCevabi;
import com.camasirhane.spring_backend.kullanici.dto.DavetliKayitIstegi;
import com.camasirhane.spring_backend.kullanici.repository.DavetRepository.DavetKaydi;
import com.camasirhane.spring_backend.kullanici.repository.KullaniciRepository;
import com.camasirhane.spring_backend.kullanici.repository.OdaRepository;

import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OgrenciKayitService {

  private final DavetKullanimService davetler;
  private final OdaRepository odalar;
  private final KullaniciRepository kullanicilar;
  private final Pbkdf2PasswordEncoder parolalar;

  public OgrenciKayitService(
      DavetKullanimService davetler,
      OdaRepository odalar,
      KullaniciRepository kullanicilar,
      Pbkdf2PasswordEncoder parolalar) {
    this.davetler = davetler;
    this.odalar = odalar;
    this.kullanicilar = kullanicilar;
    this.parolalar = parolalar;
  }

  /** Hesabı davetteki odaya açar ve daveti tüketir. Hata olursa davet kullanılabilir kalır. */
  @Transactional
  public DavetliKayitCevabi kaydet(DavetliKayitIstegi istek) {
    // Yavaş olan parola özeti, kilitler kısa sürsün diye önce hesaplanır.
    String sifreHash = parolalar.encode(istek.sifre());

    DavetKaydi davet = davetler.kilitleVeDogrula(istek.davetKodu(), KullaniciRolu.OGRENCI);
    long odaId = davet.odaId();
    int kapasite = odalar.kilitle(odaId);
    if (odalar.ogrenciSayisi(odaId) >= kapasite) {
      throw new OdaDoluException();
    }
    long kullaniciId =
        kullanicilar.ogrenciEkle(odaId, istek.ad(), istek.soyad(), istek.eposta(), sifreHash);
    davetler.tuket(davet);

    return new DavetliKayitCevabi(kullaniciId);
  }
}
