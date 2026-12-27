# YENİKENT: Türkiye Temalı Açık Dünya Şehir Simülasyonu
## Oyun Tasarım Dokümanı (GDD) — Türkçe

> **Durum:** Geniş kapsamlı tasarım hedefi / aşamalı geliştirme planı. Bu belge özelliklerin tamamının APK'ya uygulandığı anlamına gelmez. Mevcut prototip; Godot 4.x, Android ARM64, mobil HUD ve hafif grafik profilleri temelindedir.  
> **Platform:** Android (öncelik orta-alt segment tablet/telefon)  
> **Tür:** Açık dünya, şehir yaşamı, sürüş, görev ve sosyal simülasyon  
> **Görsel hedef:** Türkiye'den ilham alan özgün, stilize ve atmosferik şehir. GTA benzeri serbest dolaşım hissi; birebir GTA varlıkları veya markalı içerik kopyası değil.

## 1. Ürün vizyonu ve tasarım ilkeleri

- Oyuncu, Yenikent isimli kurgusal Türk şehrinde serbestçe dolaşır; günlük yaşam, ulaşım, görevler, sosyal ilişkiler ve şehir olaylarına katılır.
- Şehirde mahalleler, çarşı, konut bölgeleri, sanayi, sahil/park, kamu kurumları ve ticari merkezler bulunur.
- Mobilde kararlı performans için düşük poligon, görünürlük mesafesi, bölgesel yükleme, NPC havuzlama ve sade materyaller kullanılır.
- Oyun sistemleri modüler tasarlanır: World/Streaming, Player, Vehicle, NPC/Dialogue, Economy, Missions, UI, Save, Emergency Services.
- Şiddet içeren etkileşimler grafik olmayan, soyut ve kurmaca sunumda tutulur; gerçek dünyada zarar verme veya silah kullanımına yönelik ayrıntılı simülasyon yapılmaz. Alternatif görevlerde kaçış, diyalog, güvenlik görevlisine haber verme, teslim olma ve hasarsız çözüm bulunur.

## 2. Harita ve mekanlar

### 2.1 Mahalle kümeleri
- **Merkez/Çarşı:** market, bakkal, berber, telefoncu, kıyafet mağazası, kuruyemişçi/fıstıkçı, eczane, banka, kebapçı, hamburgerci, zurna dürümcü.
- **Konut mahalleleri:** apartman, müstakil ev, gecekondu esintili ancak özgün kurgusal yapılar, site ve villa.
- **Sanayi/Garaj:** tamir, araç modifikasyonu, otopark ve araç satın alma/satış noktaları.
- **Kamu bölgesi:** hastane, karakol, itfaiye istasyonu, belediye ve okul çevresi.
- **AVM ve meydan:** mağazalar, oturma alanları, sosyal NPC'ler ve etkinlik noktaları.
- **Ulaşım:** otobüs durakları, taksi durakları, terminaller, yaya geçitleri ve kavşaklar.

### 2.2 Etkileşimli işletmeler
- İşletmelerde iç mekân, ürün rafları, kasa, oturma ve konuşma noktaları bulunur.
- Zurna dürümcü, kebapçı ve hamburgercide sipariş verme, masaya oturma ve yemek tüketme.
- “Soyulabilir” işletme fikri, oyunda **soyut riskli görev/olay** olarak tasarlanır: detaylı gerçekçi suç taktikleri yok; görev akışı alarm, NPC tepkisi, güvenlik/polis olayı ve görev sonuç ekranı düzeyinde kalır. Oyuncuya barışçıl alternatif ve görevden vazgeçme olanağı verilir.
- Her ev farklı cephe paleti, çatı, balkon, kapı ve pencere düzeniyle çeşitlendirilir. İç mekânlar tekrar kullanılabilir modüler setlerden türetilir; benzersiz dekor varyasyonları eklenir.
- Oyuncunun kişisel evi: konum seçimi (açık olan parsellerden), mobilya/dekor, gardırop, mutfak, yatak, TV, fatura panosu ve kayıt noktası.

