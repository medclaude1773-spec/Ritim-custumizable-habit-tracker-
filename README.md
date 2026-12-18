# Ritim

Türkçe günlük planlayıcı ve alışkanlık takip uygulaması. Android 8 veya üzeri sürümlerde çalışır. Kayıtlar cihazda saklanır. Uygulama bir kullanıcı hesabına ihtiyaç duymaz.

## Kullanım

- **Bugün** ekranında görev ekleyin, sayaç başlatın veya süreyi dakika olarak girin.
- **Hafta** ekranında kutuya dokunarak o tarihin görevlerini görün.
- **Takip** ekranında günlük alışkanlıkları işaretleyin.
- **Çalışma** ekranında konu ve süre ekleyin. Takvimdeki süreli işler de burada toplanır. Spor, eğitim, toplantı, rutin ve katılım kayıtları ayrı tutulur. Bir başlığı açıkça çalışmaya dahil etmek için “Çalışma · ” ile başlatın.
- **Fiziksel gelişim** ekranında ölçümleri ve gelişim fotoğraflarını takip edin.
- **Ayarlar** ekranında JSON takvimi içe aktarın ve kayıtlarınızı yedekleyin.

Takvim dizisindeki her satır tarih, başlık, yerel saat aralığı, dakika, hareketler ve katılım işaretinden oluşur. Saatler Türkiye saatidir. Örnek kayıtlar aşağıda yer alır.

```json
[
  ["2027-03-01","Çalışma · Tasarım","09:00–11:00",120,"",false],
  ["2027-03-01","Ders","13:00–14:00",60,"",true]
]
```

## Derleme

Android Studio ile kök klasörü açın. JDK 17, Android SDK 35 ve Gradle 8.9 kullanın. Komut satırından derleme için Gradle kurulu olmalıdır.

```sh
gradle assembleDebug
node smoke.mjs
```

## Güncelleme yayınlama

Yeni sürümde Gradle versionCode değerini yükseltin. Android Studio ile kendi anahtarınızı kullanarak imzalı APK üretin. İmza anahtarını ve parolaları kaynak koduna eklemeyin. APK dosyasını ritim.apk adıyla boş bir dizine kopyalayın. O dizinde aşağıdaki örnekteki 15 yerine yeni versionCode değerini yazın.

```sh
node -e "let sha256=require('crypto').createHash('sha256').update(require('fs').readFileSync('ritim.apk')).digest('hex'); console.log(JSON.stringify({code:15,sha256}))" > release.json
```

GitHub Releases üzerinde aynı sürüme ritim.apk ve release.json dosyalarını ekleyin. Çatallarda Updater.java içindeki UPDATES adresini değiştirin. Uygulama sürüm numarasını, SHA-256 özetini, paket adını ve imzayı doğrular. Kurulumu kullanıcı onaylar.

## Gizlilik

- Kayıtlar ve içe aktarılan takvim yereldir. Yedekler kişisel bilgiler içerebilir.
- Güncelleme kontrolünde GitHub'a bağlantı kurulur. İsteğe bağlı görsel sınıflandırma, model dosyalarını ve çalıştırma kitaplığını internetten indirir.
- Konum ve bildirim özellikleri isteğe bağlıdır. Namaz saatleri yaklaşık hesaplanır.
- Vücut çizimleri ve sayısal eğilimler temsilidir.

## 2.2
Hafta görünümünde günlük ve haftalık alışkanlık yüzdeleri yer alır. Gelecek günler toplamın dışındadır.
81 il merkezine ait hesaplanmış vakitler çevrimdışı kullanılabilir. 18 Aralık 2026 – 31 Aralık 2027 için [Saat Tarih](https://time.bumba.tr/gelistiriciler/) ([CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)), 2028 için [AlAdhan](https://aladhan.com/calculation-methods) yöntem 13. Saatler dakika farklarıyla sıkıştırıldı. Resmî ilçe takvimini kontrol edin.

Katılım olarak işaretlenen takvim satırları ders listesine girer. Sınav, vize, final ve quiz başlıkları için kalan gün sayısı gösterilir. Katılım süreleri çalışma toplamına eklenmez.
