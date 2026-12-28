import 'dart:async';

import 'package:material_ui/material_ui.dart';

import '../modeller/makine.dart';
import '../ogrenci/ogrenci_sekmesi.dart';
import '../ortak/arayuz_parcalari.dart';
import '../ortak/durum_gorunumleri.dart';
import '../ortak/tarih_bicimleyici.dart';
import '../ortak/uygulama_temasi.dart';
import '../ortak/yenileme_sirasi.dart';
import '../oturum/giris_ekrani.dart';
import '../rapor/yonetici_raporu_ekrani.dart';
import '../rezervasyon/bos_saatler.dart';
import '../servis/api_hatasi.dart';
import '../servis/api_istemcisi.dart';

export '../modeller/makine.dart';

class MakineListesiEkrani extends StatefulWidget {
  final ApiIstemcisi api;
  final ValueChanged<OgrenciSekmesi>? onSekmeSec;
  final bool sekmeEtkin;

  const MakineListesiEkrani({
    super.key,
    required this.api,
    this.onSekmeSec,
    this.sekmeEtkin = true,
  });

  @override
  State<MakineListesiEkrani> createState() => _MakineListesiEkraniState();
}

class _MakineListesiEkraniState extends State<MakineListesiEkrani> {
  static const _sinirGecikmePayi = Duration(milliseconds: 200);

  List<Makine> _makineler = const [];
  MakineListesiOzeti _durumOzeti = MakineListesiOzeti.bos();
  Timer? _sinirZamanlayici;
  StreamSubscription<int?>? _abonelik;
  Timer? _akisZamanlayici;
  bool _yukleniyor = true;
  int? _arizaBildirilenMakineId;
  String? _hataMesaji;
  bool _baglantiHatasiMi = false;
  final _yenileme = YenilemeSirasi();

  @override
  void didUpdateWidget(covariant MakineListesiEkrani oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (!oldWidget.sekmeEtkin && widget.sekmeEtkin) {
      _donusteYenile();
    }
  }

  void _donusteYenile() {
    WidgetsBinding.instance.addPostFrameCallback((_) {
      if (mounted &&
          widget.sekmeEtkin &&
          widget.api.girisYapildiMi &&
          ModalRoute.of(context)?.isCurrent == true) {
        _makineleriYukle();
      }
    });
  }

  @override
  void initState() {
    super.initState();
    _abonelik = widget.api.rezervasyonDegisiklikleri?.listen((_) {
      // Sekme gizliyse dönüşte yapılan okuma değişiklikleri de kapsar.
      if (!widget.sekmeEtkin) return;
      _akisZamanlayici ??= Timer(const Duration(milliseconds: 180), () {
        _akisZamanlayici = null;
        if (mounted && widget.sekmeEtkin && widget.api.girisYapildiMi) {
          _makineleriYukle();
        }
      });
    });
    WidgetsBinding.instance.addPostFrameCallback((_) {
      if (mounted) {
        _makineleriYukle();
      }
    });
  }

  @override
  void dispose() {
    _abonelik?.cancel();
    _akisZamanlayici?.cancel();
    _sinirZamanlayici?.cancel();
    super.dispose();
  }

  void _durumOzetiniGuncelle({
    List<Makine>? makineler,
    DateTime? referansZamani,
  }) {
    final guncelMakineler = makineler ?? _makineler;
    _makineler = guncelMakineler;
    _durumOzeti = MakineListesiOzeti.hesapla(
      guncelMakineler,
      referansZamani: referansZamani,
    );
    _sinirZamanlayicisiniPlanla();
  }

  void _sinirZamanlayicisiniPlanla() {
    _sinirZamanlayici?.cancel();
    _sinirZamanlayici = null;

    final sonrakiSinir = _durumOzeti.sonrakiSinirZamani;
    if (sonrakiSinir == null || !mounted) {
      return;
    }

    final kalan = sonrakiSinir.difference(DateTime.now());
    final bekleme = kalan.isNegative
        ? _sinirGecikmePayi
        : kalan + _sinirGecikmePayi;

    _sinirZamanlayici = Timer(bekleme, () {
      if (!mounted) {
        return;
      }
      setState(() {
        _durumOzetiniGuncelle();
      });
    });
  }

  Future<void> _makineleriYukle() {
    final oturum = widget.api.oturum;
    return _yenileme.yenile(() async {
      if (mounted && widget.api.oturum == oturum) await _makineleriGetir();
    });
  }

