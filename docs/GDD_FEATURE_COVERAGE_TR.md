# Yenikent GDD — Özellik Kapsam ve Gerçek Uygulama Durumu

Bu dosya kod incelemesine göre mevcut depo durumunu belirtir; tasarım belgesinde yazılması, özelliğin oyunda tamamlanmış olduğu anlamına gelmez. `docs/GDD_YENIKENT_OPEN_WORLD_TR.md` tasarım/teknik şartname dokümanı bölümleri, sistem şartnameleri, görev kataloğu, veri modeli, QA kriterleri ve tamlık kontrol listesiyle tamamlandı. Bu yalnız GDD dokümanının tamamlandığını bildirir; oyun uygulama durumu aşağıdaki maddelerle ayrı izlenir.

**Durum etiketleri:** [x] temel işlev kodda mevcut • [~] prototip/eksik davranış • [ ] uygulanmadı veya doğrulanmadı • [—] kapsam dışı/güvenli soyut alternatif.

## 1. Harita ve mekânlar
- [x] Prosedürel kurgusal Yenikent yol ızgarası, sahil parçası, ağaç ve sokak lambası örnekleri.
- [x] Etkileşim noktası olarak market/bakkal, dürüm, berber, oyuncu evi, kıyafetçi, kafe ve oto garajı.
- [~] Kuruyemişçi, telefoncu, eczane, hastane, karakol, itfaiye, banka, AVM, otopark, otobüs/taksi durağı ve farklı ev türleri dış mekân işaretleri; iç mekân/özgün görev akışları tamamlanmış değil.
- [~] Market, telefon aksesuarı, araç galerisi, kıyafet ve dekor alışveriş ekranları; ürün modelleri, kasiyer NPC ve ayrıntılı stok yönetimi yok.
- [x] Satın alınan yiyecek/içecekler envanterde tutulur; envanterden kullanıldığında açlık/susuzluk değerleri artar.
- [~] Oyuncu evine geçiş ve tek genel oda; farklı ev tiplerine özel iç sahneler, oda/parsel seçimi, duvar boyası ve mobilya yerleştirme düzenleme modu eksik.
- [~] Ev mobilyaları basit kutu mesh'leriyle yerleştirilir; yüksek kaliteli asset/animasyon değil.
- [~] Otobüs hatları arasında ücretli hedef seçimi; gerçek otobüs modeli, spline rota, durak zaman çizelgesi, biniş/iniş animasyonu yok.
- [~] TAG çağrısında basit sarı taksi mesh'i oyuncuya doğru hareket eder ve hedef seçimi/ücret akışı vardır; fiziksel sürüş/çarpışma, yolcu bindirme animasyonu ve gerçek rota navigasyonu yok.

## 2. Araçlar
- [~] Sürülebilir tek kurgusal araç gövdesi; sedan/hatchback/minibüs/scooter seçiminde temel ölçü değişimi. Ayrı model, tekerlek, ses, süspansiyon, VehicleBody3D sürüş fiziği yok.
- [~] İvme, yön, yavaşlama ve duvara temasla basit araç kondisyon azalması; kapsamlı çarpışma/hasar modellemesi yok.
- [x] Garajda aracı gizleyip geri çıkarma, sahip olunan araç türünü seçme ve kondisyonu ücret karşılığı onarma için kod akışı.
- [~] Polis/ambulans/itfaiye görselleri statik blok prototip; siren sesleri, ışık animasyonu, sürüş/dispatch AI yok.

## 3. Şehir olayları ve acil servis
- [~] Aranma göstergesi 0–5 arası ve zamanla azalan soyut kurmaca şehir olayı.
- [~] Olay başladığında yakın NPC'ler kısa süreli uzaklaşma davranışı; polis takibi, devriye AI veya yakalama döngüsü yok.
- [~] Dispatcher çağrı, hedef işaretçisi, olay yerine varış ve çözülme aşamaları; ekip araçları hedefe fiziksel hareket etmez.
- [~] Polis memuru, doktor ve itfaiyeci NPC'leri sahnede ayırt edilebilir basit üniforma/aksesuarlarla bulunur ve rol bazlı etkileşim sunar. Polis bilgilendirme diyalogu; doktor ₺80 karşılığında enerji/üşüme/hastalık göstergelerini iyileştirir; itfaiyeci NPC etkileşimi soyut itfaiye dispatch/tatbikatını başlatır. Tam rig/animasyon, polis devriyesi, doktor NPC'lerin hasta taşıması ve yangının gerçek simülasyonu hâlâ eksiktir.
- [~] Ambulans/itfaiye servis araçları hedefe yönelip soyut olay çözüm döngüsü çalıştırır; NPC sağlık durumu, gerçek nakil ve görsel yangın/duman/söndürme döngüsü eksiktir.
- [—] Silah kullanımı, bıçaklama, grafik yaralanma veya gerçekçi saldırı/kaçış taktikleri; bunun yerine güvenli, soyut şehir olayı ve NPC tepki sistemi hedeflenir.

## 4. Oyuncu ve animasyon
- [x] Yürüme, koşma, zıplama ve üçüncü şahıs kamera kontrolü.
- [~] Hareket esnasında basit görsel salınım/bob ve selam/telefon/şaşırma/yorgunluk/üzüntü için kısa gövde pozu; yürüyüş/koşu için rig ve animasyon klipleri yok.
- [~] Tırmanma düğmesi kısa yukarı hareket verir; vault, tutunma noktası ve engel aşma sistemi yok.
- [~] Kıyafet renk presetleri ve berberde temel saç şekli görsel değişimi; gerçek saç/giysi mesh ve rig yok.
- [~] Uyuma, yemek, TV, el yıkama, selamlaşma gibi eylemler durum/mesaj tabanlı; gerçek animasyonların çoğu eksik.
- [ ] Ragdoll, düşme hasarı, sersemleme, güvenli taşıma/bırakma ve toparlanma.
- [~] Odak/cooldown sayaçları; aim-assist hedef açı/mesafe/görüş hesaplaması yok.

