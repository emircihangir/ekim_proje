# I3: "Yıka" adı ve başlatıcı simgesi doğrulaması

28 Aralık 2026'da `development` dalının `197a76e` sürümü (I2 dahil) derlenip iki sanal cihaza kuruldu. Sorun bulunmadı, I2'ye iletilecek düzeltme yok.

## Kullanılan cihazlar

| Platform | Cihaz | İşletim sistemi | Tür |
| --- | --- | --- | --- |
| iOS | iPhone 17 | iOS 26.3 | Simülatör |
| Android | Medium Phone (`sdk_gphone64_arm64`) | Android 17 (API 37) | Emülatör |

## Sonuçlar

| Kontrol | iOS | Android |
| --- | --- | --- |
| Ad "Yıka", noktasız ı ile ve eksiksiz | Doğru | Doğru |
| Ana ekrandaki simge | Doğru | Doğru |
| Uygulama arşivi / uygulama çekmecesi | Simge doğru | Ad ve simge doğru |
| Yuvarlak ve kare maske | Uygulanmaz | Gövde ve kapak tam görünüyor |
| Flutter'ın varsayılan simgesi | Görülmedi | Görülmedi |
| Simgeden açılınca giriş ekranı | Açıldı | Açıldı |

Android'in dört kenarlı, yedi kenarlı ve kemer maskelerinde de gövde ve kapak kırpılmıyor. Maskeler "Wallpaper & style" önizlemesinde denendi, ayar uygulanmadı. iOS uygulama arşivi grup görünümünde ad göstermediği için ad orada ayrıca kontrol edilmedi.

### iOS: ana ekran, uygulama arşivi, giriş ekranı

![iOS ekranları](ios.png)

### Android: ana ekran, uygulama çekmecesi, giriş ekranı

![Android ekranları](android.png)

### Android maskeleri: yuvarlak, kare, dört kenarlı, yedi kenarlı, kemer

![Android maskeleri](android_maskeler.png)

## Çalıştırılan adımlar

`arayuz/` dizininde:

```bash
flutter devices
flutter analyze
flutter build ios --simulator --debug
flutter build apk --debug
xcrun simctl install <simülatörId> build/ios/iphonesimulator/Runner.app
adb install -r build/app/outputs/flutter-apk/app-debug.apk
```

`flutter analyze` sorun bulmadı, iki derleme de tamamlandı. iPhone simülatöründeki eski sürüm silinmeden üzerine kuruldu, uygulama verisi temizlenmedi.

## Doğrulanamayanlar

- Fiziksel Android telefon ve fiziksel iPhone bağlı değildi, bu yüzden denenmedi.
- Sunucu çalıştırılmadı. Yalnızca giriş ekranının açıldığı kontrol edildi, oturum açma denenmedi.

## D1 için

Doğrulama yalnızca iPhone 17 simülatöründe (iOS 26.3) ve Android 17 emülatöründe yapıldı. Demoda kullanılacak üç telefonda ad ve simge kurulumdan sonra ayrıca kontrol edilmeli.
