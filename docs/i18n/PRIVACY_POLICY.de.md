# Datenschutzrichtlinie — BoxMetric (`com.northfield.boxmetric`)

**Gültig ab:** 27. Dezember 2026  
**Herausgeber:** Northfield Software LTD (Maani Singh)  
**Adresse:** 89 Queens Head Road, Birmingham, Großbritannien  
**Support- & datenschutz-kontakt:** `maanindersinghsidhu@gmail.com` · `+447821354276`  
**Gehostete Richtlinien-URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#box-metric

## 1. Lokale Messung & keine erzwungenen Konten
Die Kernfunktionen von BoxMetric (optische Kalibrierung, planare Homographie, Volumengewichtsberechnung, 3D-Kürzungssimulator und CSV-Exporte) laufen **100 % lokal auf Ihrem Gerät**, ohne dass ein Konto erforderlich ist oder Kamerabilder hochgeladen werden.

## 2. Kamera- und Fotozugriff
- **Kameraberechtigung (`android.permission.CAMERA`):** Wird ausschließlich verwendet, um den Live-Kamerakalibrierungssucher über CameraX darzustellen und optional ein Bild auf dem Gerät einzufrieren.
- Kamerabilder werden niemals aufgezeichnet, extern gespeichert oder an Werbetreibende weitergegeben.

## 3. Optionale Pro-Funktionen (KI-Packer & Cloud-Synchronisierung)
Wenn Sie auf BoxMetric Pro upgraden und Cloud-Funktionen aktivieren:
- **Google-Anmeldung & Firebase Auth:** Optionale Authentifizierung, die nur mit Ihrem Konto (`uid`) verknüpft ist, wenn Sie auf **Mit Google anmelden** tippen.
- **Cloud Firestore Synchronisierung:** Nur Ihre gespeicherten Paketabmessungen, SKU-Kartons und Frachtführer-Divisoren werden in Ihrem privaten Pfad `/users/{uid}/` synchronisiert.
- **Gemini 2.5 Flash KI-Packer:** Wenn Sie Artikel auf einem Tisch analysieren, werden die Beschreibung und ein optionales Foto an Firebase AI Logic gesendet, um eine strukturierte Kartonempfehlung zurückzugeben.

## 4. Keine Werbung & keine Tracker
BoxMetric enthält keine Werbe-SDKs, kein Verhaltenstracking und verkauft keine personenbezogenen Daten.

## 5. Datenlöschung & Kontakt
Sie können lokale Paketmessungen jederzeit im Logbuch löschen oder die Löschung von Cloud-Daten per E-Mail an `maanindersinghsidhu@gmail.com` anfordern.
