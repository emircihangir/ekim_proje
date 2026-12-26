package com.camasirhane.spring_backend.makine;

public interface MakineDurumIslemleri {
    void arizaAc(long makineId, Long degistirenId);
    void bakimKapat(long makineId, Long degistirenId);
}
