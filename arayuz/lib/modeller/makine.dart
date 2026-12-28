import '../ortak/tarih_bicimleyici.dart';

class MakineRezervasyonu {
  final int slotId;
  final DateTime baslangic;
  final DateTime bitis;

  const MakineRezervasyonu({
    required this.slotId,
    required this.baslangic,
    required this.bitis,
  });

  /// Başlangıç dahil, bitiş hariç aralıkta rezervasyonun şu an geçerli olup olmadığını döner.
  bool suAnGecerliMi(DateTime referansZamani) {
    return !referansZamani.isBefore(baslangic) &&
        referansZamani.isBefore(bitis);
  }

  /// Rezervasyonun referans zamanından sonra başlayıp başlamadığını döner.
  bool gelecekteMi(DateTime referansZamani) {
    return baslangic.isAfter(referansZamani);
  }

  factory MakineRezervasyonu.fromJson(Map<String, dynamic> json) {
    return MakineRezervasyonu(
      slotId: (json['slotId'] as num).toInt(),
      baslangic: DateTime.parse(json['baslangic'] as String).toLocal(),
      bitis: DateTime.parse(json['bitis'] as String).toLocal(),
    );
  }
}

enum MakineGorunumDurumu { bos, suAnRezerve, calisiyor, arizali, diger }

/// Tek bir referans zamanına göre makinenin kart etiketi ve boş sayacı sonucu.
class MakineDurumOzeti {
  final MakineGorunumDurumu gorunumDurumu;
  final String durumEtiketi;
  final MakineRezervasyonu? suAnkiRezervasyon;
  final MakineRezervasyonu? sonrakiRezervasyon;
  final bool suAnBosMu;

  const MakineDurumOzeti({
    required this.gorunumDurumu,
    required this.durumEtiketi,
    this.suAnkiRezervasyon,
    this.sonrakiRezervasyon,
    required this.suAnBosMu,
  });

  bool get suAnRezerveMi => gorunumDurumu == MakineGorunumDurumu.suAnRezerve;
}

/// Makine listesindeki tüm kart etiketleri ve boş makine sayacı için ortak hesaplama.
class MakineListesiOzeti {
  final DateTime referansZamani;
  final Map<int, MakineDurumOzeti> ozetler;
  final int bosMakineSayisi;
  final int toplamMakineSayisi;
  final DateTime? sonrakiSinirZamani;

  const MakineListesiOzeti._({
    required this.referansZamani,
    required this.ozetler,
    required this.bosMakineSayisi,
    required this.toplamMakineSayisi,
    required this.sonrakiSinirZamani,
  });

  factory MakineListesiOzeti.bos([DateTime? referansZamani]) {
    return MakineListesiOzeti._(
      referansZamani: (referansZamani ?? DateTime.now()).toLocal(),
      ozetler: const {},
      bosMakineSayisi: 0,
      toplamMakineSayisi: 0,
      sonrakiSinirZamani: null,
    );
  }

  /// Tüm makineler için tek bir referans zamanla kart etiketlerini, boş sayacını
  /// ve en yakın saat sınırını hesaplar.
  factory MakineListesiOzeti.hesapla(
    List<Makine> makineler, {
    DateTime? referansZamani,
  }) {
    final referans = (referansZamani ?? DateTime.now()).toLocal();
    final ozetler = <int, MakineDurumOzeti>{};
    var bosSayisi = 0;
    DateTime? enYakinSinir;

    for (final makine in makineler) {
      final ozet = makine.durumOzeti(referans);
      ozetler[makine.id] = ozet;
      if (ozet.suAnBosMu) {
        bosSayisi++;
      }

      final sinir = makine.sonrakiSinirZamani(referans);
      if (sinir != null &&
          (enYakinSinir == null || sinir.isBefore(enYakinSinir))) {
        enYakinSinir = sinir;
      }
    }

    return MakineListesiOzeti._(
      referansZamani: referans,
      ozetler: Map.unmodifiable(ozetler),
      bosMakineSayisi: bosSayisi,
      toplamMakineSayisi: makineler.length,
      sonrakiSinirZamani: enYakinSinir,
    );
  }

  MakineDurumOzeti ozetGetir(Makine makine) {
    return ozetler[makine.id] ?? makine.durumOzeti(referansZamani);
  }
}

class Makine {
  final int id;
  final String ad;
  final String tur;
  final String durum;
  final List<MakineRezervasyonu> rezervasyonlar;