  Future<void> _makineleriGetir() async {
    if (!mounted) return;
    _akisZamanlayici?.cancel();
    _akisZamanlayici = null;
    final oturum = widget.api.oturum;
    if (oturum == null) {
      _girisEkraninaDon(
        'Oturum bilgisi bulunamadı. Lütfen tekrar giriş yapın.',
      );
      return;
    }

    final camasirhaneId = oturum.camasirhaneId;
    if (camasirhaneId == null) {
      setState(() {
        _durumOzetiniGuncelle(makineler: const []);
        _yukleniyor = false;
        _hataMesaji = null;
        _baglantiHatasiMi = false;
      });
      return;
    }

    setState(() {
      _yukleniyor = _makineler.isEmpty;
      _hataMesaji = null;
      _baglantiHatasiMi = false;
    });

    try {
      final liste = await widget.api.makineleriGetir(camasirhaneId);
      if (!mounted || widget.api.oturum != oturum || _yenileme.bekliyor) {
        return;
      }
      setState(() {
        _durumOzetiniGuncelle(makineler: liste);
        _yukleniyor = false;
      });
    } on ApiHatasi catch (hata) {
      if (!mounted) {
        return;
      }
      if (hata.oturumSuresiDolduMu) {
        _girisEkraninaDon(hata.mesaj);
        return;
      }
      setState(() {
        _yukleniyor = false;
        _hataMesaji = hata.mesaj;
        _baglantiHatasiMi = hata.baglantiHatasiMi;
      });
    }
  }

  Future<void> _arizaBildir(Makine makine) async {
    if (_arizaBildirilenMakineId != null) {
      return;
    }

    final aciklama = await showDialog<String>(
      context: context,
      builder: (_) => _ArizaBildirDialog(makine: makine),
    );

    if (aciklama == null || aciklama.trim().isEmpty || !mounted) {
      return;
    }

    setState(() {
      _arizaBildirilenMakineId = makine.id;
    });

    try {
      await widget.api.arizaBildir(makineId: makine.id, aciklama: aciklama);
      if (!mounted) {
        return;
      }
      setState(() {
        _arizaBildirilenMakineId = null;
      });
      ScaffoldMessenger.of(context)
        ..hideCurrentSnackBar()
        ..showSnackBar(
          SnackBar(content: Text('${makine.ad} için arıza bildirildi.')),
        );
      await _makineleriYukle();
    } on ApiHatasi catch (hata) {
      if (!mounted) {
        return;
      }
      if (hata.oturumSuresiDolduMu) {
        _girisEkraninaDon(hata.mesaj);
        return;
      }
      setState(() {
        _arizaBildirilenMakineId = null;
      });
      ScaffoldMessenger.of(context)
        ..hideCurrentSnackBar()
        ..showSnackBar(SnackBar(content: Text(hata.mesaj)));
    }
  }

  void _cikisYap() {
    widget.api.cikisYap();
    _girisEkraninaDon();
  }

  void _girisEkraninaDon([String? uyari]) {
    if (!mounted) {
      return;
    }
    Navigator.pushAndRemoveUntil(
      context,
      MaterialPageRoute(
        builder: (_) => GirisEkrani(api: widget.api, baslangicUyarisi: uyari),
      ),
      (_) => false,
    );
  }

  Color _durumRengi(BuildContext context, MakineGorunumDurumu gorunumDurumu) {
    final renkler = Theme.of(context).colorScheme;
    return switch (gorunumDurumu) {
      MakineGorunumDurumu.bos => renkler.primary,
      MakineGorunumDurumu.suAnRezerve => uyariRengi,
      MakineGorunumDurumu.calisiyor => uyariRengi,
      MakineGorunumDurumu.arizali => renkler.error,
      MakineGorunumDurumu.diger => renkler.onSurfaceVariant,
    };
  }

  void _sayfayiAc(Widget ekran) {
    Navigator.push(context, MaterialPageRoute(builder: (_) => ekran));
  }

