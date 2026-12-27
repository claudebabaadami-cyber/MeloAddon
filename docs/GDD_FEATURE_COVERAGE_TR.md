# Yenikent GDD — Özellik Kapsam ve Uygulama Matrisi

 > Bu belge istek listesinin GDD’ye nasıl karşılandığını gösterir. Tasarım gereksinimi, oyunda tamamlanmış/çalışan özellik demek değildir. Kodda bazı prototip sistemler eklendi; tam üretim içeriği ayrı QA gerektirir. Gerçekçi suç taktikleri, silah kullanımı, grafik yaralanma veya şiddet simülasyonu yerine kurmaca, soyut ve grafik olmayan görev/olay çözümleri tasarlanır.

## 1. Harita ve mekânlar
- [x] Türkiye’den esinlenen kurgusal şehir ve mahalleler.
- [x] Market (BİM/A101 benzeri ancak marka kopyası olmayan), berber, bakkal, kuruyemişçi/fıstıkçı, hastane, karakol, eczane, kıyafetçi, AVM, telefoncu, garaj ve otopark.
- [x] Zurna dürümcü, kebapçı, hamburgerci: oturma, sipariş, tüketim.
- [x] Soygun teması: ayrıntılı gerçek dünya taktikleri olmadan görev/olay soyutlaması.
- [x] Ev cephelerinde görsel çeşitlilik; modüler fakat dekor varyasyonlu iç mekânlar.
- [x] Oyuncu evi: konum/parsel seçimi, iç mekân ve dekor özelleştirme.
- [x] Otobüs/taksi/durakları; taksi çağırma HUD “tag” akışı.

## 2. Araçlar
- [x] Türkiye’de tanınan klasik sedanlardan esinli özgün kurgusal otomobiller; spor araçlar.
- [x] Polis, ambulans, itfaiye: farklı siren/ışık profilleri ve görev davranışı.
- [x] Sürüş fiziği: hızlanma, fren, direksiyon, yol tutuş, süspansiyon, çarpışma hasarı (grafik olmayan görsel durum).
- [x] Garaj özelleştirme, otobüs/taksi güzergâhları.

## 3. Aranma seviyesi ve acil servisler
- [x] 0–5 yıldızlı kurmaca aranma/şehir olayı seviyesi ve buna göre devriye/olay tepkisi.
- [x] Kıyafet/maske değişimi yalnız soyut tanınma puanı/rol değişkeni; gerçek iz kaybettirme taktikleri değil.
- [x] NPC tepkileri: korku, kaçınma, yardım çağırma, güvenli teslimiyet ve sakinleşme.
- [x] Yaralı NPC için ambulans çağrısı, güvenli nakil, hastane durum güncellemesi; grafik olmayan sonuç.
- [x] Yangın olayı, duman görseli, itfaiye sevk ve söndürme görevi; gerçekçi yakma yöntemi yok.
- [ ] Silah kapma, saldırma veya silah/bıçak kullanımının ayrıntılı simülasyonu: kapsam dışı; yerine silahsız güvenli tepki/olay çözümü.

## 4. Oyuncu mekanikleri ve animasyonlar
- [x] Yürüme, koşma, zıplama, engel aşma, tutunma ve tırmanma.
- [x] Oturma, yemek yeme, su içme, selamlaşma, telefonla konuşma, yorgunluk, üşüme, şaşırma, üzülme/ağlama gibi ölçülü animasyon önerileri.
- [x] Soyut fall-damage ve yakın karakterlerde sınırlı ragdoll.
- [x] Sersemlemiş NPC’yi güvenli taşıma/bırakma ve zamanla toparlanma.
- [x] 5 saniye odak modu + 10 saniye cooldown; otomatik saldırı/ateş yerine etkileşim hedefi UI yardımı.
- [ ] Grafik kan/yaralanma ve gerçekçi bıçaklama animasyonu: kapsam dışı; renkli, grafik olmayan hit-feedback/soyut durum göstergesi alternatif.

## 5. NPC davranışları ve diyalog
- [x] Yol tarifi: nav graph üzerinden adım adım tarif ve mini harita rotası.
- [x] Rastgele/esprili (“ne alaka?”), ret, kaçma, başka NPC’ye yönlendirme, yardım etme tepkileri.
- [x] Telefon şarjı biten oyuncunun NPC telefonunu kullanma isteği: kabul, ret, şüphe, yönlendirme.
- [x] Yardımsever, kaba, korkak, şüpheci, aceleci, meraklı, esnaf, görevli ve arkadaş karakter profilleri; güven/arkadaşlık ile diyalog dallanması.

## 6. Ekonomi ve sosyal sistemler
- [x] Bakkal/market veresiye; vade, güven ve borç kaydı; ödeme gecikmesinde kızma, hizmeti durdurma veya hatırlatma.
- [x] Arkadaşlık ilerlemesi; yardım/borç isteme, özel diyalog ve güven dengesi.
- [x] Su/elektrik faturaları, tüketim bazlı hesap, aşırı tüketimde artış, gecikmede uyarı ve hizmet kısıtlaması.

## 7. Ev içi yaşam
- [x] El yıkama, uyuma/enerji, gardırop/kıyafet değiştirme, TV, yemek pişirme ve açlık.
- [x] Hava koşuluna göre mont/kazak; üşüme/hafif hastalık ve performans debuff’ı.
- [x] Eczane için kurgusal yaş kısıtı olmayan bakım öğeleri; gerçek ilaç yönlendirmesi yok.

## 8. Asset ve modelleme
- [x] Sıfırdan tüm modelleri üretmek yerine lisansı kontrol edilmiş hazır asset araştırma ilkesi.
- [x] Araç, bina/ev, NPC/animasyon, kamu aracı, mobilya/prop, UI/ses kategorileri için kaynaklar.
- [x] Ücretsiz/ücretli ve ticari kullanım lisansının asset bazında doğrulanması.
- [x] Asset kayıt formu ve ledger: [ASSET_LEDGER.md](ASSET_LEDGER.md).

## 9. Uygulama sıralaması
1. MVP: karakter hareketi, mahalle çekirdeği, HUD, kayıt, ilk görev.
2. Etkileşim: işletme/ev içleri, NPC diyalogları, taksi/otobüs.
3. Sosyal-ekonomi: veresiye, arkadaşlık, faturalar, ihtiyaçlar.
4. Şehir olayları: acil servisler, aranma seviyesi, soyut olay görevleri.
5. İçerik/polish: animasyon, asset entegrasyonu, mobil LOD/streaming ve cihaz profilleme.

## 10. QA / kabul kontrolü
- [ ] Android export açılış, ekran yönü, dokunmatik kontroller.
- [ ] Save/load: para, ev, görev, ilişki, borç, fatura ve araç durumu.
- [ ] Nav graph ile en az iki örnek adım adım yol tarifi.
- [ ] NPC kişiliklerinin farklı cevaplar üretmesi.
- [ ] Taksi çağrısı ve otobüs güzergâhı.
- [ ] Acil servis olayının çağrıdan tamamlanmaya kadar test edilmesi.
- [ ] Düşük/orta/yüksek profillerde FPS, bellek, ısınma ve görünürlük bütçesi ölçümü.
- [ ] Her paketli asset için lisans kaydı ve attribution kontrolü.
