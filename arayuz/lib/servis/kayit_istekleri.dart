part of 'api_istemcisi.dart';

typedef DavetHedefi = ({int id, String etiket});
typedef DavetHedefleri = ({
  List<DavetHedefi> odalar,
  List<DavetHedefi> camasirhaneler,
});
typedef Davet = ({String kod, DateTime sonKullanim});

extension KayitIstekleri on ApiIstemcisi {
  Future<void> davetleKaydet({
    required bool ogrenci,
    required String ad,
    required String soyad,
    required String eposta,
    required String sifre,
    required String davetKodu,
  }) async {
    await _kayitGonder(ogrenci ? '/api/ogrenciler' : '/api/gorevliler', {
      'ad': ad,
      'soyad': soyad,
      'eposta': eposta,
      'sifre': sifre,
      'davetKodu': davetKodu,
    });
  }

  Future<void> kurumKaydet(Map<String, Object> alanlar) async {
    await _kayitGonder('/api/kurumlar', alanlar);
  }

  Future<Map<String, dynamic>> _kayitGonder(
    String yol,
    Map<String, Object> alanlar, {
    bool yonetici = false,
  }) async {
    final cevap = await _istekGonder(
      () => _http.post(
        _uri(yol),
        headers: _basliklar(oturumZorunlu: yonetici, jsonGonder: true),
        body: jsonEncode(alanlar),
      ),
    );
    if (cevap.statusCode == 201) return _jsonNesneOku(cevap);
    if (cevap.statusCode == 400 || cevap.statusCode == 409) {
      final hata = _jsonNesneOku(cevap);
      final kod = hata['kod'] as String?;
      final mesaj = switch (kod) {
        _ when hata['mesaj'] == 'Davet kodu geçersiz veya süresi dolmuş.' => 'Davet kodunu ve seçtiğiniz rolü kontrol edin. Kod kullanılmış veya süresi dolmuş olabilir.',
        'EPOSTA_KAYITLI' => 'Bu e-posta zaten kayıtlı. Giriş yapabilirsiniz.',
        'ODA_DOLU' =>
          'Odada boş yer yok. Yöneticinizden başka bir oda için davet isteyin.',
        _ =>
          hata['mesaj'] as String? ?? 'Bilgileri kontrol edip tekrar deneyin.',
      };
      throw ApiHatasi(mesaj: mesaj, durumKodu: cevap.statusCode, kod: kod);
    }
    _oturumVeyaGenelHataFirlat(
      cevap,
      varsayilanMesaj: cevap.statusCode == 403
          ? 'Bu oda veya çamaşırhane için davet oluşturamazsınız.'
          : 'İşlem tamamlanamadı. Tekrar deneyin.',
    );
  }

  Future<DavetHedefleri> davetHedefleriniGetir() async {
    final cevap = await _istekGonder(
      () => _http.get(
        _uri('/api/davetler/hedefler'),
        headers: _basliklar(oturumZorunlu: true),
      ),
    );
    if (cevap.statusCode != 200) {
      _oturumVeyaGenelHataFirlat(
        cevap,
        varsayilanMesaj: 'Davet seçenekleri yüklenemedi.',
      );
    }
    final veri = _jsonNesneOku(cevap);
    List<DavetHedefi> oku(String alan, String ad) => [
      for (final kayit in veri[alan] as List)
        (id: kayit['id'] as int, etiket: '${kayit['blokAdi']} · ${kayit[ad]}'),
    ];
    return (
      odalar: oku('odalar', 'odaNo'),
      camasirhaneler: oku('camasirhaneler', 'ad'),
    );
  }

  Future<Davet> davetOlustur({
    required bool ogrenci,
    required int hedefId,
  }) async {
    final veri = await _kayitGonder('/api/davetler', {
      'rol': ogrenci ? 'OGRENCI' : 'GOREVLI',
      if (ogrenci) 'odaId': hedefId else 'camasirhaneId': hedefId,
    }, yonetici: true);
    final son = DateTime.tryParse(veri['sonKullanim'] as String? ?? '');
    if (son == null || veri['kod'] is! String) {
      throw const ApiHatasi(mesaj: 'Davet yanıtı okunamadı.');
    }
    return (kod: veri['kod'] as String, sonKullanim: son.toLocal());
  }
}
