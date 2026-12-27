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


## Profesyonel geliştirme planı (uygulama sırası)

Geliştirme, tek seferde özellik yığmak yerine oynanabilirlik ve kalite kapılarıyla ilerler. Aşağıdaki sıralama gerçekçi uygulama planıdır; tamamlandı işareti yalnız kod ve test kanıtı olduğunda verilir.

### Milestone 1 — Temel oynanış ve teknik sağlamlık
- [ ] Godot proje açılışı, Android ARM64 dışa aktarımı ve temel sahne akışını doğrula.
- [ ] Mobil HUD ölçekleme, dokunmatik hareket/kamera ve etkileşim alanlarını farklı ekran oranlarında test et.
- [ ] Save/load: yeni kayıt, eski kayıt uyumluluğu, hatalı değerlerin sınırlandırılması ve uygulama yeniden açılış testi.
- [ ] GDScript statik hata/uyarı taraması ve build log kontrolü.

### Milestone 2 — Şehir ve görsel kalite
- [ ] Bölgesel mahalle düzeni; ticari, konut, sahil, sanayi ve kamu alanlarının ayrıştırılması.
- [ ] Modüler fakat görsel çeşitlilik sağlayan bina cepheleri, sokak prop'ları, tabelalar ve iç mekân kitleri.
- [ ] Mobil kalite profilleri: gölge/post-process seçenekleri, FPS sınırı, görünürlük/LOD ve düşük bellek bütçesi.
- [ ] Kullanılan her dış asset için kaynak URL, lisans, atıf ve mobil optimizasyon kaydı.

### Milestone 3 — NPC, servis ve ulaşım davranışları
- [ ] NPC gezinmesi ve günlük rutinler için navmesh/NavigationAgent tabanlı davranış; mahalle sınırları ve performans bütçesi.
- [ ] Polis, doktor, ambulans ve itfaiye için durum makineleri, çağrı kuyruğu, sahneye ulaşma, müdahale ve görev kapanışı.
- [ ] TAG taksi ve otobüs için rota/durak akışı, araç içine binme/ inme etkileşimi ve hata durumları.
- [ ] Ayrı araç sınıfları, sürüş parametreleri, ses/ışık/siren ve çarpışma geri bildirimi.

### Milestone 4 — Sosyal yaşam, görev ve ekonomi
- [ ] Diyalogları kişilik/ilişki düzeyine göre veri tabanlı dallara ayır.
- [ ] Görev başlangıç/başarı/başarısızlık/ödül akışları ve UI geri bildirimi.
- [ ] Borç, arkadaşlık, faturalar, ev içi ihtiyaçlar ve envanter için sınır/edge-case testleri.
- [ ] GDD'deki her özellik için coverage matrisini kod durumuna göre güncelle.

### Milestone 5 — Release QA
- [ ] Temiz Android build, APK boyutu ve cihazda kurulum/başlatma doğrulaması.
- [ ] FPS, bellek, ısınma ve uzun süreli oynanış testi.
- [ ] Kritik akışların regresyon kontrolü: hareket, etkileşim, araç, görev, servis çağrısı, save/load.
- [ ] Release notları ve bilinen eksikler listesi.

**Kalite kuralı:** GDD'de yer alması, özelliğin oyunda bitmiş olduğu anlamına gelmez. Her özellik “prototip”, “uygulandı”, “cihazda doğrulandı” durumlarından biriyle raporlanır. GTA 5 seviyesinde görsel/oynanış kalitesi mevcut prototip için garanti veya tamamlanmış durum değildir.


## CI doğrulama kapıları

Android APK dışa aktarımından önce GitHub Actions, Godot 4.3 ile proje betiklerini editör modunda tarar ve ana sahneyi başsız modda kısa süre başlatarak açılış duman testini çalıştırır. Ardından ARM64 Android debug APK üretir. Bu otomatik kontroller gerçek Android cihaz testi, FPS/ısı ölçümü veya tüm oynanış akışlarının uçtan uca doğrulanması yerine geçmez.
