# Istanbul Open City (Android)

Türkiye'den esinlenen kurgusal Yenikent'te geçen açık dünya şehir simülasyonu prototipi. Godot 4.3 ile geliştiriliyor.

## Mevcut prototip
- Prosedürel şehir blokları, yollar, binalar, simge kule ve kıyı alanı
- Üçüncü şahıs karakter ve kamera
- Ekran üstü dokunmatik hareket kontrolleri
- Dokunmatik sürükleme ile kamera dönüşü
- Android ARM64 APK dışa aktarma için GitHub Actions
- Mobil grafik profilleri (Düşük/Orta/Yüksek), FPS sınırı, düşük maliyetli ışıklandırma
- Mesafeye göre mesh görünürlük LOD'u ve uzak NPC görünürlük/AI bütçesi

## Tasarım dokümanları
- [Mevcut prototip GDD](docs/GDD_TR.md)
- [Tamamlanmış kapsamlı Türkiye temalı açık dünya GDD + teknik tasarım (sistem şartnameleri, görev kataloğu, data/save şemaları, QA kriterleri)](docs/GDD_YENIKENT_OPEN_WORLD_TR.md)
- [GDD özellik kapsamı ve QA kontrol listesi](docs/GDD_FEATURE_COVERAGE_TR.md)
- [Hazır asset kaynakları ve lisans kayıt rehberi](docs/ASSET_LEDGER.md)

`gameplay_systems.gd` ile mağaza/telefon aksesuarı, consumable envanter ve eşya kullanımı, güvenli mahalle görevleri, araç satın alma/seçme/garajda saklama/geri çıkarma/onarım, ev mobilyası satın alma ve görsel yerleştirme, NPC konuşma seçenekleri, berber/kıyafet presetleri, hareket eden TAG taksisi, seçilebilir otobüs hedefleri, görev rotası mini haritası, yağmur partikülü, basit emote hareketleri ve aşamalı soyut acil servis çağrıları eklendi. Kayıt sistemi görev, araç, envanter, mobilya ve ev içi konumu da saklar; kayıt formatı sürüm metadatası, eski save'ler için güvenli varsayılanlar ve aralık doğrulaması içerir. Araç kondisyonu yükleme sırasında korunur. **Bunlar yine prototip düzeyidir:** gerçek rig animasyonları, NavigationAgent tabanlı NPC, ayrı araç modelleri/VehicleBody3D fizik, otobüsün fiziksel rota sürüşü, gerçek ambulans/itfaiye AI ve tam iç mekân/cihaz QA hâlâ eksiktir. Ayrıntılı özellik durumu için [coverage matrix](docs/GDD_FEATURE_COVERAGE_TR.md) okunmalıdır.

## Android APK build
- `main` dalına push edilince veya GitHub Actions içindeki **Build Android APK** workflow'u manuel çalıştırılınca build başlar.
- Çıktı: `build/IstanbulOpenCity.apk`
- Workflow artifact adı: `IstanbulOpenCity-APK`

## Mobil performans
- Düşük profil: 30 FPS hedef sınırı, 70 m görünürlük LOD'u, NPC görünürlük mesafesi 28 m, gölge ve post-processing kapalı.
- Orta profil: 45 FPS hedef sınırı, 115 m görünürlük LOD'u, NPC görünürlük mesafesi 48 m.
- Yüksek profil: 60 FPS hedef sınırı, 175 m görünürlük LOD'u, NPC görünürlük mesafesi 70 m ve yönlü ışık gölgesi.
- Profiller oyun içindeki **GRAFİK** butonuyla döndürülür. FPS değerleri cihazın gerçek performans garantisi değil, üst sınır/hedef ayarıdır.

## Yol haritası
MVP: tek mahallede oynanabilir mobil prototip → günlük yaşam ve etkileşim → araç/acil servis sistemleri → yeni bölgeler ve polish.
