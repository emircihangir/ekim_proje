package com.camasirhane.spring_backend.kullanici;

public interface OturumSorgusu extends OgrenciOturumu {
  OturumKimligi kimlikGetir(String authorization);
}
