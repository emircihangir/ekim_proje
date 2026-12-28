package com.camasirhane.spring_backend.kullanici;

import java.util.Arrays;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * @param camasirhaneId görevlinin atandığı, öğrencinin bloğundaki çamaşırhane; yöneticide {@code null}
 * @param yurtId yöneticinin kurumu, diğer rollerde {@code null}
 */
public record OturumKimligi(long kullaniciId, KullaniciRolu rol, Long camasirhaneId, Long yurtId) {

    public void rolDogrula(KullaniciRolu... izinliRoller) {
        if (!Arrays.asList(izinliRoller).contains(rol)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    /**
     * Görevliyi atandığı çamaşırhaneyle, yöneticiyi kendi kurumuyla sınırlar.
     * Başka çamaşırhane veya kurumda ve öğrenci oturumunda HTTP 403 üretir.
     *
     * @param hedefYurtId hedef çamaşırhanenin bağlı olduğu kurum
     */
    public void camasirhaneYetkisiDogrula(long hedefCamasirhaneId, long hedefYurtId) {
        boolean yetkili = switch (rol) {
            case GOREVLI -> camasirhaneId != null && camasirhaneId == hedefCamasirhaneId;
            case YONETICI -> yurtId != null && yurtId == hedefYurtId;
            case OGRENCI -> false;
        };
        if (!yetkili) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }
}