## 3. Araçlar ve trafik

- Kurgusal, Türkiye'de tanınan klasik sedanlardan esinlenen otomobiller (gerçek marka/logoları kopyalamadan), kompakt araçlar, spor otomobiller, minibüs, otobüs ve taksi.
- Acil servis araçları: polis, ambulans, itfaiye. Her sınıfın ayrı renkli ışık/siren profili, görev önceliği ve trafik davranışı.
- Mobil sürüş: gaz/fren, direksiyon, el freni, kamera değiştirme, araçtan inme/b binme; sürüş yardım seçenekleri.
- Fizik hedefleri: hızlanma, frenleme, direksiyon dönüş oranı, yol tutuşu, süspansiyon ve yüzey etkileri. Çarpışma hasarı görsel/performans tabanlı ve grafik olmayan şekilde (kaporta deformasyon decal/parametreleri) gösterilir.
- Araç sistemi: yakıt opsiyonel, garajda renk/tekerlek/performans ayarı, park kaydı ve trafik kurallarına bağlı para cezası.
- Taksi çağırma: telefon/HUD üzerinde “Taksi çağır” etiketi (tag); çağrı hedefi, tahmini varış, araca binme ve ücretli yolculuk. Otobüsler belirlenmiş güzergâhlarda çalışır.

## 4. Şehir olayları, arama seviyesi ve acil servisler

- **Aranma seviyesi (0–5 yıldız):** kurmaca yasa ihlali/şehir olayları için tepki ölçeği. Seviye; devriye yoğunluğu, takip başlatma, arama bölgesi ve görev sonuçlarını etkiler. Gerçek dünyada suçtan kaçış yöntemleri gibi detaylar simüle edilmez.
- Kıyafet/maske değişimi, gerçekçi iz gizleme taktiği olarak değil, oyun içi “tanınma puanı”na etkili soyut rol yapma değişkeni olarak ele alınır; bunun etkisi sınırlı ve görev kurallarına bağlıdır.
- NPC olay tepkileri: şaşırma, uzaklaşma, yardım çağırma, güvenlik görevlisine haber verme, sakinleşme/teslimiyet gibi animasyonlar. Silah alma/kapma ve saldırı ayrıntılı biçimde modellenmez.
- Ambulans olayı: yaralı NPC için çağrı, sağlık ekibinin gelmesi, güvenli taşıma ve hastane durum güncellemesi. Sonuçlar oyun içi soyut sağlık durumu üzerinden; grafik yaralanma/kan tasviri olmadan gösterilir.
- İtfaiye olayı: görsel yangın durumu, duman yoğunluğu için düşük maliyetli efekt, çevreyi güvenlik şeridiyle kapatma ve söndürme görevi. Oyuncunun bina/araç yakma eylemi gerçekçi tarifli mekanik yerine kurmaca görev tetikleyicisiyle sınırlanır.

## 5. Oyuncu hareketi, etkileşim ve animasyonlar

- Temel hareket: yürüme, koşma, zıplama, engel aşma, yüzey kenarına tutunma ve tırmanma.
- Durum makinesi: Idle, Walk, Run, Jump, Land, Climb, Sit, Interact, Eat, Drink, Phone, Tired, Cold, Greeting.
- Animasyon önerileri: selamlaşma, el sıkışma, telefonla konuşma, yemek yeme, su içme, oturma/kalkma, uyuma, üşüme, öksürme (hastalık durumunda), şaşırma, üzülme/ağlama (kısa ve ölçülü), alışveriş poşeti taşıma, araç kapısını açma.
- Fall damage: düşme yüksekliğine bağlı soyut stamina/can azalması ve kısa toparlanma animasyonu.
- Ragdoll: mobilde yalnız yakın ve önemli karakterlerde; uzak NPC'lerde animasyonlu düşüş/uyku durumu ile değiştirilir.
- Bayılma/taşıma: grafik olmayan “sersemlemiş” NPC durumu; oyuncu taşıma etkileşimi, güvenli yere bırakma, zamanla ayılma. Bu mekanik görev/yardım sistemi kapsamında sunulur.
- Oturma, yemek yeme, su içme ve el yıkama bağlamsal etkileşimler.
- **Özel güç:** 5 saniyelik “odak modu” (etkileşim/hedef seçimine yardımcı UI, otomatik saldırı değil); 10 saniye cooldown. Güç erişilebilirlik ayarlarından kapatılabilir.

