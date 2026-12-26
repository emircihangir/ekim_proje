package com.camasirhane.spring_backend.ariza.dto;

import jakarta.validation.constraints.NotBlank;

public record BakimIstegi(@NotBlank String aciklama) {
}
