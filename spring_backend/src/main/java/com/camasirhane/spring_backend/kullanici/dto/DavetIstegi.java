package com.camasirhane.spring_backend.kullanici.dto;

import java.math.BigDecimal;

/**
 * Role göre hangi hedefin zorunlu olduğunu servis denetler.
 *
 * @param odaId {@code Long} olsaydı 2.5 gibi bir değer sessizce 2'ye yuvarlanırdı.
 * @param camasirhaneId {@code odaId} ile aynı nedenle {@code BigDecimal} türündedir.
 */
public record DavetIstegi(String rol, BigDecimal odaId, BigDecimal camasirhaneId) {}
