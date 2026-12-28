package com.camasirhane.spring_backend.kullanici.dto;

import java.util.List;

public record DavetHedefleriCevabi(List<Oda> odalar, List<Camasirhane> camasirhaneler) {

  public record Oda(long id, String blokAdi, String odaNo) {}

  public record Camasirhane(long id, String blokAdi, String ad) {}
}
