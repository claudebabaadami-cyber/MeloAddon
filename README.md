# Istanbul Open City (Android)

Türkiye'den esinlenen kurgusal Yenikent'te geçen açık dünya şehir simülasyonu prototipi. Godot 4.3 ile geliştiriliyor.

## Mevcut prototip
- Prosedürel şehir blokları, yollar, binalar, simge kule ve kıyı alanı
- Üçüncü şahıs karakter ve kamera
- Ekran üstü dokunmatik hareket kontrolleri
- Dokunmatik sürükleme ile kamera dönüşü
- Android ARM64 APK dışa aktarma için GitHub Actions

## Tasarım dokümanı
Tam Game Design & Technical Design Document (Türkçe): [docs/GDD_TR.md](docs/GDD_TR.md)

GDD'de yer alan araç, NPC, ekonomi, ev yaşamı, wanted/acil servis ve içerik sistemleri planlanan geliştirme kapsamıdır; hepsi prototipte henüz uygulanmış değildir.

## Android APK build
- `main` dalına push edilince veya GitHub Actions içindeki **Build Android APK** workflow'u manuel çalıştırılınca build başlar.
- Çıktı: `build/IstanbulOpenCity.apk`
- Workflow artifact adı: `IstanbulOpenCity-APK`

## Yol haritası
MVP: tek mahallede oynanabilir mobil prototip → günlük yaşam ve etkileşim → araç/acil servis sistemleri → yeni bölgeler ve polish.
