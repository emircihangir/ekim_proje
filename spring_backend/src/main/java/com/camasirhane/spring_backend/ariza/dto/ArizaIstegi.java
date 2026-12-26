package com.camasirhane.spring_backend.ariza.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ArizaIstegi(@NotNull @Positive Long makineId, @NotBlank String aciklama) {
}
