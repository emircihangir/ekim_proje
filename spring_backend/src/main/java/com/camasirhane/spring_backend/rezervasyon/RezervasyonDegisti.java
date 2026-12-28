package com.camasirhane.spring_backend.rezervasyon;

/** Rezervasyon oluşturma veya iptal işlemi commit edildikten sonra yayımlanır. */
public record RezervasyonDegisti(long camasirhaneId, long makineId, long slotId, Islem islem) {
    public enum Islem {
        OLUSTURULDU,
        IPTAL_EDILDI
    }
}
