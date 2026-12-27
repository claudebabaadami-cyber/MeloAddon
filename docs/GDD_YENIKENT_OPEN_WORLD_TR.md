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


## 15. Oyuncu deneyimi, döngüler ve ilerleme

### 15.1 Ana oynanış döngüsü
1. Oyuncu mahallede dolaşır, NPC/işletme/iş panosundan etkinlik seçer.
2. Görev amacı HUD ve mini haritada görünür; oyuncu yürüyerek veya uygun araçla hedefe gider.
3. Görev, diyalog ya da bağlamsal etkileşimle ilerler; alternatif çözümler varsa seçim sunulur.
4. Tamamlanma ekranı ödül, gider, ilişki değişimi ve görev sonucunu açıklar.
5. Para/itibar/arkadaşlık/ev geliştirme ilerlemesi kaydedilir; yeni içerik açılabilir.

### 15.2 Günlük yaşam döngüsü
- Sabah: oyun saati, hava ve günlük görevler; evden çıkış.
- Gün: çalışma, teslimat, alışveriş, toplu taşıma ve sosyal etkileşim.
- Akşam: faturaları kontrol, yemek/ev işleri, arkadaşlık etkinliği.
- Gece: uyku ve enerji yenileme. Saat akışı hızlandırılmış oyun içi zaman olarak uygulanır; gerçek dünya saatine bağlı değildir.
- İhtiyaçlar oyuncuyu cezalandırmak için aşırı hızlı azalmaz. HUD düşük seviyelerde uyarı verir, başarısızlık yerine yumuşak debuff ve kolay toparlanma tercih edilir.

### 15.3 İlerleme metrikleri
- Para: görev ve işletme işlemleriyle artar/azalır.
- Mahalle itibarı: yardım/iş görevleri ve pozitif sosyal eylemlerle artar.
- Arkadaşlık: NPC bazında 0–100.
- Ev seviyesi: temel → döşenmiş → geliştirilmiş; yalnız kozmetik/konfor ve kayıt noktası faydaları.
- Görev geçmişi: tamamlanan, başarısız ve vazgeçilen görevler; yeniden oynanabilir görevler cooldown ile.

## 16. Sistem şartnameleri ve kabul testleri

Her sistem için aşağıdaki davranış sözleşmesi tasarım hedefidir. Kod tarafında sistem tamamlandığında coverage dosyası ayrıca güncellenir.

### 16.1 Oyuncu kontrol sistemi
- Durumlar: Idle, Walk, Run, Jump, Fall, Land, Climb, Sit, Interact, Stunned, Recover.
- Girdi: sanal joystick, kamera sürükleme, jump/run/interact/context.
- Öncelik: menü açıkken dünya girdisi kilitlenir; araç içindeyken yaya kontrolü devre dışıdır; etkileşim animasyonu sırasında eylem spam’i engellenir.
- Kabul: joystick çapraz hareketi normalize edilir; kamera hassasiyeti ayarlanabilir; menü açılıp kapanınca input doğru geri döner; save/load oyuncu konumunu ve temel state'i korur.

### 16.2 Etkileşim sistemi
- Her etkileşimli nesne InteractionDefinition içerir: id, görünen ad, etkileşim mesafesi, koşullar, action, sonuç, UI metni.
- En yakın uygun nesne seçilir; UI kısa eylem adı ve mesafeyi gösterir.
- Uygun olmayan koşulda neden açıklanır (yetersiz para, kapalı işletme, araç hareket ediyor).
- Kabul: aynı anda yalnız bir etkileşim menüsü; menü kapatıldığında input restore; işlem başına tek sonuç/ödeme.

### 16.3 Araç sistemi
- Araç sınıfları: compact, classic_sedan, sport, hatchback, minibus, bus, taxi, police, ambulance, fire_engine.
- VehicleDefinition alanları: id, class, display_name, mass, max_speed, acceleration, brake_strength, steering_response, grip, durability, fuel_capacity_optional, price, repair_cost, mesh_scene, audio_profile, seat_count, unlock_condition.
- Mobil arcade sürüşte hız yüksekken direksiyon etkisi yumuşar; gaz ve fren ayrı; el freni yalnız kontrollü oyun içi manevra.
- Araç durumları: Parked, Entering, Driving, Exiting, Damaged, Stored.
- Kabul: giriş/çıkış sadece araç dururken; sürücü kontrolü tek instance'a bağlı; kondisyon sıfıra yaklaşınca araç yavaşlar ve garaj onarımı kullanılabilir; araç ve garaj state'i save/load'da korunur.
- Araç hasarı görsel/istatistiksel, grafik olmayan sunumla sınırlıdır.

