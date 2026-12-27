# ISTANBUL OPEN CITY — Game Design & Technical Design Document (GDD/TDD)
**Sürüm:** 0.1 • **Tarih:** 27 Aralık 2026 • **Platform:** Android ilk hedef, PC ileride • **Motor:** Godot 4.3 • **Tür:** Açık dünya şehir simülasyonu / aksiyon-RPG

> Türkiye'den esinlenen, tamamen kurgusal Yenikent'te geçen şehir yaşamı simülasyonu. Bu belge ekip için tasarım ve teknik yol haritasıdır; yazılan tüm sistemler mevcut prototipte uygulanmış sayılmaz. Gerçek marka, araç, model ve asset hakları kullanımdan önce doğrulanmalıdır.

## 1. Vizyon ve hedefler
- İstanbul hissi veren, mahalle kültürü ve gündelik yaşamla dolu özgür dolaşım şehri.
- Android dokunmatik cihazlarda akıcı oynanış; hedef 30 FPS, desteklenen cihazlarda 60 FPS.
- Sistemler modüler, içerikler veri odaklı, ilk sürüm küçük bir mahallede odaklı.
- Erişilebilirlik: efekt yoğunluğu azaltma, kan efektini kapatma veya alternatif mavi renk, kamera sarsıntısı ayarı.
- **MVP:** prosedürel mahalle, üçüncü şahıs karakter/kamera, mobil kontroller, bir sürülebilir kurgusal araç, 2 girilebilir iç mekan, basit NPC diyalogları, HUD ve yerel kayıt.

## 2. Harita ve mekanlar
### 2.1 Şehir bölgeleri
- Çarşı: market (BİM/A101 tarzı), bakkal, berber, kuruyemişçi/fıstıkçı, telefoncu, kıyafetçi, eczane.
- Konut mahalleleri: apartmanlar, müstakil evler, farklı cephe/kat/çatı varyasyonları.
- Ticaret merkezi: banka, AVM, garaj, açık/kapalı otopark.
- Kamu: hastane, karakol, itfaiye istasyonu.
- Sahil/ulaşım: otobüs-taksi durakları, sahil yolu, meydanlar, parklar.
- Sokak lezzetleri: zurna dürümcü, kebapçı, hamburgerci, çay ocağı ve lokanta; oturma, sipariş, yemek animasyonu.
- Oyuncu evi: seçilen konum ve iç mekanda renk, mobilya, depolama özelleştirmesi.

### 2.2 Mekan etkileşimleri
- Bakkal/market: ürün satın alma, veresiye kaydı, kasa NPC'si ve görevler.
- Berber/kıyafetçi: saç ve kıyafet görünümü; mont/kazak hava durumuna göre.
- Hastane/eczane: kurmaca tedavi/iyileşme eşyası ve NPC acil servis varış noktası.
- Garaj: araç seçimi, saklama, onarım.
- Banka ve mağazalar: kurmaca görev/soygun senaryoları.
- Her bina için veri kaydı: benzersiz ID, dış model, kapı etkileşim noktası, iç sahne, çalışma saatleri ve NPC listesi.
- İç mekanlar ayrı sahne olarak yüklenir; mobil bellek için mahalle/sector streaming kullanılır. Her binanın içine girmek sonraki içerik fazlarına ayrılır.

### 2.3 Toplu taşıma
- Otobüs: rota spline'ı, duraklar, zaman çizelgesi, biniş/iniş.
- Taksi: durak ve “tag/çağır” UI eylemi; taksi oyuncuya yönelir, uygun yerde durur.
- Trafik AI, mobil aktif araç/NPC bütçesiyle sınırlandırılır.

## 3. Araçlar
- Şahin/Doğan estetiğinden esinlenen fakat özgün isim/model/logolu kurgusal klasik sedanlar; spor araç, hatchback, minibüs, otobüs, taksi.
- Polis, ambulans, itfaiye araçları: farklı ışık/siren profilleri, görev AI'ları.
- VehicleDefinition verisi: kütle, hız, ivme, fren, direksiyon, çekiş, hasar, ses, görsel.
- Godot VehicleBody3D tabanlı arcade-gerçekçi sürüş; mobilde yumuşatılmış direksiyon ve fren.
- Çarpışma hasarı kaporta aşamaları ve performans etkisiyle; garajda onarım. Fiziksel parça kopması MVP dışı.