## 6. NPC davranışları ve diyalog

### 6.1 Karakter kişilikleri
- Yardımsever, kaba, korkak, şüpheci, aceleci, meraklı, esnaf, turist, görevli, arkadaş.
- Her NPC: kişilik, güven, arkadaşlık, ihtiyaç, günlük program, mahalle, diyalog seti ve tepki ağırlıklarına sahiptir.

### 6.2 Konuşma sistemi
- Konuşma seçenekleri ve kısa serbest metin seçimi: yol tarifi isteme, bilgi alma, yardım isteme, telefon kullanımı isteme, alışveriş, arkadaşlık.
- Yol tarifi: şehir navigasyon graph’ından üretilen anlaşılır basamaklar (“meydana ilerle, sağdaki sokağa dön, köşeyi geç”); rota haritada da çizilir.
- Cevap çeşitleri: mantıklı cevap, esprili/saçma cevap (“ne alaka?”), reddetme, başka NPC’ye yönlendirme, korkup uzaklaşma, yardım etme.
- “Telefonumun şarjı bitti, senin telefonundan arayabilir miyim?” senaryosu: kabul, nazik red, şüpheci soru veya yardım noktası önerisi. NPC kişiliği, arkadaşlık ve şehir güvenliği değerleri yanıtı etkiler.
- Diyalog şablonları içerik tablosunda tutulur; localization ana dili Türkçe, ileride İngilizce.

## 7. Ekonomi ve sosyal sistemler

- Para kazanma: kurye, taksi yolculuğu, mağaza işi, mini görev, belediye işleri, teslimat ve etkinlik.
- Veresiye: belirli bakkal/market NPC'leri oyuncuya kredi limiti tanır. Borç, vade, güven puanı ve ödeme geçmişi kaydedilir. Ödenmemiş borçta esnafın kızması, hizmeti durdurması veya kibarca ödeme hatırlatması gibi sonuçlar.
- Arkadaşlık: zaman içinde konuşma, yardım, hediye ve görevlerle artar; borç/yardım isteme, özel diyalog ve erişim sağlar. İstismar/tekrar spam’i güveni azaltır.
- Faturalar: evde su/elektrik tüketimi temelinde periyodik hesap. Aşırı kullanım maliyeti yükseltir; ödeme gecikince önce uyarı, sonra oyun içi hizmet kısıtlaması. Fatura UI’da detaylandırılır.
- Ekonomi dengesi: fiyatlar mahalle/işletme tipine göre aralıklandırılır; görev ödülleri ve giderler telemetry olmadan test tablolarında dengelenir.

## 8. Ev içi yaşam, ihtiyaçlar ve hava durumu

- El yıkama, uyuma (enerji yenileme), kıyafet değiştirme, TV izleme, yemek pişirme ve ev eşyalarıyla etkileşim.
- Gardırop: mont, kazak, günlük kıyafet, iş kıyafeti ve aksesuar; hava koşullarına göre tavsiye.
- Hava sistemi: sıcaklık, yağmur, rüzgâr ve gün/gece. Soğukta uygun kıyafet olmaması, oyun içi “üşüme” göstergesi ve performans debuff’ı oluşturabilir; hastalık olayı hafif ve grafik olmayan şekilde öksürük/yorgunluk animasyonuyla sunulur.
- Eczane: kurgusal, yaş kısıtı olmayan iyileştirme eşyaları ve görev içi bakım. Gerçek ilaç kullanımına dair yönlendirme yapılmaz.
- Mutfak: malzeme toplama/satın alma, tarif seçimi, pişirme mini oyunu; açlık/enerji göstergelerini dengeli doldurur.

