import 'package:material_ui/material_ui.dart';

import '../ortak/arayuz_parcalari.dart';
import '../servis/api_hatasi.dart';
import '../servis/api_istemcisi.dart';

enum KayitTuru {
  ogrenci('Öğrenci kaydı'),
  gorevli('Görevli kaydı'),
  kurum('Kurum kaydı');

  const KayitTuru(this.baslik);
  final String baslik;
}

class KayitEkrani extends StatefulWidget {
  final ApiIstemcisi api;
  final KayitTuru tur;

  const KayitEkrani({super.key, required this.api, required this.tur});

  @override
  State<KayitEkrani> createState() => _KayitEkraniState();
}

class _KayitEkraniState extends State<KayitEkrani> {
  final _form = GlobalKey<FormState>();
  final _alanlar = <String, TextEditingController>{};
  String _tur = 'YURT';
  bool _gonderiliyor = false;
  bool _gizle = true;
  ApiHatasi? _hata;
  bool get _kurum => widget.tur == KayitTuru.kurum;

  @override
  void dispose() {
    for (final alan in _alanlar.values) {
      alan.dispose();
    }
    super.dispose();
  }

  String _oku(String ad) => _alanlar[ad]!.text.trim();

  Future<void> _kaydet() async {
    if (_gonderiliyor || !_form.currentState!.validate()) return;
    FocusScope.of(context).unfocus();
    setState(() {
      _gonderiliyor = true;
      _hata = null;
    });
    try {
      final eposta = _oku('eposta');
      if (_kurum) {
        await widget.api.kurumKaydet({
          'tur': _tur,
          'ad': _oku('ad'),
          'adres': _oku('adres'),
          'kapasite': int.parse(_oku('kapasite')),
          'yoneticiAd': _oku('yoneticiAd'),
          'yoneticiSoyad': _oku('yoneticiSoyad'),
          'eposta': eposta,
          'sifre': _alanlar['sifre']!.text,
          'blokAdi': _oku('blokAdi'),
          'odaNo': _oku('odaNo'),
          'camasirhaneAdi': _oku('camasirhaneAdi'),
        });
      } else {
        await widget.api.davetleKaydet(
          ogrenci: widget.tur == KayitTuru.ogrenci,
          ad: _oku('ad'),
          soyad: _oku('soyad'),
          eposta: eposta,
          sifre: _alanlar['sifre']!.text,
          davetKodu: _oku('davetKodu'),
        );
      }
      if (mounted) Navigator.pop(context, eposta);
    } on ApiHatasi catch (hata) {
      if (mounted) setState(() => _hata = hata);
    } finally {
      if (mounted) setState(() => _gonderiliyor = false);
    }
  }

  Widget _alan(String ad, String etiket, {int? sinir, TextInputType? klavye}) {
    final sifre = ad == 'sifre' || ad == 'tekrar';
    return Padding(
      padding: const EdgeInsets.only(bottom: 14),
      child: TextFormField(
        controller: _alanlar.putIfAbsent(ad, TextEditingController.new),
        enabled: !_gonderiliyor,
        obscureText: sifre && _gizle,
        enableSuggestions: !sifre && ad != 'davetKodu',
        autocorrect: false,
        keyboardType: klavye,
        textInputAction: ad == 'tekrar'
            ? TextInputAction.done
            : TextInputAction.next,
        onFieldSubmitted: ad == 'tekrar' ? (_) => _kaydet() : null,
        decoration: InputDecoration(
          labelText: etiket,
          errorMaxLines: 3,
          helperText: ad == 'sifre' ? '8–128 karakter' : null,
          suffixIcon: ad == 'sifre'
              ? IconButton(
                  tooltip: _gizle ? 'Şifreyi göster' : 'Şifreyi gizle',
                  icon: Icon(
                    _gizle
                        ? Icons.visibility_outlined
                        : Icons.visibility_off_outlined,
                  ),
                  onPressed: () => setState(() => _gizle = !_gizle),
                )
              : null,
        ),
        validator: (deger) {
          final metin = (deger ?? '').trim();
          if (metin.isEmpty) return 'Bu alanı doldurun.';
          if (ad == 'davetKodu' &&
              !RegExp(r'^[A-HJ-NP-Z2-9]{16}$').hasMatch(
                metin.toUpperCase().replaceAll(RegExp(r'[\s-]'), ''),
              )) {
            return 'Davet kodundaki 16 harf ve rakamı kontrol edin.';
          }
          if (sinir != null && metin.length > sinir) {
            return 'En fazla $sinir karakter girin.';
          }
          if (ad == 'kapasite') {
            final sayi = int.tryParse(metin, radix: 10);
            if (sayi == null || sayi < 1 || sayi > 2147483647) {
              return 'Pozitif bir tam sayı girin.';
            }
          }
          if (ad == 'eposta' &&
              !RegExp(r'^[^@\s]+@[^@\s]+\.[^@\s]+$').hasMatch(metin)) {
            return 'Geçerli bir e-posta adresi girin.';
          }
          if (ad == 'sifre' && (deger!.length < 8 || deger.length > 128)) {
            return 'Şifreniz 8–128 karakter olmalı.';
          }
          if (ad == 'tekrar' && deger != _alanlar['sifre']!.text) {
            return 'Şifreler eşleşmiyor.';
          }
          return null;
        },
      ),
    );
  }

