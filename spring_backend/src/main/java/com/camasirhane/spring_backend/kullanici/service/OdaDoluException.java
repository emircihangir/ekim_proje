package com.camasirhane.spring_backend.kullanici.service;

/** Davetteki odada boş yer yok. */
public class OdaDoluException extends RuntimeException {

  public static final String KOD = "ODA_DOLU";

  OdaDoluException() {
    super(KOD);
  }
}