## 9. Görevler ve ilerleme

- Ana görev çizgisi: mahalleye taşınma, iş bulma, şehirde tanışıklıklar, ev geliştirme ve şehir etkinlikleri.
- Yan görevler: kurye, esnafa yardım, kayıp eşya bulma, yolcu taşıma, bakım/temizlik, itfaiye/ambulans çağrılarına destek, topluluk etkinliği.
- Görev durumları: Available, Active, Objective, Completed, Failed, Abandoned.
- Her görev; başlangıç noktası, amaç, rota, NPC, ödül, başarısızlık koşulu ve tekrar oynanabilirlik alanlarını taşır.
- Barışçıl çözüm seçenekleri ve sonuç değerlendirmesi görev tasarımının parçasıdır.

## 10. UI/UX ve erişilebilirlik

- Mobil yatay ekran: sol joystick, sağ kamera alanı, etkileşim/atlama/koşma ve bağlamsal araç düğmeleri.
- HUD: mini harita, saat/hava, para, ihtiyaçlar, görev hedefi, aranma göstergesi, taksi çağrı etiketi.
- Ayarlar: düşük/orta/yüksek grafik, FPS limiti, gölge, kamera hassasiyeti, ses, altyazı, büyük UI, renk körlüğü dostu işaretler ve titreşim.
- Ekran üstü metinler kısa; etkileşim hedefleri büyük ve tablet/telefon ölçeğine göre uyarlanır.

## 11. Teknik mimari (Godot 4.x)

- **World streaming:** şehir hücrelere ayrılır; oyuncu yakınındaki hücreler aktif, uzak hücreler sade proxy/kapalı olur.
- **LOD:** araç, bina, NPC ve prop için LOD0/LOD1/LOD2; uzak NPC animasyon/tick sıklığı azaltılır.
- **Occlusion:** görünmeyen iç mekânlar/şehir kümeleri devre dışı; görünürlük portalları veya basit occlusion culling.
- **GPU instancing:** tekrar eden ağaç, lamba, bariyer, kaldırım öğeleri MultiMeshInstance3D.
- **NPC pooling:** NPC nesneleri yeniden kullanılır; uzak simülasyon basit günlük rutin verisiyle yürütülür.
- **Physics:** oyuncu ve yakın araçlar tam fizik; uzak trafik için basit spline/kinematik hareket.
- **Textures:** texture atlas, mipmap, ASTC/ETC2 platform profili; materyal ve draw call sayısını sınırlama.
- **Rendering:** GL Compatibility önceliği, SSAO/SSIL/glow ve ağır post-process varsayılan kapalı; dinamik/gerçek zamanlı gölge yalnız seçili profilde.
- **Save:** sürüm numaralı JSON/ConfigFile save; oyuncu, ev, para, görev, ilişki, borç, fatura ve araç state’i.
- **Profil hedefi:** düşük profilde 30 FPS hedefi, orta profilde 45 FPS, yüksek profilde 60 FPS; hedef cihazda ölçüm yapılmadan garanti değildir.

## 12. Asset/Modelleme ve lisans politikası

**Modelleme notu:** Her modeli sıfırdan elle üretmek yerine, proje gereksinimine uyan hazır asset araştırılır. İndirme/kullanımdan önce lisans, ticari izin, attribution, yeniden dağıtım ve platform şartları kontrol edilir. Üçüncü taraf asset’ler APK’ya yalnız lisans izin veriyorsa dahil edilir. Kaynak sayfası ve lisans kanıtı `docs/ASSET_LEDGER.md` içinde kaydedilir.

