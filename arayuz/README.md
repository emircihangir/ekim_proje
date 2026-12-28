# Arayüz (Flutter Mobil Uygulaması)

Yurt Çamaşırhane Sıra ve Rezervasyon Sistemi için Flutter arayüzü.

## Bağlı API Uç Noktaları

| Ekran / İşlem | Uç Nokta |
| --- | --- |
| Giriş | `POST /api/oturum` |
| Kurum ve ilk yönetici kaydı | `POST /api/kurumlar` |
| Yönetici için oda ve çamaşırhane listesi | `GET /api/davetler/hedefler` |
| Tek kullanımlık davet oluşturma | `POST /api/davetler` |
| Davetle öğrenci veya görevli kaydı | `POST /api/ogrenciler`, `POST /api/gorevliler` |
| Makine listesi | `GET /api/makineler?camasirhaneId={id}` |
| Öğrencinin canlı rezervasyon akışı | `GET /api/rezervasyonlar/akisi` (SSE) |
| Boş saatler | `GET /api/makineler/{makineId}/slotlar?tarih=YYYY-MM-DD` |
| Rezervasyon oluşturma | `POST /api/rezervasyonlar` |
| Rezervasyonlarım | `GET /api/rezervasyonlarim` |
| Rezervasyon iptal | `DELETE /api/rezervasyonlar/{id}` |
| Kuyruğa katılma | `POST /api/kuyruk` |
| Kuyruğum | `GET /api/kuyrugum` |
| Kuyruktan ayrılma | `DELETE /api/kuyruk/{id}` |
| Bildirimlerim | `GET /api/bildirimlerim` |
| Arıza bildirme | `POST /api/arizalar` |
| Yönetici raporu | `GET /api/raporlar/ozet` |

## Kayıt ve canlı rezervasyon demosu

1. **Kurum kaydı** ile ilk yöneticiyi, bloğu, odayı ve çamaşırhaneyi oluşturun. Kayıt tamamlanınca e-posta adresi giriş formuna taşınır.
2. Yönetici hesabıyla giriş yapın. Raporda **Davet oluştur** seçeneğini açın. Öğrenci için odayı, görevli için çamaşırhaneyi seçin. Her kodu ekrandan ayrılmadan kopyalayın. Kod tek kullanımlıktır ve 24 saat geçerlidir.
3. Giriş ekranında **Öğrenci kaydı** veya **Görevli kaydı** ile ilgili daveti kullanın. Öğrenci dört sekmeye, görevli atandığı çamaşırhanenin makine listesine ulaşır.
4. Yeni kurumda henüz makine bulunmayabilir. Canlı güncellemeyi görmek için [örnek verileri ve iki öğrenci hesabını](api/oturum.md#yerel-demo-hesapları) kullanın. B öğrencisi Makineler ekranındayken A, CM-01 için yarın 10.00–11.00 saatini ayırsın. B'nin ekranında yaklaşan rezervasyon görünür. B boş saatleri açtığında bu saat listede yoktur. A iptal ettiğinde aynı saat B'nin listesine geri gelir.

[Kurum kaydı](api/kurumlar.md) · [Davet ve kayıt kuralları](api/kayit.md) · [Canlı akış](api/rezervasyon.md#5-rezervasyon-değişikliklerini-canlı-izle)

## Sunucu Adresi Yapılandırması

Sunucu adresi `API_BASE_URL` yapılandırma değişkeninden okunur (`lib/yapilandirma/uygulama_yapilandirmasi.dart`).

- Parametre verilmezse Android emülatörü için `http://10.0.2.2:8080`, diğer platformlar için `http://localhost:8080` kullanılır.
- Farklı bir adres vermek için `--dart-define=API_BASE_URL=...` kullanın.

## Kurulum ve Çalıştırma

1. `arayuz/` dizininde bağımlılıkları indirin:

```bash
cd arayuz
flutter pub get
```

2. Android emülatöründe çalıştırın (Spring Boot yerel makinede `8080` portunda çalışıyor olmalıdır):

```bash
flutter run --dart-define=API_BASE_URL=http://10.0.2.2:8080
```

> Android'de `http://` bağlantısı engellenirse `android/app/src/main/AndroidManifest.xml` içindeki `<application>` etiketine `android:usesCleartextTraffic="true"` ekleyin.

## Yıka başlatıcı simgeleri

Android ve iOS simgeleri depoda hazır. [Kaynak görseller](assets/launcher/README.md) değişirse `arayuz/` dizininde simgeleri yeniden üretin:

```bash
flutter pub get
dart run flutter_launcher_icons
sed -i '' 's/ASSETCATALOG_COMPILER_GENERATE_SWIFT_ASSET_SYMBOL_EXTENSIONS = AppIcon;/ASSETCATALOG_COMPILER_GENERATE_SWIFT_ASSET_SYMBOL_EXTENSIONS = YES;/' ios/Runner.xcodeproj/project.pbxproj
```

Son komut, `flutter_launcher_icons` 0.14.4'ün macOS'ta yanlışlıkla değiştirdiği Xcode ayarını düzeltir.

Üretim ayarları `pubspec.yaml` dosyasında. Android ön planındaki güvenli alan payı kaynak görselde hazır olduğu için ek kenar boşluğu uygulanmaz. Ana ekran adı Android'de `android/app/src/main/AndroidManifest.xml`, iOS'ta `ios/Runner/Info.plist` içinde tanımlıdır.

I3 için Android APK dosyasını ve iOS simülatör uygulamasını oluşturun:

```bash
flutter analyze
flutter build apk --debug
flutter build ios --simulator --debug
```

Android çıktısı `build/app/outputs/flutter-apk/app-debug.apk`, iOS simülatör çıktısı `build/ios/iphonesimulator/Runner.app` yolundadır. Fiziksel iPhone için Xcode'da imzalama ekibini seçip `flutter run -d <cihazId>` komutunu kullanın.

Ad ve simgenin cihazlardaki kontrol sonuçları [I3 doğrulama raporunda](docs/i3_simge_dogrulama/README.md).

## Yerel Demo Hesapları

| Kullanıcı | E-posta | Parola |
| --- | --- | --- |
| Öğrenci A (`101`) | `ogrenci.a@example.com` | `DemoOgrenciA2026!` |
| Öğrenci B (`102`) | `ogrenci.b@example.com` | `DemoOgrenciB2026!` |
| Yönetici (`103`) | `yonetici@example.com` | `DemoYonetici2026!` |
