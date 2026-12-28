import 'dart:async';
import 'dart:convert';

import 'package:http/http.dart' as http;

import '../yapilandirma/uygulama_yapilandirmasi.dart';

/// Bir öğrenci oturumuna ait tek SSE bağlantısı. Ekranlar aynı akışı dinler.
class RezervasyonAkisi {
  final Uri adres;
  final String token;
  final int camasirhaneId;
  final void Function() oturumBitti;
  final _olaylar = StreamController<int?>.broadcast();
  http.Client? _istemci;
  StreamIterator<String>? _satirlar;
  Timer? _tekrar;
  int _bekleme = 1;

  RezervasyonAkisi({
    required this.adres,
    required this.token,
    required this.camasirhaneId,
    required this.oturumBitti,
  });

  /// null, bağlantı (yeniden) kurulduğunda tüm listeleri yeniler.
  Stream<int?> get degisiklikler => _olaylar.stream;

  void kapat() {
    if (_olaylar.isClosed) return;
    _tekrar?.cancel();
    // Web istemcisinde yanıt başlıkları geldikten sonra gövdeyi ayrıca iptal et.
    unawaited(_satirlar?.cancel());
    _istemci?.close();
    _olaylar.close();
  }

  Future<void> baslat() async {
    if (_olaylar.isClosed || _istemci != null) return;
    final istemci = http.Client();
    _istemci = istemci;
    try {
      final istek = http.Request('GET', adres)
        ..headers.addAll({
          'Accept': 'text/event-stream',
          'Authorization': 'Bearer $token',
        });
      // 15 saniye yalnızca ilk yanıt içindir. Sunucu 20 saniyede bir
      // canlılık yorumu gönderir. Sessizce kopan bağlantıyı da yenile.
      final cevap = await istemci
          .send(istek)
          .timeout(UygulamaYapilandirmasi.istekZamanAsimi);
      if (_olaylar.isClosed) return;
      if (cevap.statusCode == 401) {
        oturumBitti();
        return;
      }
      if (cevap.statusCode == 403) {
        kapat();
        return;
      }
      if (cevap.statusCode == 200) {
        final satirlar = cevap.stream
            .timeout(const Duration(seconds: 55))
            .transform(utf8.decoder)
            .transform(const LineSplitter());
        var olay = '';
        final veri = <String>[];
        final okuyucu = StreamIterator(satirlar);
        _satirlar = okuyucu;
        while (await okuyucu.moveNext()) {
          if (_olaylar.isClosed) return;
          final satir = okuyucu.current;
          if (satir.isEmpty) {
            _ilet(olay, veri.join('\n'));
            olay = '';
            veri.clear();
          } else if (satir.startsWith('event:')) {
            olay = satir.substring(6).trim();
          } else if (satir.startsWith('data:')) {
            veri.add(satir.substring(5).trimLeft());
          }
        }
      }
    } on Exception {
      // Geçici ağ hatasında aşağıdaki zamanlayıcı yeniden dener.
    } finally {
      _satirlar = null;
      istemci.close();
      _istemci = null;
      if (!_olaylar.isClosed) {
        _tekrar = Timer(Duration(seconds: _bekleme), baslat);
        _bekleme = (_bekleme * 2).clamp(1, 30);
      }
    }
  }

  void _ilet(String olay, String metin) {
    if (olay != 'hazir' && olay != 'rezervasyon-degisti') return;
    try {
      final veri = jsonDecode(metin);
      if (veri is! Map<String, dynamic> ||
          veri['camasirhaneId'] != camasirhaneId) {
        return;
      }
      if (olay == 'hazir') {
        _bekleme = 1;
        _olaylar.add(null);
      } else if (veri['makineId'] is int) {
        _olaylar.add(veri['makineId'] as int);
      }
    } on FormatException {
      // Tek bir bozuk ileti, ardından gelen geçerli olayları engellemesin.
    }
  }
}