## 5. NPC ve diyalog
- [x] NPC'lerle sohbet, yol tarifi, telefon rica etme, yardım ve vedalaşma seçenekleri.
- [~] Polis memuru, doktor ve itfaiyeci hizmet NPC'leri; temel rol etkileşimi var, tam servis rutinleri/animasyonları yok.
- [~] Kişilik türlerine göre diyalog varyantları ve arkadaşlık puanının artması; veri tabanlı dallı diyalog editörü yok.
- [~] NPC'ler hedefli yerel gezinme, ev/çevre sınırı ve şehir olayı sırasında uzaklaşma davranışı; NavigationAgent3D, trafik, günlük rutinler ve kalabalık AI yok.
- [~] Yol tarifi metinleri sabit/örnek; nav graph üzerinden gerçek rota ve mini haritada rota çizimi yok.
- [ ] NPC görevleri, esnaf/işçi görev profilleri ve telefon şarjı bitmesi olayının tam durum akışı.

## 6. Ekonomi ve sosyal yaşam
- [x] Oyun parası, temel ürün satın alımı ve envanter sayımı.
- [x] 10 sivil iş türü: kurye, mahalle temizliği, market raf düzeni, kütüphane kitap teslimi, eczane paket taşıma, otobüs durağı bilgilendirme, kafe sipariş teslimi, park bakım desteği, mahalle yönlendirme ve ev eşyası taşıma. Sabit hedef konumları, işe göre ödül ve aktif görev varken ikinci görevi başlatmayı engelleme.
- [~] Veresiye, borç, arkadaşlık, su/elektrik tüketimi ve fatura sayaçları; vade hatırlatmaları, NPC'nin ziyaret etmesi ve kademeli hizmet kesintisi tam değil.
- [~] Envanter, görev ilerlemesi ve aktif hedef, araç sahipliği/model/kondisyon/garaj saklama, mobilya, borç/fatura ve ev içi/dış konum ConfigFile kaydında; kayıt şeması sürüm 2 metadata, değer sınırlandırma ve eski sürüme varsayılanlarla migration eklendi. Dispatcher olayları, taxi yolculuğu ve tüm dünya durumları kaydedilmiyor.
- [x] Araç modelini kayıt yüklerken seçmek kondisyonu sıfırlamaz; kayıtlı araç kondisyonu 0–100 aralığında geri yüklenir.
- [x] Oyuncu kaydı yüklenirken para 0–999.999.999, ihtiyaçlar 0–100, oyun saati 0–24 ve görünüm indeksleri geçerli aralığa sınırlandırılır; bozuk/elle değiştirilmiş değerlerin HUD/oyun akışını bozması azaltılır.

## 7. Ev yaşamı / hava
- [x] Açlık, susuzluk, enerji; marketten tüketim artışı, uyuma, yemek pişirme, el yıkama ve TV sayaçları.
- [~] Yağmur partikül prototipi, gün/gece ışık değişimi, üşüme ve hastalık göstergeleri; ses, sıcaklık simülasyonu ve giyim etkisi ayrıntıları eksik.
- [~] Eczane/hastane etkileşimleri göstergeleri azaltır; gerçek NPC sağlık hizmeti döngüsü yok.

## 8. UI / mobil / asset
- [~] Dokunmatik hareket/kamera ve aksiyon butonları; ekran boyutuna göre HUD/mini harita/buton ölçekleme eklendi. Anchor tabanlı responsive tasarım, joystick özelleştirme ve buton opaklığı ayarı yok.
- [x] Grafik profili ve FPS üst sınırı ayarı; cihaz bazlı performans ölçümü/ısıl test yapılmadı.
- [~] Canlı mini harita yol ızgarası, oyuncu noktası ve aktif görev/hedef çizgisi; navigasyon graph'ı, harita ikonları, zoom ve duraklar yok.
- [ ] Dışarıdan lisanslı 3D karakter, araç, bina, mobilya, animasyon ve ses asset'lerinin oyuna entegrasyonu.
- [~] Dokümanda asset kaynak kategorileri ve lisans doğrulama prensibi mevcut; her asset için gerçek ledger kaydı henüz yapılmış değil.

## 9. QA / kabul
- [~] GitHub Actions üzerinden Android ARM64 debug APK export pipeline'ı mevcut.
- [ ] Son commit'in APK derlemesi başarıyla tamamlandı mı: Actions sonucu bekleniyor/teyit edilmeli.
- [ ] APK'nın gerçek Android telefonda açılış, dokunmatik, ekran yerleşimi ve oynanış testi.
- [ ] Save/load regresyon testi, tüm etkileşim menüleri ve görevlerin uçtan uca kontrolü.
- [ ] Düşük/orta/yüksek cihazlarda FPS, bellek, ısınma ve uzun süreli kararlılık ölçümü.

**Özet:** Repo şu anda Godot tabanlı, Android export pipeline'ı bulunan oynanabilir şehir prototipidir. Bu, GDD'deki tam üretim kapsamıyla aynı değildir. Gerçek cihaz QA ve kapsamlı animasyon/AI/araç/iç mekân çalışmaları gereklidir.