  Widget _baslik(String metin) => Padding(
    padding: const EdgeInsets.only(top: 8, bottom: 14),
    child: Text(metin, style: Theme.of(context).textTheme.titleLarge),
  );

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const UygulamaImzasi()),
      body: SafeArea(
        child: Center(
          child: SingleChildScrollView(
            padding: const EdgeInsets.fromLTRB(20, 8, 20, 32),
            keyboardDismissBehavior: ScrollViewKeyboardDismissBehavior.onDrag,
            child: ConstrainedBox(
              constraints: const BoxConstraints(maxWidth: 520),
              child: Form(
                key: _form,
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    EkranBasligi(
                      widget.tur.baslik,
                      aciklama: _kurum
                          ? 'İlk bloğu ve yönetici hesabını birlikte oluşturun.'
                          : 'Kurum yöneticinizin bu rol için verdiği davet kodunu kullanın.',
                    ),
                    const SizedBox(height: 20),
                    if (_kurum) ...[
                      SegmentedButton<String>(
                        segments: const [
                          ButtonSegment(value: 'YURT', label: Text('Yurt')),
                          ButtonSegment(value: 'KURUM', label: Text('Kurum')),
                        ],
                        selected: {_tur},
                        onSelectionChanged: _gonderiliyor
                            ? null
                            : (s) => setState(() => _tur = s.first),
                      ),
                      const SizedBox(height: 18),
                      _alan('ad', 'Kurum adı', sinir: 150),
                      _alan(
                        'adres',
                        'Adres',
                        klavye: TextInputType.streetAddress,
                      ),
                      _alan(
                        'kapasite',
                        'Kapasite',
                        klavye: TextInputType.number,
                      ),
                      _baslik('İlk blok'),
                      _alan('blokAdi', 'Blok adı', sinir: 50),
                      _alan('odaNo', 'Oda numarası', sinir: 20),
                      _alan('camasirhaneAdi', 'Çamaşırhane adı', sinir: 100),
                      _baslik('Yönetici hesabı'),
                      _alan('yoneticiAd', 'Yönetici adı', sinir: 100),
                      _alan('yoneticiSoyad', 'Yönetici soyadı', sinir: 100),
                    ] else ...[
                      _alan('davetKodu', 'Davet kodu'),
                      _alan('ad', 'Ad', sinir: 100),
                      _alan('soyad', 'Soyad', sinir: 100),
                    ],
                    _alan(
                      'eposta',
                      'E-posta',
                      sinir: 254,
                      klavye: TextInputType.emailAddress,
                    ),
                    _alan('sifre', 'Şifre'),
                    _alan('tekrar', 'Şifre tekrarı'),
                    if (_hata case final hata?) ...[
                      Semantics(
                        liveRegion: true,
                        child: Text(
                          hata.mesaj,
                          style: TextStyle(
                            color: Theme.of(context).colorScheme.error,
                          ),
                        ),
                      ),
                      if (hata.kod == 'EPOSTA_KAYITLI')
                        TextButton(
                          onPressed: () =>
                              Navigator.pop(context, _oku('eposta')),
                          child: const Text('Girişe dön'),
                        ),
                      const SizedBox(height: 12),
                    ],
                    FilledButton(
                      onPressed: _gonderiliyor ? null : _kaydet,
                      child: Text(
                        _gonderiliyor
                            ? 'Kaydediliyor…'
                            : _kurum
                            ? 'Kurumu kaydet'
                            : 'Hesap oluştur',
                      ),
                    ),
                  ],
                ),
              ),
            ),
          ),
        ),
      ),
    );
  }
}
