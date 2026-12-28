/// Bir okuma sürerken gelen istekleri tek bir ek okumada birleştirir.
/// Bekleyen değişiklik varken önceki yanıt ekrana yazılmaz.
class YenilemeSirasi {
  Future<void>? _calisan;
  bool _bekliyor = false;

  bool get bekliyor => _bekliyor;

  Future<void> yenile(Future<void> Function() oku) {
    final calisan = _calisan;
    if (calisan != null) {
      _bekliyor = true;
      return calisan;
    }
    return _calisan = _calistir(oku);
  }

  Future<void> _calistir(Future<void> Function() oku) async {
    try {
      do {
        _bekliyor = false;
        await oku();
      } while (_bekliyor);
    } finally {
      _calisan = null;
    }
  }
}
