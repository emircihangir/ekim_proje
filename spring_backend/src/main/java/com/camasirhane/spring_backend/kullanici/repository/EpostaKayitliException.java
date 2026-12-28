package com.camasirhane.spring_backend.kullanici.repository;

/** E-posta, harf büyüklüğüne bakılmaksızın başka bir hesapta kayıtlı. */
public class EpostaKayitliException extends RuntimeException {

  public static final String KOD = "EPOSTA_KAYITLI";

  EpostaKayitliException(Throwable neden) {
    super(KOD, neden);
  }
}
