package com.camasirhane.spring_backend.kullanici.service;

import com.camasirhane.spring_backend.kullanici.KullaniciRolu;
import com.camasirhane.spring_backend.kullanici.repository.DavetRepository;
import com.camasirhane.spring_backend.kullanici.repository.DavetRepository.DavetKaydi;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Öğrenci ve görevli kaydının ortak davet adımları. Kayıt servisi kendi {@code @Transactional}
 * metodunda önce {@link #kilitleVeDogrula}, hesabı açtıktan sonra {@link #tuket} çağırır. Arada hata
 * olursa işlem geri alınır ve davet kullanılabilir kalır.
 *
 * <p>Transaction yoksa metotlar {@code IllegalTransactionStateException} fırlatır; kilit ancak
 * hesabın açıldığı işlemin sonuna kadar tutulursa işe yarar.
 */
@Service
@Transactional(propagation = Propagation.MANDATORY)
public class DavetKullanimService {

  private final DavetRepository davetler;

  public DavetKullanimService(DavetRepository davetler) {
    this.davetler = davetler;
  }

  /**
   * @param davetKodu kullanıcının yazdığı kod; boşluk, tire ve harf büyüklüğü önemsizdir
   * @param beklenenRol açılacak hesabın rolü
   * @throws GecersizIstekException kod bulunamazsa, süresi dolmuşsa, kullanılmışsa veya başka role
   *     aitse; hepsinde mesaj aynıdır
   */
  public DavetKaydi kilitleVeDogrula(String davetKodu, KullaniciRolu beklenenRol) {
    return davetler
        .kilitle(DavetKodu.ozetle(davetKodu))
        .filter(davet -> davet.rol() == beklenenRol)
        .filter(davet -> !davet.suresiDolmus())
        .filter(davet -> !davet.kullanilmis())
        .orElseThrow(
            () -> new GecersizIstekException("Davet kodu geçersiz veya süresi dolmuş."));
  }

  /** Yalnızca aynı transaction içinde {@link #kilitleVeDogrula} ile alınan davet için çağrılır. */
  public void tuket(DavetKaydi davet) {
    if (!davetler.tuket(davet.id())) {
      throw new IllegalStateException("Davet zaten tüketilmiş. Davet ID = " + davet.id());
    }
  }
}