### 16.4 NPC AI ve sosyal sistem
- NPC state: Idle, WalkToRoutine, Work, Talk, React, FleeEvent, Help, Rest.
- Profile alanları: id, display_name, role, personality, home_zone, work_zone, schedule, trust, friendship, needs, dialogue_tags.
- Yakın NPC: sınırlı NavigationAgent3D; uzak NPC: soyut rutin simülasyonu. Mobil bütçe dolduğunda düşük öncelikli NPC tick'i seyrekleştirilir.
- Diyalog yanıtı kişilik + ilişki + görev etiketi + oyun zamanı koşullarına göre seçilir. Aynı satırın arka arkaya tekrarı önlenir.
- Kabul: yardımsever karakter yardım teklifine daha yüksek olasılıkla olumlu yanıt verir; şüpheci karakter telefon isteğinde ek soru veya red sunabilir; arkadaşlık değerleri 0–100 aralığında clamp edilir.

### 16.5 Ekonomi ve borç
- EconomyItem alanları: id, name, category, base_price, shop_tags, consumable, hunger_delta, thirst_delta, energy_delta, stock_policy.
- Satın alma atomik işlem: önce bakiye/stock kontrolü; sonra bakiye düşürme ve envanter ekleme. Başarısız işlemde para ve envanter değişmez.
- Veresiye kaydı: creditor_npc, principal, due_day, trust_at_issue, payment_history, status. Ödeme tutarı borçtan fazla olamaz; vade geçtiğinde kademeli hatırlatma, ilişki etkisi ve görev çözümü sunulur.
- Fatura: water_usage, electricity_usage, period_start, due_day, amount, status. Kullanım maliyeti tasarım tablolarından hesaplanır; gecikmede önce UI uyarısı, sonra sınırlı oyun içi hizmet kısıtı; ödeme yapıldığında normale döner.
- Kabul: alışveriş/borç/fatura ve save-load işlemleri tekrar çalıştırıldığında mükerrer tahsilat üretmez.

### 16.6 İhtiyaç, hava ve ev yaşamı
- Need state: hunger, thirst, energy, comfort, cold; değer aralığı 0–100.
- İhtiyaçlar zamanla yavaş değişir; 20 altı uyarı, 10 altı yumuşak etkiler. Ekranda görsel/ikon uyarısı.
- Yemek tarifleri RecipeDefinition: id, ingredient_ids, duration, hunger_delta, thirst_delta, energy_delta, output_item.
- Ev eylemleri: sleep, wash, cook, wardrobe, TV, storage, bill_board, furniture.
- Hava state: temperature_band, rain_intensity, wind_level, time_of_day. Üşüme yalnız oyun içi hafif etki; gerçek sağlık tavsiyesi/ilaç içeriği yok.
- Kabul: eylemler yalnız uygun noktada; gerekli malzeme yoksa işlem başlamaz; uyuma oyun saatini ilerletir ve enerji toparlar.

### 16.7 Görev sistemi
- MissionDefinition: id, title, summary, start_condition, objective_list, success_condition, fail_condition, rewards, reputation_delta, friendship_delta, repeat_policy, safe_solution_tags.
- Objective türleri: GoTo, Talk, Interact, Deliver, Collect, Pay, Wait, Choose.
- Durum geçişleri: Available → Active → Completed/Failed/Abandoned; objective ilerlemesi kaydedilir.
- Görev vazgeçirme UI onayı ister; tekrar oynanabilir görevlerde cooldown gösterilir.
- Kabul: her görev hedefinin HUD ve haritada doğru görünmesi; ödülün yalnız bir kez verilmesi; uygulama kapanıp açılınca progress restore edilmesi.

### 16.8 Acil servis ve kurmaca şehir olayları
- Dispatcher olay kaydı: event_id, category, priority, target, assigned_unit, state, created_at_game_time, resolved_at_game_time.
- Olay state: Queued → Dispatched → OnScene → Resolving → Resolved/Cancelled.
- Ambulans/itfaiye akışları grafik olmayan durum efektleriyle ve güvenli yardım görevleri olarak tasarlanır; oyuncu olay alanını güvenli tutma, yardım çağırma veya görevliye bilgi verme seçeneklerine sahip olur.
- Aranma seviyesi bir şehir olay parametresidir; silah kullanımı, saldırı veya gerçekçi kaçış yöntemleri için rehberlik/öğretici sunulmaz.
- Kabul: dispatcher aynı olaya iki kez ödül/sonuç uygulamaz; iptal ve kapanış kayıt altına alınır.

