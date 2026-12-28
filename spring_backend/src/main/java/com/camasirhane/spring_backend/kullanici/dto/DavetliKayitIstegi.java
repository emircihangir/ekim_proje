package com.camasirhane.spring_backend.kullanici.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Öğrenci ve görevli kaydının ortak isteği. Alan kuralları: {@code arayuz/api/kayit.md}. Ad, soyad
 * ve e-postanın başındaki ve sonundaki boşluklar atılır, parola olduğu gibi kalır.
 */
public record DavetliKayitIstegi(
    @NotBlank(message = "Ad zorunludur.")
        @Size(max = 100, message = "Ad en fazla 100 karakter olabilir.")
        String ad,
    @NotBlank(message = "Soyad zorunludur.")
        @Size(max = 100, message = "Soyad en fazla 100 karakter olabilir.")
        String soyad,
    @NotBlank(message = "E-posta zorunludur.")
        @Email(message = "Geçerli bir e-posta adresi girilmelidir.")
        @Size(max = 254, message = "E-posta en fazla 254 karakter olabilir.")
        String eposta,
    @NotBlank(message = "Parola zorunludur.")
        @Size(min = 8, max = 128, message = "Parola 8 ile 128 karakter arasında olmalıdır.")
        String sifre,
    @NotBlank(message = "Davet kodu zorunludur.") String davetKodu) {

  public DavetliKayitIstegi {
    ad = kirp(ad);
    soyad = kirp(soyad);
    eposta = kirp(eposta);
  }

  private static String kirp(String metin) {
    return metin == null ? null : metin.strip();
  }

  /** Kaydın varsayılan metni parolayı ve davet kodunu da içerir ve günlüğe düşebilir. */
  @Override
  public String toString() {
    return "DavetliKayitIstegi[ad=" + ad + ", soyad=" + soyad + "]";
  }
}