  const Makine({
    required this.id,
    required this.ad,
    required this.tur,
    required this.durum,
    this.rezervasyonlar = const [],
  });

  bool get arizaliMi => durum == 'ARIZALI';

  String get turEtiketi {
    switch (tur) {
      case 'CAMASIR':
        return 'Çamaşır Makinesi';
      case 'KURUTMA':
        return 'Kurutma Makinesi';
      default:
        return tur;
    }
  }

  String get durumEtiketi {
    switch (durum) {
      case 'BOS':
        return 'Boş';
      case 'CALISIYOR':
        return 'Çalışıyor';
      case 'ARIZALI':
        return 'Arızalı';
      default:
        return durum;
    }
  }

  /// Verilen referans zamanına göre makinenin ekrandaki durumunu ve rezervasyon
  /// özetini hesaplar.
  MakineDurumOzeti durumOzeti(DateTime referansZamani) {
    final referans = referansZamani.toLocal();

    if (durum == 'ARIZALI') {
      return const MakineDurumOzeti(
        gorunumDurumu: MakineGorunumDurumu.arizali,
        durumEtiketi: 'Arızalı',
        suAnBosMu: false,
      );
    }

    if (durum == 'CALISIYOR') {
      return const MakineDurumOzeti(
        gorunumDurumu: MakineGorunumDurumu.calisiyor,
        durumEtiketi: 'Çalışıyor',
        suAnBosMu: false,
      );
    }

    if (durum != 'BOS') {
      return MakineDurumOzeti(
        gorunumDurumu: MakineGorunumDurumu.diger,
        durumEtiketi: durumEtiketi,
        suAnBosMu: false,
      );
    }

    MakineRezervasyonu? suAnki;
    MakineRezervasyonu? sonraki;

    for (final rezervasyon in rezervasyonlar) {
      if (rezervasyon.suAnGecerliMi(referans)) {
        if (suAnki == null || rezervasyon.baslangic.isBefore(suAnki.baslangic)) {
          suAnki = rezervasyon;
        }
      } else if (rezervasyon.gelecekteMi(referans)) {
        if (sonraki == null ||
            rezervasyon.baslangic.isBefore(sonraki.baslangic)) {
          sonraki = rezervasyon;
        }
      }
    }

    if (suAnki != null) {
      return MakineDurumOzeti(
        gorunumDurumu: MakineGorunumDurumu.suAnRezerve,
        durumEtiketi:
            'Şu an rezerve · Bitiş ${TarihBicimleyici.saat(suAnki.bitis)}',
        suAnkiRezervasyon: suAnki,
        sonrakiRezervasyon: sonraki,
        suAnBosMu: false,
      );
    }

    return MakineDurumOzeti(
      gorunumDurumu: MakineGorunumDurumu.bos,
      durumEtiketi: 'Boş',
      sonrakiRezervasyon: sonraki,
      suAnBosMu: true,
    );
  }

  /// Makinenin rezervasyon durumunun değişeceği en yakın başlangıç veya bitiş zamanını döner.
  DateTime? sonrakiSinirZamani(DateTime referansZamani) {
    if (durum != 'BOS') {
      return null;
    }

    final referans = referansZamani.toLocal();
    DateTime? enYakin;

    for (final rezervasyon in rezervasyonlar) {
      if (rezervasyon.baslangic.isAfter(referans) &&
          (enYakin == null || rezervasyon.baslangic.isBefore(enYakin))) {
        enYakin = rezervasyon.baslangic;
      }
      if (rezervasyon.bitis.isAfter(referans) &&
          (enYakin == null || rezervasyon.bitis.isBefore(enYakin))) {
        enYakin = rezervasyon.bitis;
      }
    }

    return enYakin;
  }

  factory Makine.fromJson(Map<String, dynamic> json) {
    final hamRezervasyonlar = json['rezervasyonlar'] as List<dynamic>? ?? const [];
    final rezervasyonlar = hamRezervasyonlar
        .map(
          (item) => MakineRezervasyonu.fromJson(item as Map<String, dynamic>),
        )
        .toList(growable: false);

    return Makine(
      id: (json['id'] as num).toInt(),
      ad: json['ad'] as String,
      tur: json['tur'] as String,
      durum: json['durum'] as String,
      rezervasyonlar: List.unmodifiable(rezervasyonlar),
    );
  }
}
