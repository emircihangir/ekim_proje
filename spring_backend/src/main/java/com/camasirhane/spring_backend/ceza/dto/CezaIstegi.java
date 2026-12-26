package com.camasirhane.spring_backend.ceza.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CezaIstegi(
        @NotNull Long kullaniciId,
        @NotNull Long cezaTuruId,
        @NotBlank String aciklama) {
}