| Kategori | Araştırma kaynakları | Lisans kontrol notu |
|---|---|---|
| Araçlar (klasik, spor, taksi) | Sketchfab, CGTrader, TurboSquid, Unity Asset Store, Unreal Marketplace | Ücretsiz/ücretli ürünlerin lisansları ayrı; marka/logo ve araç tasarımına ait haklar ayrıca incelenir. |
| Evler, apartman, dükkân, şehir prop’ları | Sketchfab, CGTrader, Unity Asset Store, Unreal Marketplace | “Free” etiketi ticari kullanım izni anlamına gelmez; asset bazında EULA kontrolü. |
| NPC/insan karakterleri ve animasyon | Sketchfab, Mixamo (animasyon), Unity Asset Store, Unreal Marketplace | Mixamo lisans koşulları, karakter kaynağı lisansı ve oyun içine dağıtım hakları kontrol edilir. |
| Polis/ambulans/itfaiye | Sketchfab, CGTrader, TurboSquid, Unity/Unreal mağazaları | Kurumsal işaretler/armalar için özgün kurgusal kaplama tercih edilir; ticari hak kontrolü. |
| Eşyalar, mobilya, yemek, market rafı | Sketchfab, CGTrader, Unity Asset Store | Asset lisansıyla birlikte texture ve alt varlık hakları incelenir. |
| UI ikonları, sesler, ambience | Kenney, OpenGameArt, Freesound, Unity/Unreal mağazaları | CC0/CC-BY/özel lisans ayrımı yapılır; attribution gereksinimleri kaydedilir. |

- Kaynak önerileri: Sketchfab (asset bazlı lisans filtreleri), TurboSquid, CGTrader, Unity Asset Store, Unreal Engine Marketplace/Fab, Kenney, OpenGameArt, Mixamo.
- Lisans sınıflandırması asset kayıtlarında **Ücretsiz—ticari kullanıma izinli**, **Ücretsiz—attribution gerekli**, **Ücretli—ticari lisans**, **Kullanılamaz/izin belirsiz** olarak tutulur.
- Lisansları kesin doğrulanmadan hiçbir asset “ticari kullanıma uygundur” diye işaretlenmez.

## 13. Üretim aşamaları / öncelik

1. **MVP (şu anki prototipi sağlamlaştır):** karakter kontrolü, şehir çekirdeği, HUD, kayıt, basit araç ve kurye görevi.
2. **Aşama 2:** mağaza/ev içi etkileşim, NPC diyalog şablonları, taksi/otobüs ve görev panosu.
3. **Aşama 3:** ekonomi, arkadaşlık, veresiye, fatura, ihtiyaç ve ev dekorasyonu.
4. **Aşama 4:** acil servis olayları, soyut aranma seviyesi, şehir olayları ve görev varyasyonları.
5. **Aşama 5:** animasyon genişletme, LOD/streaming, asset entegrasyonu ve hedef cihaz profillemesi.
6. Her aşama için test: Android export, açılış, ekran yönü, touch UI, kayıt/yükleme, bellek ve uzun süreli FPS.

## 14. Kabul kriterleri

- Oyuncu Android cihazda yatay ekranla açılır ve HUD düğmeleri dokunmayla yanıt verir.
- Kaydet/yükle temel oyuncu ve görev state’ini korur.
- Etkileşimli işletmelerin ve evlerin en az birer prototip iç mekân akışı bulunur.
- NPC diyalogları kişilik ve ilişki değişkenlerine göre farklılaşır.
- Trafik ve acil servis olayları görev/şehir olayları olarak test edilebilir.
- Düşük grafik profili ağır efektleri kapatır ve uzak nesne/NPC maliyetini düşürür.
- Üçüncü taraf asset’lerin her biri asset ledger’da kaynak, lisans ve attribution durumuyla kayıtlıdır.
- Hedef tablet üzerinde gerçek FPS, bellek ve ısınma ölçümleri ayrı test raporuyla eklenir.