## 4. Suç, wanted ve acil servisler
**Kapsam, kurmaca oyun simülasyonu olarak tutulur; gerçek hayatta suç veya kaçış taktikleri anlatılmaz.**
- Wanted 0-5 yıldız durum makinesi: olay/ihbar → arama → takip → yakalama veya olay kapanışı.
- Seviye yükseldikçe polis varlığı ve olay yoğunluğu artar.
- Kıyafet/maske değiştirme kimlik tanıma oyun parametresidir; yıldız düşüşü görev/servis koşullarına bağlı, anlık garantili sıfırlama değildir.
- Banka, kıyafetçi, bakkal gibi mekanlarda kurmaca görevli soygun senaryoları: alarm, NPC diyalogları, süre ve sonuç sistemi.
- NPC reaksiyonları: korkup kaçma, eller havada ayakta kalma, çömelme/çökme, yardım çağırma, saklanma.
- NPC'nin savunma/direnme hali AI state ve animasyon olarak sınırlı sunulur; grafik şiddet yok.
- Ambulans olay yerine gider, yaralı NPC'yi hastaneye götürür; simülasyon durumları Stable/Critical/Recovered/Deceased olarak kaydedilir, ölüm grafik olmayan biçimde sunulur.
- İtfaiye yangın olayına yönelir, alanı güvenli hale getirir ve yangın büyüklüğünü zamanla azaltır.
- Servis dispatcher: olay kuyruğu, araç havuzu, hedef koordinat, olay durumu ve kapanış.

## 5. Oyuncu mekanikleri ve animasyonlar
- Yürüme, koşma, zıplama, engel aşma/vault, belirlenmiş tutunma noktalarında zıplama-tutunma-tırmanma.
- Eşya/alet alma-bırakma ve bağlamsal etkileşim animasyonları. Silah kullanımı, bıçaklama ve grafik şiddet kapsam dışıdır; bunların yerine güvenli görev araçları ve soyut durum efektleri kullanılır.
- Ragdoll oyuncu/NPC için süre ve kemik bütçesi sınırlı; mobilde fizik uykuya alınır.
- Sersemleme/bayılma, taşıma ve bırakma, NPC'nin süre sonra toparlanması.
- Oturma, yemek, su içme, el yıkama, uyuma, telefon kullanma.
- Ek animasyonlar: selamlaşma, el sıkışma, telefon konuşması, şaşırma, esneme/yorgunluk, öksürme, gülme, ağlama, işaret etme, tartışma, alışveriş, kapı açma, merdiven çıkma.
- Sigara animasyonu sadece çevresel NPC dekorasyonu ve opsiyonel; ödül/teşvik mekaniklerine bağlanmaz.
- Odak gücü: 5 saniye aim-assist, ardından 10 saniye cooldown; hedef açısı/mesafe/görüşle sınırlı ve ayardan kapatılabilir.
- Sağlık/dayanıklılık, düşme hasarı; efekt yoğunluğu düşük varsayılan, kan kapatma veya mavi alternatif.

## 6. NPC davranışı ve diyalog
- PersonalityProfile: yardımsever, kaba, korkak, şüpheci, aceleci, neşeli, içine kapanık, meraklı.
- NPC güveni, arkadaşlık seviyesi, ruh hali, ihtiyaç ve oyun saati diyalog koşullarına etki eder.
- Türkçe veri tabanlı diyalog ağaçları; selam, soru, yardım, yol tarifi, telefon rica etme, vedalaşma.
- Tepkiler: normal cevap, absürt (“ne alaka?”), reddetme, başka NPC'ye yönlendirme, şüphe, kaçma.
- “Telefonumun şarjı bitti, senin telefonundan arayabilir miyim?” olayı kabul/red/şüphe/yardım alternatiflerine sahip.
- Yol tarifi harita graph'ından gerçek rota adımlarını üretir: ana caddeye çık, sağa dön, ilerle, sola geç. Rastgele ve tutarsız yönler üretilmez.
- Uzak NPC'lerde düşük maliyetli sanal rutin; yakında NavigationAgent3D AI.

