package com.camasirhane.spring_backend.rezervasyon.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OlusturmaIstegi(@NotNull @Positive Long slotId) {}
