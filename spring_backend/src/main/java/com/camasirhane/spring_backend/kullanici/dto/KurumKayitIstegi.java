package com.camasirhane.spring_backend.kullanici.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Alan kuralları: {@code arayuz/api/kurumlar.md}. Metinlerin başındaki ve sonundaki boşluklar
 * atılır, parola olduğu gibi kalır.
 *
 * @param kapasite {@code Integer} olsaydı 2.5 gibi bir değer sessizce 2'ye yuvarlanırdı.
 */
public record KurumKayitIstegi(
    @NotNull(message = TUR_MESAJI) @Pattern(regexp = "YURT|KURUM", message = TUR_MESAJI)
        String tur,
    @NotBlank(message = "Kurum adı zorunludur.")
        @Size(max = 150, message = "Kurum adı en fazla 150 karakter olabilir.")
        String ad,
    @NotBlank(message = "Adres zorunludur.") String adres,
    @NotNull(message = KAPASITE_MESAJI)
        @Positive(message = KAPASITE_MESAJI)
        @Digits(integer = 10, fraction = 0, message = KAPASITE_MESAJI)
        @Max(value = Integer.MAX_VALUE, message = "Kapasite çok büyük.")
        BigDecimal kapasite,
    @NotBlank(message = "Yönetici adı zorunludur.")
        @Size(max = 100, message = "Yönetici adı en fazla 100 karakter olabilir.")
        String yoneticiAd,
    @NotBlank(message = "Yönetici soyadı zorunludur.")
        @Size(max = 100, message = "Yönetici soyadı en fazla 100 karakter olabilir.")
        String yoneticiSoyad,
    @NotBlank(message = "E-posta zorunludur.")
        @Email(message = "Geçerli bir e-posta adresi girilmelidir.")
        @Size(max = 254, message = "E-posta en fazla 254 karakter olabilir.")
        String eposta,
    @NotBlank(message = "Parola zorunludur.")
        @Size(min = 8, max = 128, message = "Parola 8 ile 128 karakter arasında olmalıdır.")
        String sifre,
    @NotBlank(message = "Blok adı zorunludur.")
        @Size(max = 50, message = "Blok adı en fazla 50 karakter olabilir.")
        String blokAdi,
    @NotBlank(message = "Oda numarası zorunludur.")
        @Size(max = 20, message = "Oda numarası en fazla 20 karakter olabilir.")
        String odaNo,
    @NotBlank(message = "Çamaşırhane adı zorunludur.")
        @Size(max = 100, message = "Çamaşırhane adı en fazla 100 karakter olabilir.")
        String camasirhaneAdi) {

  private static final String TUR_MESAJI = "Tür YURT veya KURUM olmalıdır.";
  private static final String KAPASITE_MESAJI = "Kapasite pozitif bir tam sayı olmalıdır.";

  public KurumKayitIstegi {
    ad = kirp(ad);
    adres = kirp(adres);
    yoneticiAd = kirp(yoneticiAd);
    yoneticiSoyad = kirp(yoneticiSoyad);
    eposta = kirp(eposta);
    blokAdi = kirp(blokAdi);
    odaNo = kirp(odaNo);
    camasirhaneAdi = kirp(camasirhaneAdi);
  }

  private static String kirp(String metin) {
    return metin == null ? null : metin.strip();
  }

  /** Kaydın varsayılan metni parolayı da içerir ve günlüğe düşebilir. */
  @Override
  public String toString() {
    return "KurumKayitIstegi[tur=" + tur + ", ad=" + ad + "]";
  }
}
