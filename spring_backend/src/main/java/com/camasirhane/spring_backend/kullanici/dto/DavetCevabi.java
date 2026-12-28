package com.camasirhane.spring_backend.kullanici.dto;

import java.time.OffsetDateTime;

public record DavetCevabi(String kod, OffsetDateTime sonKullanim) {

  /** Kaydın varsayılan metni davet kodunu da içerir ve günlüğe düşebilir. */
  @Override
  public String toString() {
    return "DavetCevabi[sonKullanim=" + sonKullanim + "]";
  }
}
