/// API sorguları ve kullanıcı arayüzü için yerel tarih/saat biçimleyicileri.
class TarihBicimleyici {
  TarihBicimleyici._();

  static String _ikiHane(int deger) => deger.toString().padLeft(2, '0');

  /// `GET /api/makineler/{id}/slotlar?tarih=YYYY-MM-DD` için tarih biçimi.
  static String apiTarihi(DateTime tarih) {
    return '${tarih.year}-${_ikiHane(tarih.month)}-${_ikiHane(tarih.day)}';
  }

  /// Ekranda okunabilir gün biçimi (`GG.AA.YYYY`).
  static String ekranTarihi(DateTime tarih) {
    final yerel = tarih.toLocal();
    return '${_ikiHane(yerel.day)}.${_ikiHane(yerel.month)}.${yerel.year}';
  }

  /// Bugün / Yarın etiketi eklenmiş gün biçimi.
  static String etiketliTarih(DateTime tarih, {DateTime? referansZamani}) {
    final bugun = gunBaslangici(referansZamani ?? DateTime.now());
    final secili = gunBaslangici(tarih);
    final fark = DateTime.utc(
      secili.year,
      secili.month,
      secili.day,
    ).difference(DateTime.utc(bugun.year, bugun.month, bugun.day)).inDays;
    final metin = ekranTarihi(secili);
    if (fark == 0) {
      return '$metin (Bugün)';
    }
    if (fark == 1) {
      return '$metin (Yarın)';
    }
    return metin;
  }

  /// Yerel saat (`SS:dd`).
  static String saat(DateTime zaman) {
    final yerel = zaman.toLocal();
    return '${_ikiHane(yerel.hour)}:${_ikiHane(yerel.minute)}';
  }

  /// Yerel saat aralığı (`SS:dd–SS:dd`).
  static String saatAraligi(DateTime baslangic, DateTime bitis) {
    return '${saat(baslangic)}–${saat(bitis)}';
  }

  /// Bugün / Yarın etiketli yerel tarih ve saat aralığı (`GG.AA.YYYY (Yarın) • SS:dd–SS:dd`).
  static String etiketliTarihSaatAraligi(
    DateTime baslangic,
    DateTime bitis, {
    DateTime? referansZamani,
  }) {
    final gun = etiketliTarih(baslangic, referansZamani: referansZamani);
    return '$gun • ${saatAraligi(baslangic, bitis)}';
  }

  /// Yerel tarih ve saat aralığı (`GG.AA.YYYY • SS:dd–SS:dd`).
  static String tarihSaatAraligi(DateTime baslangic, DateTime bitis) {
    return '${ekranTarihi(baslangic)} • ${saatAraligi(baslangic, bitis)}';
  }

  /// Yerel tarih ve saat (`GG.AA.YYYY • SS:dd`).
  static String tarihSaat(DateTime zaman) {
    final yerel = zaman.toLocal();
    return '${ekranTarihi(yerel)} • ${saat(yerel)}';
  }

  /// Tarihin saat bilgisini sıfırlar.
  static DateTime gunBaslangici(DateTime tarih) {
    final yerel = tarih.toLocal();
    return DateTime(yerel.year, yerel.month, yerel.day);
  }

  /// Demo verisiyle uyumlu varsayılan tarih: yarın.
  static DateTime yarin() {
    final simdi = DateTime.now();
    return DateTime(simdi.year, simdi.month, simdi.day + 1);
  }
}