## 7. Ekonomi ve sosyal sistem
- Para/cüzdan, ürün fiyatları, satın alma UI ve görev ödülleri.
- Veresiye: borç tutarı/vade, NPC güven değeri; gecikmede kızgın diyalog, alışveriş sınırlaması, hatırlatma/ziyaret; telafi göreviyle borç kapama.
- Arkadaşlık 0-100: konuşma, yardım, etkinlik; seviye arttıkça yeni diyalog ve küçük yardım/borç olanağı.
- Su/elektrik sayaçları; oyun içi periyodik fatura, tüketimle yükselen tutar.
- Ödenmeyen fatura: uyarı ve kademeli kurmaca kesinti; ödendiğinde servis geri açılır.

## 8. Ev içi günlük yaşam
- El yıkama, uyuma/enerji yenileme, kıyafet değiştirme, TV, mutfakta yemek hazırlama.
- Açlık/susuzluk/enerji zamanla değişir; yemek hazırlama malzeme seçimi ve kısa pişirme etkileşimi.
- Hava/ısı sistemi: soğukta montsuz oyuncu üşür, koşu dayanıklılığı düşer, öksürük animasyonu görülebilir.
- Hastalık hafif ve grafik olmayan oyun debuff'ı; eczaneden kurmaca iyileşme ürünü.
- Ev konumu, duvar rengi, mobilya slotları ve depolama özelleştirmesi fazlı geliştirilir.

## 9. UI/UX
- HUD: sağlık, enerji, açlık, susuzluk, para, saat, hava, mini harita, görev, wanted yıldızları.
- Araç HUD: hız, hasar ve opsiyonel yakıt.
- Mobil kontroller: sol joystick, sağ kamera sürükleme, bağlama duyarlı eylem butonları.
- Buton konum/boyut/opaklık, sol/sağ el düzeni; Low/Medium/High grafik ayarı.
- Altyazı, kamera sarsıntısı ve efekt azaltma; yerel sürüm etiketli kayıt ve migration.

## 10. Teknik mimari (Godot 4.3)

### 10.1 Mobil grafik/perf profilleri (prototip uygulaması)
- Düşük/Orta/Yüksek grafik profilleri oyun içi GRAFİK düğmesiyle çevrilir.
- FPS sınırları sırasıyla 30/45/60; bunlar hedef üst sınırdır, cihazda sabit FPS garantisi değildir.
- Mesh görünürlük mesafeleri profillere göre 70/115/175 metre; uzak NPC görünürlüğü ve hareket bütçesi 28/48/70 metre.
- Glow, SSAO ve SSIL kapalı tutulur; düşük/orta profilde yönlü ışık gölgesi kapalı, yüksek profilde etkin.
- Godot GL Compatibility renderer ve ARM64 hedefi korunur. Texture importta ETC2/ASTC mobil sıkıştırma seçeneği kullanılır.
- GTA 5 görsel hissi hedefi stil, renk paleti, şehir silüeti ve materyal dili düzeyindedir; gerçek GTA 5 asset/model kopyalama veya mobil cihazda aynı kalite vaadi değildir.
- Sonraki optimizasyonlar: sector streaming, occlusion culling, GPU instancing, texture atlas, NPC pooling, araç/karakter için çok kademeli mesh LOD ve cihaz bazlı profiler ölçümü.

Önerilen yapı:
- scenes/world, player, vehicles, npc, interiors, ui
- scripts/world, player, vehicles, npc, dialogue, economy, wanted, emergency, save
- data/vehicles, npc_profiles, dialogue, buildings, economy
- assets/models, materials, audio, animations
- main.gd yalnızca bootstrap/prototip olarak; sistemler ayrı script ve sahneye bölünür.
Autoload servisleri: GameState, SaveManager, DialogueManager, EconomyManager, WantedManager, EmergencyDispatcher, AudioManager.
- Sector/chunk streaming; LOD, occlusion, instancing, texture atlas; uzak NPC virtual routine.
- ARM64 Android; ilk renderer Godot GL Compatibility. FPS, frametime, bellek, draw-call ve cihaz ısısı profillenmeli.

## 11. Hazır asset kaynakları ve lisans
Manuel model/texture üretimi yerine lisansı doğrulanmış hazır asset'ler tercih edilir. “Ücretsiz” ifadesi tek başına ticari izin değildir; her asset'in EULA/CC lisansı, attribution, platform ve redistribution şartı indirme/satın alma sırasında kontrol edilmelidir.