## 17. Görev kataloğu — ilk oynanabilir mahalle

| ID | Görev adı | Başlangıç | Amaçlar | Ödül/sonuç |
|---|---|---|---|---|
| M01 | Mahalleye Hoş Geldin | Oyuncu evi | Esnafla tanış, marketten temel ürün al, eve dön | başlangıç parası, mahalle rehberi |
| M02 | Rafları Düzenle | Market | İşaretli raf alanlarına git ve düzenleme etkileşimlerini tamamla | para, esnaf arkadaşlığı |
| M03 | Zurna Dürüm Teslimatı | Dürümcü | Siparişi al, güvenli rota ile müşteriye götür | para, teslimat XP/itibar |
| M04 | Kayıp Telefon | Meydan NPC | Tanıklarla konuş, telefon işaretini bul, sahibine teslim et | para, arkadaşlık |
| M05 | Fatura Günü | Oyuncu evi | Fatura panosunu kontrol et ve ödeme/erteleme seçimini yap | sosyal/ekonomi sonucu |
| M06 | Otobüsle Çarşı | Durak | Hat seç, durak hedefiyle seyahat et, çarşıda in | ulaşım öğreticisi |
| M07 | Komşuya Yardım | Konut mahallesi | Malzeme al, komşunun ev eylem noktasına götür | arkadaşlık, itibar |
| M08 | Güvenli Şehir Etkinliği | Belediye/dispatcher | Olay alanına git, NPC'ye yardım et veya ekibi bilgilendir | şehir itibarı |
| M09 | Garaj Kontrolü | Garaj | Araç kondisyonunu incele, gerekiyorsa onarım satın al | araç bakım öğreticisi |
| M10 | Akşam Rutini | Oyuncu evi | Yemek hazırla, el yıka, uyku noktasında günü bitir | enerji ve günlük kayıt |

Görev metinleri kısa, anlaşılır ve Türkçe olmalıdır. Ödüller dengeleme testinden sonra Economy tablosuna alınır; bu tabloda belirtilen ödül tipleri nihai sabit fiyat değildir.

## 18. UI ekranları ve kullanıcı akışları

