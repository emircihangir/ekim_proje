package com.camasirhane.spring_backend.bildirim.service;

import com.camasirhane.spring_backend.kuyruk.SiraGeldi;

/** {@link SiraGeldi} olayını dinleyen Observer arayüzü. */
public interface SiraGeldiGozlemcisi {

    void siraGeldi(SiraGeldi olay);
}