| Asset kategorisi | Kaynak araştırması | Lisans notu |
|---|---|---|
| Otomobil/araç | Sketchfab, TurboSquid, CGTrader, Fab/Unreal Marketplace | asset'e göre CC0/CC-BY, royalty-free veya ücretli marketplace EULA; marka hakları ayrıca |
| Bina/ev/dükkan | Fab, Sketchfab, CGTrader, Unity Asset Store | ücretsiz/ücretli ve creator'a özgü lisans; modüler/mobile LOD seç |
| NPC/karakter | Sketchfab, Fab, CGTrader, Mixamo (animasyon) | asset ve servis koşulları; indirme başına doğrula |
| Polis/ambulans/itfaiye | Sketchfab, CGTrader, Fab | ücretli/ücretsiz lisans; kurmaca amblem kullan |
| Silah/prop/eşya/mobilya | Sketchfab, CGTrader, TurboSquid, Fab | oyun içi kullanım ve dağıtım koşullarını doğrula |
| Yiyecek/market ürünleri | Sketchfab, Fab, Unity Asset Store | paket lisansı, mobil texture boyutu |
| Texture/material | ambientCG, Poly Haven, Sketchfab | kaynak ve lisans sürümü kayıtlı tutulmalı |
| Ses/siren/ortam | Freesound, Sonniss, Fab | CC0/CC-BY/paket EULA; attribution kaydı |

Kaynaklar: https://sketchfab.com/ • https://www.turbosquid.com/ • https://www.cgtrader.com/ • https://www.fab.com/ • https://assetstore.unity.com/ • https://www.mixamo.com/ • https://ambientcg.com/ • https://polyhaven.com/ • https://freesound.org/ • https://sonniss.com/

Asset register alanları: asset ID, kategori, creator, source URL, indirme tarihi, lisans tipi, commercial use, attribution, platform, satın alma kaydı, dosya formatı, polycount/texture, onay durumu.
Asset kabul kontrolü: lisans kaydı; ticari/Android izni; attribution; glTF/GLB uyumu; LOD/collision; marka ve logo hakları.

## 12. Üretim fazları ve kabul kriterleri
| Faz | İçerik | Kabul kriteri |
|---|---|---|
| 0 — Mevcut prototip | prosedürel şehir, karakter, kamera, mobil hareket | APK açılır ve karakter dolaşır |
| 1 — Oynanabilir mahalle | optimize çevre, HUD, etkileşim, kayıt | kararlı mobil oynanış ve save/load |
| 2 — Günlük yaşam | mağaza, ev, diyalog, arkadaşlık, borç/fatura | bir uçtan uca yaşam görevi |
| 3 — Araç ve acil servis | sürüş, trafik, wanted, ambulans/itfaiye | araç kontrolü ve olay kapanışı |
| 4 — İçerik büyütme | AVM, otobüs/taksi, yeni bölgeler/interior | sector geçişi ve FPS bütçesi |
| 5 — Polish/QA | animasyon, ses, LOD, erişilebilirlik | cihaz matrisi testleri ve release build |

## 13. QA senaryoları
- Android açılış, dokunmatik hareket/kamera, ekran yönü.
- Çarpışma, zıplama, düşme ve sahne geçişi.
- Araç giriş/çıkış, sürüş, fren, hasar ve kayıt.
- NPC diyalog koşulları, personality tepkileri ve rota yön tarifleri.
- Alışveriş, veresiye, fatura, ödeme, save/load.
- Acil servis dispatch, hedefe varış ve olay state kapanışı.
- Grafik ayarı, efekt toggles, düşük donanım performansı.
- Build içine alınan tüm asset'ler için lisans envanteri.

## 14. Riskler
- Büyük açık dünya mobilde ağırdır: MVP mahalle ölçeği ve streaming.
- Hazır asset lisansı karmaşıktır: asset register ve hukuk/uyum kontrolü.
- AI/fizik performansı: aktif entity bütçesi, profiler ve LOD.
- Kapsam genişliği: faz planı dışı özellikler sonraki sürümlere.
- Gerçek marka/şehir öğeleri: özgün kurgusal isim/model veya izinli kullanım.

**Durum:** Tasarım dokümanı ve geliştirme planı. Bu sistemler henüz oyunda tamamlanmış özellikler değildir.