- **Ana HUD:** mini harita, görev metni, oyun saati, para, ihtiyaç göstergeleri, etkileşim prompt'u.
- **Durak/seyahat:** hat veya hedef listesi → ücret onayı → seyahat → varış mesajı. Ücret onaydan önce alınmaz.
- **Market:** kategori → ürün → adet → toplam fiyat → satın al → envanter sonucu. Yetersiz bakiye durumunda satın alma engellenir.
- **Envanter:** item listesi, adet, kullan/equip/drop (drop yalnız güvenli ve desteklenen item'lerde). Consumable kullanımı adet azaltır.
- **Ev:** eylem listesi, dekor mağazası, mobilya slotu, depolama ve fatura panosu.
- **Garaj:** sahip olunan araç → seç → sakla/çıkar/onar → durum ve maliyet teyidi.
- **Diyalog:** NPC adı/portre placeholder → seçenekler → yanıt → ilişki/quest etkisi → kapat.
- **Görev panosu:** görev kartı → detay/ödül/koşul → kabul veya vazgeçme.
- **Ayarlar:** grafik, FPS sınırı, kamera hassasiyeti, UI ölçeği, ses, altyazı, efekt azaltma, kamera sarsıntısı, renk dostu göstergeler.
- Tüm ekranlarda Android geri tuşu/kapama eylemi aynı UI stack davranışıyla menüyü kapatır; açık menü sırasında oyun girdileri kilitlenir.

## 19. Veri modeli, save ve sürüm geçişi

- SaveRoot: save_version, game_time, player, wallet, needs, inventory, home, vehicles, missions, relationships, debts, bills, world_events, settings.
- Her kaydedilen entity kararlı string ID taşır; sahne içi instance ID kayda yazılmaz.
- SaveManager yazım öncesi snapshot alır, geçici dosyaya yazar, doğrular ve ardından ana save'e geçirir; hatalı save yüklenemezse kullanıcıya açıklama ve önceki sağlam snapshot seçeneği sunulur.
- Migration: save_version eskiyse ardışık migration fonksiyonları çalışır; yeni alanlar varsayılanla eklenir, bilinmeyen alanlar korunur.
- Autosave: görev tamamlanması, ev/garaj etkileşimi, oyun günü kapanışı gibi güvenli checkpoint'lerde; mobilde her frame kayıt yapılmaz.
- Kabul: kaydet/yükle para, envanter, görev, ilişkiler, ev ve araçta tutarlılık; migration testleri eski save örnekleriyle.

## 20. İçerik, asset üretim ve lisans iş akışı

1. Asset ihtiyacı (kategori, sahne, bütçe, mobil hedef) backlog'a açılır.
2. Kaynak sayfasında lisans türü ve ticari/Android/redistribution şartları incelenir.
3. Asset ledger'a URL, creator, license evidence, attribution ve karar girilir.
4. Model glTF/GLB olarak import edilir; ölçü, pivot, collision, texture ve LOD kontrol edilir.
5. Android profillerinde memory, draw call ve görsel kalite kontrol edilir.
6. Hakları belirsiz, markalı veya redistribution izni olmayan asset projeye alınmaz.
7. Her release için lisans envanteri dışa aktarılır ve attribution ekranı gerekiyorsa eklenir.

## 21. Mobil performans bütçesi ve cihaz testi

- Hedef: düşük profil 30 FPS, orta 45 FPS, yüksek 60 FPS; yalnız hedef cihaz ölçümüyle doğrulanır.
- Tasarım bütçesi başlangıç varsayımı: yakında aktif NPC üst sınırı 20; görünür araç üst sınırı 8; aynı anda aktif acil servis birimi üst sınırı 3; aktif mahalle hücresi oyuncu çevresindeki 3×3 küme. Bunlar profiler sonucuna göre ayarlanabilir, kesin donanım garantisi değildir.
- Her entity türü için LOD mesafeleri, tick aralığı ve pooling davranışı test senaryosunda kaydedilir.
- QA cihaz matrisi: düşük/orta/yüksek Android cihaz sınıfları; çözünürlük, RAM, GPU, OS sürümü, FPS, frametime, bellek, sıcaklık ve crash sonucu raporlanır.
- Uzun oturum testi: en az 30 dakika şehir dolaşımı, araç kullanımı, mağaza/menü açma, save/load ve şehir olayları.
- Release kapısı: crash blocker yok, save/load veri kaybı yok, tüm kritik görevler tamamlanabilir, performans hedefleri cihaz bazında raporlanmış.

## 22. Açık kararlar ve içerik kapsamı

- Şehir ve mahalle isimleri, bina cepheleri ve kurum logoları özgün/kurgusal kalır; gerçek işletme logoları yalnız gerekli izin/lisans mevcutsa kullanılabilir.
- Ekonomi fiyatları, görev ödülleri, oyun saati hızı ve ihtiyaç tüketim oranları prototip playtest ile dengelenir.
- İlk sürüm tek oynanabilir mahalle; yeni bölgeler, çok katlı girilebilir binalar ve geniş trafik ikinci içerik fazıdır.
- Çok oyunculu çevrimiçi mod, gerçek para işlemleri, kullanıcı hesabı ve canlı servis bu GDD kapsamına dahil değildir.
- Silah/şiddet sistemleri gerçekçi kullanma talimatı ve grafik tasvir olmadan; odak gücü saldırı yerine UI/etkileşim desteği olarak kalır.

## 23. GDD tamlık kontrol listesi
- [x] Ürün vizyonu, platform ve hedef performans
- [x] Şehir bölgeleri, işletmeler ve iç mekân akışları
- [x] Araç sınıfları, mobil sürüş ve araç state'leri
- [x] Kurmaca wanted/şehir olayları ve acil servis akışları
- [x] Oyuncu state machine, hareket, ihtiyaç ve etkileşim
- [x] NPC profili, rutin, diyalog ve ilişki davranışları
- [x] Ekonomi, veresiye, faturalar ve alışveriş işlem kuralları
- [x] Ev yaşamı, tarif/ürün ve hava durumu kuralları
- [x] Görev state machine ve ilk mahalle görev kataloğu
- [x] UI ekranları, mobil kontroller ve erişilebilirlik
- [x] Godot mimarisi, data schema, save/migration
- [x] Asset kaynakları, lisans envanteri ve import workflow
- [x] Performans bütçesi, QA cihaz matrisi ve release gate
- [x] Açık kapsam kararları ve güvenli sunum ilkeleri

**GDD doküman durumu:** Tasarım ve teknik spesifikasyon kapsamı tamamlandı. Bu checklist dokümanın bölümlerinin yazılmış olduğunu ifade eder; oyundaki uygulama, cihaz testleri ve asset lisans onayı ayrı coverage/QA belgelerinde izlenir.
