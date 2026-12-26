package com.camasirhane.spring_backend.kuyruk.dto;

import com.camasirhane.spring_backend.kuyruk.entity.BeklemeKaydi;

/** API'nin döndürdüğü kuyruk kaydı. Alanlar {@code arayuz/api/kuyruk_bildirim.md} ile aynıdır. */
public record BeklemeKaydiCevabi(long id, long slotId, String durum) {

    public static BeklemeKaydiCevabi from(BeklemeKaydi kayit) {
        return new BeklemeKaydiCevabi(kayit.getId(), kayit.getSlotId(), kayit.getDurum().name());
    }
}
