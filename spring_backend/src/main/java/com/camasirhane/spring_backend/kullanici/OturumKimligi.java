package com.camasirhane.spring_backend.kullanici;

import java.util.Arrays;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** @param yurtId yöneticinin kurumu, diğer rollerde {@code null} */
public record OturumKimligi(long kullaniciId, KullaniciRolu rol, Long camasirhaneId, Long yurtId) {

    public void rolDogrula(KullaniciRolu... izinliRoller) {
        if (!Arrays.asList(izinliRoller).contains(rol)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }
}