  Widget _musaitlikPaneli(BuildContext context, MakineListesiOzeti durumOzeti) {
    final tema = Theme.of(context);
    final bosMakineSayisi = durumOzeti.bosMakineSayisi;
    final toplamMakineSayisi = durumOzeti.toplamMakineSayisi;

    return ClipRRect(
      borderRadius: BorderRadius.circular(18),
      child: ColoredBox(
        color: koyuYesilRenk,
        child: Stack(
          children: [
            const Positioned(
              width: 195,
              top: -46,
              bottom: -78,
              right: -18,
              child: ExcludeSemantics(
                child: CustomPaint(painter: TamburDeseni()),
              ),
            ),
            Padding(
              padding: const EdgeInsets.all(18),
              child: Row(
                children: [
                  const IslemIkonu(
                    Icons.check_circle_outline_rounded,
                    renk: Color(0xFFDDF5DF),
                    zemin: Color(0xFF295448),
                  ),
                  const SizedBox(width: 12),
                  Expanded(
                    child: Text(
                      'Boş makine',
                      style: tema.textTheme.titleMedium?.copyWith(
                        color: const Color(0xFFF2FBF2),
                      ),
                    ),
                  ),
                  const SizedBox(width: 12),
                  Text(
                    '$bosMakineSayisi / $toplamMakineSayisi',
                    semanticsLabel:
                        '$toplamMakineSayisi makineden $bosMakineSayisi tanesi boş',
                    style: tema.textTheme.headlineSmall?.copyWith(
                      color: const Color(0xFFF2FBF2),
                    ),
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _rezervasyonBilgisiSatiri(
    BuildContext context,
    MakineRezervasyonu rezervasyon, {
    required DateTime referansZamani,
    required bool suAnRezerveMi,
  }) {
    final tema = Theme.of(context);
    final onEk = suAnRezerveMi ? 'Sonraki rezervasyon' : 'Yaklaşan rezervasyon';
    final zamanMetni = TarihBicimleyici.etiketliTarihSaatAraligi(
      rezervasyon.baslangic,
      rezervasyon.bitis,
      referansZamani: referansZamani,
    );

    return Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Padding(
          padding: const EdgeInsets.only(top: 2),
          child: Icon(
            Icons.schedule_rounded,
            size: 15,
            color: tema.colorScheme.onSurfaceVariant,
          ),
        ),
        const SizedBox(width: 6),
        Expanded(
          child: Text(
            '$onEk: $zamanMetni',
            style: tema.textTheme.bodySmall?.copyWith(
              color: tema.colorScheme.onSurfaceVariant,
              fontWeight: FontWeight.w600,
            ),
          ),
        ),
      ],
    );
  }

  Widget _makineKarti(
    BuildContext context,
    Makine makine,
    MakineDurumOzeti ozet,
    DateTime referansZamani,
  ) {
    final tema = Theme.of(context);
    final arizaGonderiliyor = _arizaBildirilenMakineId == makine.id;
    final ogrenci = widget.api.oturum?.ogrenciMi ?? false;

    Future<void> bosSaatleriAc() async {
      await Navigator.push<void>(
        context,
        MaterialPageRoute(
          builder: (_) => BosSaatlerEkrani(
            api: widget.api,
            makine: makine,
            onSekmeSec: widget.onSekmeSec,
          ),
        ),
      );
      if (mounted) _donusteYenile();
    }

    return Card(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          InkWell(
            onTap: ogrenci ? bosSaatleriAc : null,
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Row(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  IslemIkonu(
                    makine.tur == 'KURUTMA'
                        ? Icons.air_rounded
                        : Icons.local_laundry_service_outlined,
                    boyut: 48,
                  ),
                  const SizedBox(width: 12),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(makine.ad, style: tema.textTheme.titleMedium),
                        const SizedBox(height: 3),
                        Text(
                          '${makine.turEtiketi} · #${makine.id}',
                          style: tema.textTheme.bodySmall?.copyWith(
                            color: tema.colorScheme.onSurfaceVariant,
                          ),
                        ),
                        const SizedBox(height: 10),
                        DurumEtiketi(
                          ozet.durumEtiketi,
                          renk: _durumRengi(context, ozet.gorunumDurumu),
                        ),
                        if (ozet.sonrakiRezervasyon
                            case final rezervasyon?) ...[
                          const SizedBox(height: 8),
                          _rezervasyonBilgisiSatiri(
                            context,
                            rezervasyon,
                            referansZamani: referansZamani,
                            suAnRezerveMi: ozet.suAnRezerveMi,
                          ),
                        ],
                      ],
                    ),
                  ),
                ],
              ),
            ),
          ),
          if (ogrenci) ...[
            const Divider(),
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 6, vertical: 2),
              child: Wrap(
                alignment: WrapAlignment.spaceBetween,
                children: [
                  TextButton.icon(
                    onPressed: bosSaatleriAc,
                    icon: const Icon(Icons.arrow_forward_rounded, size: 17),
                    iconAlignment: IconAlignment.end,
                    label: const Text('Boş saatleri gör'),
                  ),
                  TextButton.icon(
                    style: TextButton.styleFrom(
                      foregroundColor: tema.colorScheme.onSurfaceVariant,
                    ),
                    onPressed:
                        makine.arizaliMi || _arizaBildirilenMakineId != null
                        ? null
                        : () => _arizaBildir(makine),
                    icon: arizaGonderiliyor
                        ? const SizedBox.square(
                            dimension: 16,
                            child: CircularProgressIndicator(
                              strokeWidth: 2,
                              semanticsLabel: 'Arıza bildiriliyor',
                            ),
                          )
                        : const Icon(Icons.flag_outlined, size: 17),
                    label: Text(makine.arizaliMi ? 'Arızalı' : 'Arıza bildir'),
                  ),
                ],
              ),
            ),
          ],
        ],
      ),
    );
  }

  Widget _icerikOlustur(BuildContext context) {
    if (_yukleniyor) {
      return const YuklemeDurumu(mesaj: 'Makineler yükleniyor...');
    }

    if (_hataMesaji != null) {
      return HataDurumu(
        mesaj: _hataMesaji!,
        baglantiHatasiMi: _baglantiHatasiMi,
        onTekrarDene: _makineleriYukle,
      );
    }

    if (widget.api.oturum?.camasirhaneId == null) {
      return const BosListeDurumu(
        ikon: Icons.info_outline_rounded,
        baslik: 'Atanmış çamaşırhane bulunamadı',
        aciklama: 'Bu hesap bir çamaşırhaneye bağlı değil.',
      );
    }

    if (_makineler.isEmpty) {
      return BosListeDurumu(
        ikon: Icons.local_laundry_service_outlined,
        baslik: 'Kayıtlı makine bulunamadı',
        onYenile: _makineleriYukle,
      );
    }

    return RefreshIndicator(
      onRefresh: _makineleriYukle,
      child: ListView.separated(
        physics: const AlwaysScrollableScrollPhysics(),
        padding: icerikBoslugu,
        itemCount: _makineler.length + 1,
        separatorBuilder: (_, _) => const SizedBox(height: 12),
        itemBuilder: (context, index) {
          if (index == 0) {
            return Padding(
              padding: const EdgeInsets.only(bottom: 6),
              child: _musaitlikPaneli(context, _durumOzeti),
            );
          }
          final makine = _makineler[index - 1];
          return _makineKarti(
            context,
            makine,
            _durumOzeti.ozetGetir(makine),
            _durumOzeti.referansZamani,
          );
        },
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final oturum = widget.api.oturum;
    final camasirhaneId = oturum?.camasirhaneId;

    return Scaffold(
      appBar: AppBar(
        automaticallyImplyLeading: widget.onSekmeSec == null,
        title: const UygulamaImzasi(),
        actions: [
          if (oturum?.yoneticiMi ?? false)
            IconButton(
              icon: const Icon(Icons.bar_chart_rounded),
              tooltip: 'Yönetici raporu',
              onPressed: () =>
                  _sayfayiAc(YoneticiRaporuEkrani(api: widget.api)),
            ),
          IconButton(
            icon: const Icon(Icons.refresh_rounded),
            tooltip: 'Yenile',
            onPressed: _yukleniyor ? null : _makineleriYukle,
          ),
          IconButton(
            icon: const Icon(Icons.logout_rounded),
            tooltip: 'Çıkış yap',
            onPressed: _cikisYap,
          ),
        ],
      ),
      body: EkranAlani(
        baslik: 'Makineler',
        aciklama: camasirhaneId == null
            ? null
            : 'Çamaşırhane #$camasirhaneId · ${oturum!.eposta}',
        icerik: _icerikOlustur(context),
      ),
    );
  }
}

class _ArizaBildirDialog extends StatefulWidget {
  final Makine makine;

  const _ArizaBildirDialog({required this.makine});

  @override
  State<_ArizaBildirDialog> createState() => _ArizaBildirDialogState();
}

class _ArizaBildirDialogState extends State<_ArizaBildirDialog> {
  final _formAnahtari = GlobalKey<FormState>();
  final _aciklamaDenetleyici = TextEditingController();

  @override
  void dispose() {
    _aciklamaDenetleyici.dispose();
    super.dispose();
  }

  void _gonder() {
    if (_formAnahtari.currentState?.validate() ?? false) {
      Navigator.pop(context, _aciklamaDenetleyici.text.trim());
    }
  }

  @override
  Widget build(BuildContext context) {
    return AlertDialog(
      title: const Text('Arıza bildir'),
      scrollable: true,
      content: Form(
        key: _formAnahtari,
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          mainAxisSize: MainAxisSize.min,
          children: [
            Text(widget.makine.ad),
            const SizedBox(height: 12),
            TextFormField(
              controller: _aciklamaDenetleyici,
              maxLines: 3,
              autofocus: true,
              decoration: const InputDecoration(
                labelText: 'Arıza açıklaması',
                hintText: 'Örn: Makine su almıyor.',
              ),
              validator: (deger) {
                if (deger == null || deger.trim().isEmpty) {
                  return 'Lütfen arıza açıklaması girin.';
                }
                return null;
              },
            ),
          ],
        ),
      ),
      actions: [
        TextButton(
          onPressed: () => Navigator.pop(context),
          child: const Text('Vazgeç'),
        ),
        FilledButton(onPressed: _gonder, child: const Text('Bildir')),
      ],
    );
  }
}
