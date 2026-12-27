# Gizlilik Politikası — BoxMetric (`com.northfield.boxmetric`)

**Yürürlük Tarihi:** 27 Aralık 2026  
**Yayıncı:** Northfield Software LTD (Maani Singh)  
**Adres:** 89 Queens Head Road, Birmingham, UK  
**Destek ve Gizlilik İletişim:** `maanindersinghsidhu@gmail.com` · `+447821354276`  
**Barındırılan Politika URL'si:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#box-metric

## 1. Yerel Odaklı Ölçüm ve Zorunlu Hesap Yok
BoxMetric'in çekirdek optik kalibrasyonu, düzlemsel homografi hesaplamaları, boyutsal ağırlık hesaplamaları, 3D kesme simülatörü ve CSV dışa aktarımları, hesap oluşturmadan veya kamera karelerini yüklemeden **cihazınızda %100 yerel olarak** çalışır.

## 2. Kamera ve Fotoğraf Erişimi
- **Kamera İzni (`android.permission.CAMERA`):** Yalnızca CameraX canlı paket kalibrasyon vizörünü oluşturmak ve cihaz üzerinde bir kareyi dondurmak için kullanılır.
- Kamera kareleri asla kaydedilmez, uzakta saklanmaz veya üçüncü taraf reklam verenlerle paylaşılmaz.

## 3. İsteğe Bağlı Pro Özellikler (AI Paketleme ve Senkronizasyon)
BoxMetric Pro'ya yükseltmeyi seçerseniz ve bulut özelliklerini tetilerseniz:
- **Google Sign-In ve Firebase Auth:** Ayarlarda **Google ile Oturum Aç** seçeneğine dokunduğunuzda yalnızca hesabınıza (`uid`) bağlı isteğe bağlı kimlik doğrulama.
- **Cloud Firestore Senkronizasyonu:** Yalnızca kaydedilen paket boyutlarınız, SKU kutu şablonlarınız ve özel taşıyıcı bölen profilleriniz `/users/{uid}/` özel yolunuz altında senkronize edilir.
- **Gemini 2.5 Flash AI Paketleyici:** Masadaki öğeleri analiz ettiğinizde, seçilen öğe açıklaması ve isteğe bağlı fotoğraf, yalnızca yapılandırılmış bir kutu önerisi döndürmek için Firebase AI Logic'e gönderilir.

## 4. Sıfır Reklam ve Sıfır Takipçi
BoxMetric hiçbir reklam SDK'sı, davranışsal analiz içermez ve kişisel verileri satmaz.

## 5. Veri Silme ve İletişim
Yerel ölçümleri günlüğünden dilediğiniz zaman silebilir, bulut senkronizasyonundan çıkış yapabilir veya bulut kayıtlarının silinmesini `maanindersinghsidhu@gmail.com` adresine e-posta göndererek talep edebilirsiniz.
