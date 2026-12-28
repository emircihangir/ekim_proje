import 'package:flutter/services.dart' show Clipboard, ClipboardData;
import 'package:material_ui/material_ui.dart';

import '../ortak/arayuz_parcalari.dart';
import '../ortak/durum_gorunumleri.dart';
import '../ortak/tarih_bicimleyici.dart';
import '../ortak/uygulama_temasi.dart';
import '../oturum/giris_ekrani.dart';
import '../servis/api_hatasi.dart';
import '../servis/api_istemcisi.dart';

class DavetEkrani extends StatefulWidget {
  final ApiIstemcisi api;
  const DavetEkrani({super.key, required this.api});

  @override
  State<DavetEkrani> createState() => _DavetEkraniState();
}

class _DavetEkraniState extends State<DavetEkrani> {
  DavetHedefleri? _hedefler;
  bool _ogrenci = true;
  int? _hedefId;
  bool _gonderiliyor = false;
  Davet? _davet;
  String? _hata;

  @override
  void initState() {
    super.initState();
    _yukle();
  }

  void _hataGoster(ApiHatasi hata) {
    if (!mounted) return;
    if (hata.oturumSuresiDolduMu) {
      final api = widget.api;
      Navigator.pushAndRemoveUntil(
        context,
        MaterialPageRoute(
          builder: (_) => GirisEkrani(api: api, baslangicUyarisi: hata.mesaj),
        ),
        (_) => false,
      );
      return;
    }
    setState(() => _hata = hata.mesaj);
  }

  Future<void> _yukle() async {
    if (_hata != null) setState(() => _hata = null);
    try {
      final hedefler = await widget.api.davetHedefleriniGetir();
      if (mounted) setState(() => _hedefler = hedefler);
    } on ApiHatasi catch (hata) {
      _hataGoster(hata);
    }
  }

  Future<void> _olustur() async {
    final id = _hedefId;
    if (id == null || _gonderiliyor) return;
    setState(() {
      _hata = null;
      _gonderiliyor = true;
    });
    try {
      final davet = await widget.api.davetOlustur(
        ogrenci: _ogrenci,
        hedefId: id,
      );
      if (mounted) setState(() => _davet = davet);
    } on ApiHatasi catch (hata) {
      _hataGoster(hata);
    } finally {
      if (mounted) setState(() => _gonderiliyor = false);
    }
  }

  void _sec(bool ogrenci) {
    setState(() {
      _ogrenci = ogrenci;
      _hedefId = null;
      _hata = null;
      _davet = null;
    });
  }

  Widget _icerik() {
    final hedefler = _hedefler;
    if (hedefler == null) {
      return _hata == null
          ? const YuklemeDurumu(mesaj: 'Davet seçenekleri yükleniyor…')
          : HataDurumu(mesaj: _hata!, onTekrarDene: _yukle);
    }
    final liste = _ogrenci ? hedefler.odalar : hedefler.camasirhaneler;
    final hedef = _ogrenci ? 'Oda' : 'Çamaşırhane';
    final tema = Theme.of(context);
    return ListView(
      padding: icerikBoslugu,
      children: [
        SegmentedButton<bool>(
          segments: const [
            ButtonSegment(value: true, label: Text('Öğrenci')),
            ButtonSegment(value: false, label: Text('Görevli')),
          ],
          selected: {_ogrenci},
          onSelectionChanged: _gonderiliyor ? null : (s) => _sec(s.first),
        ),
        const SizedBox(height: 20),
        if (liste.isEmpty)
          Text(
            _ogrenci
                ? 'Kurumda kayıtlı oda yok.'
                : 'Kurumda kayıtlı çamaşırhane yok.',
          )
        else
          DropdownButtonFormField<int>(
            key: ValueKey((_ogrenci, _davet != null)),
            initialValue: _hedefId,
            isExpanded: true,
            decoration: InputDecoration(labelText: hedef),
            items: [
              for (final item in liste)
                DropdownMenuItem(
                  value: item.id,
                  child: Text(item.etiket, overflow: TextOverflow.ellipsis),
                ),
            ],
            onChanged: _gonderiliyor || _davet != null
                ? null
                : (id) => setState(() {
                    _hedefId = id;
                    _hata = null;
                  }),
          ),
        const SizedBox(height: 16),
        if (_hata case final hata?)
          Text(hata, style: TextStyle(color: tema.colorScheme.error)),
        if (_davet case final davet?) ...[
          Card(
            color: acikYesilRenk,
            child: Padding(
              padding: const EdgeInsets.all(18),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    'Tek kullanımlık davet',
                    style: tema.textTheme.titleMedium,
                  ),
                  const SizedBox(height: 12),
                  SelectableText(davet.kod, style: tema.textTheme.titleLarge),
                  const SizedBox(height: 10),
                  Text(
                    'Son kullanım · ${TarihBicimleyici.tarihSaat(davet.sonKullanim)}',
                  ),
                  const SizedBox(height: 8),
                  const Text(
                    'Bu kodu daha sonra görüntüleyemezsiniz. Ayrılmadan önce kopyalayın.',
                  ),
                  TextButton.icon(
                    icon: const Icon(Icons.copy_rounded),
                    label: const Text('Kodu kopyala'),
                    onPressed: () async {
                      String mesaj;
                      try {
                        await Clipboard.setData(ClipboardData(text: davet.kod));
                        mesaj = 'Davet kodu kopyalandı.';
                      } on Exception {
                        mesaj =
                            'Panoya erişilemedi. Kodu seçip elle kopyalayın.';
                      }
                      if (!mounted) return;
                      ScaffoldMessenger.of(context)
                          .showSnackBar(SnackBar(content: Text(mesaj)));
                    },
                  ),
                ],
              ),
            ),
          ),
          TextButton(
            onPressed: () => _sec(_ogrenci),
            child: const Text('Yeni davet'),
          ),
        ] else if (liste.isNotEmpty) ...[
          const Text(
            'Davet kodu 24 saat geçerlidir ve yalnızca bir kez kullanılabilir.',
          ),
          const SizedBox(height: 16),
          FilledButton(
            onPressed: _hedefId == null || _gonderiliyor ? null : _olustur,
            child: Text(_gonderiliyor ? 'Oluşturuluyor…' : 'Davet oluştur'),
          ),
        ],
      ],
    );
  }

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const UygulamaImzasi()),
    body: EkranAlani(
      baslik: 'Davet oluştur',
      aciklama: widget.api.oturum?.kurumAdi,
      icerik: _icerik(),
    ),
  );
}
