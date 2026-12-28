package com.camasirhane.spring_backend.kullanici.service;

/** İstek bir iş kuralına uymuyor. Mesaj istemciye döner; davet kodu veya parola içeremez. */
public class GecersizIstekException extends RuntimeException {

  GecersizIstekException(String mesaj) {
    super(mesaj);
  }
}
