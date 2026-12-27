import os

docs_data = {
    'es': {
        'readme': '''# BoxMetric — Calibrador óptico de paquetes y optimizador de peso dimensional

[![Google Play](https://img.shields.io/badge/Google%20Play-BoxMetric-0D9488?logo=google-play&logoColor=white)](https://play.google.com/store/apps/details?id=com.northfield.boxmetric)

**Coloca un paquete junto a cualquier tarjeta estándar para bloquear el largo, ancho y alto exactos y vencer los recargos por peso dimensional de las transportadoras.**

BoxMetric reemplaza las reglas ARCore inestables con un calibrador óptico de tarjetas de 4 esquinas (ISO/IEC 7810 ID-1), junto con un simulador interactivo de despliegue isométrico 3D y corte de altura para cajas.

## Características principales
• Calibrador óptico CameraX con tarjeta de referencia de 4 esquinas
• Matriz de peso dimensional para USPS (166), UPS/FedEx (139) e internacional (5000 cm³/kg)
• Simulador interactivo 3D de despliegue de cajas y recorte de altura
• Mosaico de ajustes rápidos ('Medir paquete') y widget Glance para pantalla de inicio
• Exportación de especificaciones a texto plano y CSV
• Empacador de mesa multimodal Gemini 2.5 Flash (Pro)
• Comprobante de empaque PDF y auditoría de recargos (Pro)
• Divisores de transportista personalizados y negociados (Pro)
• Sincronización multi-dispositivo con Google Sign-In y Cloud Firestore (Pro)

## Licencia y Privacidad
Publicado por **Northfield Software LTD** bajo la licencia Apache 2.0. Consulta nuestra [Política de Privacidad](PRIVACY_POLICY.es.md).
''',
        'privacy': '''# Política de Privacidad — BoxMetric (`com.northfield.boxmetric`)

**Fecha de vigencia:** 27 de diciembre de 2026  
**Editor:** Northfield Software LTD (Maani Singh)  
**Dirección:** 89 Queens Head Road, Birmingham, Reino Unido  
**Contacto de soporte y privacidad:** `maanindersinghsidhu@gmail.com` · `+447821354276`  
**URL de la política alojada:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#box-metric

## 1. Medición local y cero cuentas obligatorias
Las funciones principales de calibración óptica de BoxMetric, homografía planar, cálculos de peso dimensional, simulador de reducción 3D y exportaciones CSV operan **100% localmente en tu dispositivo** sin crear una cuenta ni subir fotogramas de la cámara.

## 2. Acceso a cámara y fotos
- **Permiso de cámara (`android.permission.CAMERA`):** Se utiliza exclusivamente para renderizar el visor de calibración de paquetes en vivo con CameraX y congelar opcionalmente un fotograma en el dispositivo.
- Los fotogramas de la cámara nunca se graban, almacenan de forma remota ni se comparten con anunciantes externos.

## 3. Funciones Pro opcionales (Empaque con IA y sincronización)
Si decides actualizar a BoxMetric Pro y activar funciones en la nube:
- **Google Sign-In y Firebase Auth:** Autenticación opcional vinculada únicamente a tu cuenta (`uid`) cuando tocas **Iniciar sesión con Google**.
- **Sincronización Cloud Firestore:** Solo se sincronizan las dimensiones de tus paquetes guardados, cajas SKU y perfiles de divisores bajo tu ruta privada `/users/{uid}/`.
- **Empacador IA Gemini 2.5 Flash:** Al analizar artículos en una mesa, la descripción y foto opcional se envían a Firebase AI Logic únicamente para devolver una recomendación estructurada de cajas.

## 4. Cero anuncios y cero rastreadores
BoxMetric no contiene SDKs publicitarios, analíticas de comportamiento ni vende datos personales.

## 5. Eliminación de datos y contacto
Puedes eliminar mediciones locales en cualquier momento en el registro o solicitar la eliminación de registros en la nube escribiendo a `maanindersinghsidhu@gmail.com`.
'''
    },
    'pt-BR': {
        'readme': '''# BoxMetric — Calibrador Óptico de Pacotes e Otimizador de Peso Dimensional

[![Google Play](https://img.shields.io/badge/Google%20Play-BoxMetric-0D9488?logo=google-play&logoColor=white)](https://play.google.com/store/apps/details?id=com.northfield.boxmetric)

**Fotografe um pacote ao lado de qualquer cartão padrão para bloquear C×L×A exatos e evitar sobretaxas de peso dimensional.**

O BoxMetric substitui réguas ARCore imprecisas por um calibrador homográfico planar de 4 cantos calibrado com cartões ISO/IEC 7810 ID-1, associado a um simulador interativo de desdobramento 3D e corte de altura.

## Principais Recursos
• Calibrador óptico CameraX com cartão de referência de 4 cantos
• Matriz de peso dimensional para USPS (166), UPS/FedEx (139) e Intl (5000 cm³/kg)
• Simulador 3D interativo de desdobramento de caixas e corte de altura
• Atalho de Configurações Rápidas ('Medir Pacote') e Widget Glance
• Exportação de especificações em texto e CSV
• Empacotador de mesa multimodal Gemini 2.5 Flash (Pro)
• Comprovante de empacotamento PDF e auditoria de sobretaxas (Pro)
• Divisores de transportadora personalizados e negociados (Pro)
• Sincronização multi-dispositivo com Google Sign-In e Cloud Firestore (Pro)

## Licença e Privacidade
Publicado por **Northfield Software LTD** sob a licença Apache 2.0. Consulte nossa [Política de Privacidade](PRIVACY_POLICY.pt-BR.md).
''',
        'privacy': '''# Política de Privacidade — BoxMetric (`com.northfield.boxmetric`)

**Data de vigência:** 27 de dezembro de 2026  
**Editor:** Northfield Software LTD (Maani Singh)  
**Endereço:** 89 Queens Head Road, Birmingham, Reino Unido  
**Contato de suporte e privacidade:** `maanindersinghsidhu@gmail.com` · `+447821354276`  
**URL da política hospedada:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#box-metric

## 1. Medição local e sem contas obrigatórias
Os recursos principais de calibração óptica, homografia planar, cálculos de peso dimensional, simulador de redução 3D e exportações operam **100% localmente no seu dispositivo** sem exigir criação de contas ou envio de imagens da câmera.

## 2. Acesso à câmera e fotos
- **Permissão de câmera (`android.permission.CAMERA`):** Usada exclusivamente para renderizar o visor de calibração de pacotes ao vivo no CameraX e congelar opcionalmente um quadro no dispositivo.
- Os quadros da câmera nunca são gravados, armazenados remotamente ou compartilhados com anunciantes.

## 3. Recursos Pro opcionais (Empacotamento IA e Sincronização)
Se você optar por assinar o BoxMetric Pro e ativar recursos em nuvem:
- **Google Sign-In e Firebase Auth:** Autenticação opcional vinculada exclusivamente à sua conta (`uid`) ao tocar em **Entrar com o Google**.
- **Sincronização Cloud Firestore:** Apenas as dimensões de pacotes salvos, caixas SKU e perfis de divisores são sincronizados no seu caminho privado `/users/{uid}/`.
- **Empacotador IA Gemini 2.5 Flash:** Ao analisar itens sobre uma mesa, a descrição e foto opcional são enviadas ao Firebase AI Logic unicamente para retornar uma recomendação estruturada de caixa.

## 4. Zero anúncios e zero rastreadores
O BoxMetric não contém SDKs de publicidade, análises comportamentais e não vende dados pessoais.

## 5. Exclusão de dados e contato
Você pode excluir medições locais a qualquer momento no diário ou solicitar a exclusão de dados em nuvem enviando um e-mail para `maanindersinghsidhu@gmail.com`.
'''
    },
    'fr': {
        'readme': '''# BoxMetric — Calibreur optique de colis et optimiseur de poids volumétrique

[![Google Play](https://img.shields.io/badge/Google%20Play-BoxMetric-0D9488?logo=google-play&logoColor=white)](https://play.google.com/store/apps/details?id=com.northfield.boxmetric)

**Cadrez un colis à côté d'une carte standard pour verrouiller L×l×H exactes et éviter les surtaxes de poids volumétrique.**

BoxMetric remplace les règles ARCore par un étalonneur optique de carte à homographie planaire à 4 coins (ISO/IEC 7810 ID-1), associé à un simulateur interactif 3D de dépliage et de coupe en hauteur de carton.

## Fonctionnalités Clés
• Étalonneur optique CameraX à carte de référence 4 coins
• Matrice de poids volumétrique USPS (166), UPS/FedEx (139) et Intl (5000 cm³/kg)
• Simulateur isométrique 3D de dépliage et coupe de carton
• Tuile de paramètres rapides ('Mesurer le colis') et widget Glance
• Exportation de spécifications en texte et CSV
• Emballeur de table multimodal Gemini 2.5 Flash (Pro)
• Bon de colisage PDF personnalisé et audit de surtaxes (Pro)
• Diviseurs de transporteur négociés personnalisés (Pro)
• Synchronisation multi-appareils Google Sign-In + Cloud Firestore (Pro)

## Licence et Confidentialité
Publié par **Northfield Software LTD** sous licence Apache 2.0. Consultez notre [Politique de Confidentialité](PRIVACY_POLICY.fr.md).
''',
        'privacy': '''# Politique de Confidentialité — BoxMetric (`com.northfield.boxmetric`)

**Date d'entrée en vigueur :** 27 décembre 2026  
**Éditeur :** Northfield Software LTD (Maani Singh)  
**Adresse :** 89 Queens Head Road, Birmingham, Royaume-Uni  
**Contact support et confidentialité :** `maanindersinghsidhu@gmail.com` · `+447821354276`  
**URL de la politique hébergée :** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#box-metric

## 1. Mesure locale et absence de compte obligatoire
Les fonctions principales de calibration optique, d'homographie planaire, de calcul de poids volumétrique, de simulateur 3D et d'exportations CSV s'exécutent **100 % localement sur votre appareil** sans nécessiter de compte ni télécharger de flux vidéo.

## 2. Accès à la caméra et aux photos
- **Autorisation de la caméra (`android.permission.CAMERA`) :** Utilisée exclusivement pour afficher le viseur de calibration en direct via CameraX et figer une image sur l'appareil.
- Les images de la caméra ne sont jamais enregistrées, stockées à distance ni partagées avec des tiers.

## 3. Fonctionnalités Pro optionnelles (Emballage IA et Synchronisation)
Si vous choisissez de passer à BoxMetric Pro et d'activer les fonctions cloud :
- **Google Sign-In et Firebase Auth :** Authentification optionnelle liée à votre compte (`uid`) lorsque vous appuyez sur **Se connecter avec Google**.
- **Synchronisation Cloud Firestore :** Seules les dimensions de vos colis enregistrés, boîtes SKU et profils de diviseurs sont synchronisés dans votre espace privé `/users/{uid}/`.
- **Emballeur IA Gemini 2.5 Flash :** Lors de l'analyse d'articles sur une table, la description et la photo facultative sont envoyées à Firebase AI Logic uniquement pour renvoyer une recommandation de carton structurée.

## 4. Zéro publicité et zéro traqueur
BoxMetric ne contient aucun kit SDK publicitaire, aucune analyse comportementale et ne vend aucune donnée personnelle.

## 5. Suppression des données et contact
Vous pouvez supprimer vos mesures locales à tout moment dans le journal ou demander la suppression des données cloud en écrivant à `maanindersinghsidhu@gmail.com`.
'''
    },
    'de': {
        'readme': '''# BoxMetric — Optischer Paketskalierer & Volumengewicht-Optimierer

[![Google Play](https://img.shields.io/badge/Google%20Play-BoxMetric-0D9488?logo=google-play&logoColor=white)](https://play.google.com/store/apps/details?id=com.northfield.boxmetric)

**Platzieren Sie ein Paket neben einer Standardkarte, um genaue L×B×H-Maße zu erfassen und Volumengewichtszuschläge zu vermeiden.**

BoxMetric ersetzt ungenaue ARCore-Lineale durch einen optischen 4-Ecken-Kartenkalibrator (ISO/IEC 7810 ID-1) mit interaktivem 3D-isometrischem Kartonabwicklungs- und Höhenschnittsimulator.

## Hauptmerkmale
• CameraX 4-Ecken-Kartenkalibrator
• Volumengewichtsmatrix für USPS (166), UPS/FedEx (139) & Intl (5000 cm³/kg)
• Interaktiver 3D-Kartonabwicklungs- und Höhenschnittsimulator
• Schnelleinstellungskachel ('Paket messen') & Glance-Widget für den Startbildschirm
• Text- und CSV-Export für Paketspezifikationen
• Multimodaler Gemini 2.5 Flash Tischpacker (Pro)
• Gebrandeter PDF-Packzettel & Zuschlagsprüfung (Pro)
• Benutzerdefinierte, ausgehandelte Frachtführer-Divisoren (Pro)
• Geräteübergreifende Google-Anmeldung & Cloud Firestore Synchronisierung (Pro)

## Lizenz & Datenschutz
Veröffentlicht von **Northfield Software LTD** unter der Apache 2.0 Lizenz. Lesen Sie unsere [Datenschutzrichtlinie](PRIVACY_POLICY.de.md).
''',
        'privacy': '''# Datenschutzrichtlinie — BoxMetric (`com.northfield.boxmetric`)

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
'''
    },
    'it': {
        'readme': '''# BoxMetric — Calibratore ottico di pacchi e ottimizzatore di peso dimensionale

[![Google Play](https://img.shields.io/badge/Google%20Play-BoxMetric-0D9488?logo=google-play&logoColor=white)](https://play.google.com/store/apps/details?id=com.northfield.boxmetric)

**Inquadra un pacco accanto a una carta standard per bloccare L×P×A esatte ed evitare i sovrapprezzi sul peso dimensionale.**

BoxMetric sostituisce i righelli ARCore con un calibratore ottico a 4 angoli (ISO/IEC 7810 ID-1), abbinato a un simulatore interattivo 3D di apertura e taglio in altezza dei cartoni.

## Caratteristiche Principali
• Calibratore ottico CameraX a 4 angoli con carta di riferimento
• Matrice peso dimensionale per USPS (166), UPS/FedEx (139) e Intl (5000 cm³/kg)
• Simulatore isometrico 3D di apertura scatole e taglio in altezza
• Riquadro impostazioni rapide ('Misura pacco') e widget Glance
• Esportazione specifiche in formato testo e CSV
• Imballatore da tavolo multimodale Gemini 2.5 Flash (Pro)
• Ricevuta di imballaggio PDF personalizzata e audit sovrapprezzi (Pro)
• Divisori corriere negoziati personalizzati (Pro)
• Sincronizzazione multi-dispositivo Google Sign-In + Cloud Firestore (Pro)

## Licenza e Privacy
Pubblicato da **Northfield Software LTD** con licenza Apache 2.0. Consulta la nostra [Informativa sulla Privacy](PRIVACY_POLICY.it.md).
''',
        'privacy': '''# Informativa sulla Privacy — BoxMetric (`com.northfield.boxmetric`)

**Data di entrata in vigore:** 27 dicembre 2026  
**Editore:** Northfield Software LTD (Maani Singh)  
**Indirizzo:** 89 Queens Head Road, Birmingham, Regno Unito  
**Contatto supporto e privacy:** `maanindersinghsidhu@gmail.com` · `+447821354276`  
**URL della policy ospitata:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#box-metric

## 1. Misurazione locale e zero account obbligatori
Le funzioni principali di calibrazione ottica, omografia planare, calcolo del peso dimensionale, simulatore 3D ed esportazioni CSV di BoxMetric operano **al 100% localmente sul tuo dispositivo** senza la necessità di creare un account o caricare fotogrammi della fotocamera.

## 2. Accesso a fotocamera e foto
- **Autorizzazione fotocamera (`android.permission.CAMERA`):** Utilizzata esclusivamente per visualizzare il mirino di calibrazione in tempo reale tramite CameraX e congelare facoltativamente un fotogramma sul dispositivo.
- I fotogrammi della fotocamera non vengono mai registrati, memorizzati da remoto o condivisi con inserzionisti terzi.

## 3. Funzionalità Pro opzionali (Imballaggio IA e Sincronizzazione)
Se decidi di passare a BoxMetric Pro e attivare le funzioni cloud:
- **Google Sign-In e Firebase Auth:** Autenticazione opzionale associata al tuo account (`uid`) solo quando tocchi **Accedi con Google**.
- **Sincronizzazione Cloud Firestore:** Vengono sincronizzate solo le dimensioni dei pacchi salvati, le scatole SKU e i profili dei divisori nel tuo percorso privato `/users/{uid}/`.
- **Imballatore IA Gemini 2.5 Flash:** Quando analizzi gli articoli su un tavolo, la descrizione e l'eventuale foto vengono inviate a Firebase AI Logic esclusivamente per restituire una raccomandazione strutturata per la scatola.

## 4. Zero pubblicità e zero tracker
BoxMetric non contiene SDK pubblicitari, analisi comportamentali e non vende dati personali.

## 5. Cancellazione dei dati e contatti
Puoi eliminare le misurazioni locali in qualsiasi momento nel registro o richiedere la cancellazione dei dati cloud scrivendo a `maanindersinghsidhu@gmail.com`.
'''
    },
    'ja': {
        'readme': '''# BoxMetric — 光学式小包キャリブレーター＆容積重量オプタイザー

[![Google Play](https://img.shields.io/badge/Google%20Play-BoxMetric-0D9488?logo=google-play&logoColor=white)](https://play.google.com/store/apps/details?id=com.northfield.boxmetric)

**標準カードの横に小包を置いて撮影するだけで、正確な寸法（L×W×H）を固定し、運送会社の容積重量割増料金を防ぎます。**

BoxMetricは、不安定なARCore定規の代わりに、ISO/IEC 7810 ID-1カードを用いた4隅平面ホモグラフィ光学キャリブレーターと、3Dアイソメトリック箱展開・高さトリミングシミュレーターを提供します。

## 主な機能
• CameraX 4隅平面ホモグラフィカードキャリブレーター
• USPS (166)、UPS/FedEx (139)、国際 (5000 cm³/kg) 容積重量マトリックス
• インラクティブな3Dアイソメトリック箱展開・高さトリミングシミュレーター
• クイック設定タイル（「小包を測定」）＆ホーム画面Glanceウィジェット
• テキスト仕様＆CSVエクスポート機能
• Gemini 2.5 Flash マルチモーダルテーブルパッカー（Pro）
• ブランド付きPDF梱包明細書＆料金監査（Pro）
• カスタムキャリア交渉済み除数プロファイル（Pro）
• マルチデバイスGoogleサインイン＋クラウドFirestore同期（Pro）

## ライセンスとプライバシー
**Northfield Software LTD** が Apache 2.0 ライセンスの下で公開しています。[プライバシーポリシー](PRIVACY_POLICY.ja.md) をご確認ください。
''',
        'privacy': '''# プライバシーポリシー — BoxMetric (`com.northfield.boxmetric`)

**発効日:** 2026年12月27日  
**発行者:** Northfield Software LTD (Maani Singh)  
**住所:** 89 Queens Head Road, Birmingham, UK  
**サポートおよびプライバシー窓口:** `maanindersinghsidhu@gmail.com` · `+447821354276`  
**ホストされているポリシーURL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#box-metric

## 1. ローカルファースト測定とアカウント不要
BoxMetricのコアである光学キャリブレーション、平面的ホモグラフィ計算、容積重量計算、3D箱カットダウンシミュレーター、CSV/JSONエクスポートは、アカウント作成やカメラ映像のアップロードなしで、**100%デバイス上でローカルに動作**します。

## 2. カメラおよび写真へのアクセス
- **カメラ権限 (`android.permission.CAMERA`):** CameraXによるライブ小包キャリブレーションビューファインダーのレンダリング、およびデバイス上でのフレームの静止画キャプチャにのみ使用されます。
- カメラフレームがリモートに記録、保存、または広告主と共有されることは一切ありません。

## 3. オプションのPro機能（AIパッキング＆クラウド同期）
BoxMetric Proにアップグレードし、クラウド機能を明示的に有効にした場合：
- **Googleサインイン＆Firebase Auth:** 設定画面で **Googleでサインイン** をタップした際にのみ、アカウント (`uid`) にスコープされた認証が行われます。
- **名前付きクラウドFirestore同期:** 保存された小包の寸法、SKUボックスプリセット、カスタムキャリアの除数プロファイルのみが、プライベートパス `/users/{uid}/` の下に同期されます。
- **Gemini 2.5 Flash AIパッカー:** テーブル上のアイテムを分析すると、選択したアイテムの説明とオプションの写真が Firebase AI Logic に送信され、最適なボックスの推奨事項が返されます。

## 4. 広告・トラッカーなし
BoxMetricには、広告SDKや行動分析ツールは含まれておらず、個人データの販売は行いません。

## 5. データ削除と連絡先
ログブックでのローカル測定の削除、設定画面からのクラウド同期のサインアウト、または `maanindersinghsidhu@gmail.com` へのメールによるクラウドデータの削除リクエストがいつでも可能です。
'''
    },
    'ko': {
        'readme': '''# BoxMetric — 광학 소포 보정기 및 부피 중량 최적화 도구

[![Google Play](https://img.shields.io/badge/Google%20Play-BoxMetric-0D9488?logo=google-play&logoColor=white)](https://play.google.com/store/apps/details?id=com.northfield.boxmetric)

**표준 카드 옆에 소포를 두고 촬영하여 정확한 가로·세로·높이를 고정하고 운송사 부피 중량 할증료를 절감하세요.**

BoxMetric은 불안정한 ARCore 측정기 대신 ISO/IEC 7810 ID-1 카드 기반의 4코너 평면 호모그래피 광학 보정기와 인터랙티브 3D 등각 투영 상자 전개 및 높이 절단 시뮬레이터를 제공합니다.

## 주요 기능
• CameraX 4코너 평면 호모그래피 카드 보정기
• USPS (166), UPS/FedEx (139) 및 국제 (5000 cm³/kg) 부피 중량 매트릭스
• 인터랙티브 3D 등각 투영 상자 전개 및 높이 절단 시뮬레이터
• 빠른 설정 타일('소포 측정') 및 홈 화면 Glance 위젯
• 단일 소포 텍스트 사양 및 CSV 내보내기
• Gemini 2.5 Flash 멀티모달 테이블 패커 (Pro)
• 브랜드 PDF 포장 명세서 및 요율 감사 (Pro)
• 사용자 정의 운송사 제수 프로파일 (Pro)
• 멀티디바이스 Google 로그인 + 클라우드 Firestore 동기화 (Pro)

## 라이선스 및 개인정보 보호
**Northfield Software LTD**가 Apache 2.0 라이선스로 배포합니다. [개인정보 처리방침](PRIVACY_POLICY.ko.md)을 참조하세요.
''',
        'privacy': '''# 개인정보 처리방침 — BoxMetric (`com.northfield.boxmetric`)

**시행일:** 2026년 12월 27일  
**발행자:** Northfield Software LTD (Maani Singh)  
**주소:** 89 Queens Head Road, Birmingham, UK  
**지원 및 개인정보 문의:** `maanindersinghsidhu@gmail.com` · `+447821354276`  
**호스팅된 정책 URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#box-metric

## 1. 로컬 우선 측정 및 강제 계정 없음
BoxMetric의 핵심 광학 보정, 평면 호모그래피 계산, 부피 중량 계산, 3D 절단 시뮬레이터, CSV/JSON 내보내기는 계정 생성이나 카메라 프레임 업로드 없이 **기기 내에서 100% 로컬로 작동**합니다.

## 2. 카메라 및 사진 접근 권한
- **카메라 권한 (`android.permission.CAMERA`):** CameraX를 통한 라이브 소포 보정 뷰파인더 렌더링 및 기기 내 프레임 일시 정지에만 독점적으로 사용됩니다.
- 카메라 프레임은 원격으로 기록, 저장되거나 제3자 광고주와 공유되지 않습니다.

## 3. 선택적 Pro 기능 (AI 패킹 및 클라우드 동기화)
BoxMetric Pro로 업그레이드하고 클라우드 기능을 명시적으로 활성화하는 경우:
- **Google 로그인 및 Firebase Auth:** 설정에서 **Google로 로그인**을 탭할 때만 계정(`uid`)에 국한된 인증이 수행됩니다.
- **클라우드 Firestore 동기화:** 저장된 소포 치수, SKU 상자 프리셋, 사용자 정의 운송사 제수 프로파일만 비공개 경로 `/users/{uid}/` 아래에 동기화됩니다.
- **Gemini 2.5 Flash AI 패커:** 테이블 위의 아이템을 분석할 때 선택한 아이템 설명과 옵션 사진이 Firebase AI Logic으로 전송되어 최적의 상자 권장 사항을 반환합니다.

## 4. 광고 및 트래커 없음
BoxMetric에는 광고 SDK나 행동 분석 도구가 포함되어 있지 않으며 개인 데이터를 판매하지 않습니다.

## 5. 데이터 삭제 및 연락처
로그북에서 언제든지 로컬 측정값을 삭제하거나, 설정에서 클라우드 동기화를 로그아웃하거나, `maanindersinghsidhu@gmail.com`으로 이메일을 보내 클라우드 데이터 삭제를 요청할 수 있습니다.
'''
    },
    'zh-CN': {
        'readme': '''# BoxMetric — 光学包裹校准器与体积重量优化器

[![Google Play](https://img.shields.io/badge/Google%20Play-BoxMetric-0D9488?logo=google-play&logoColor=white)](https://play.google.com/store/apps/details?id=com.northfield.boxmetric)

**将包裹放置在标准卡片旁拍照，精准锁定长宽高等效尺寸，轻松规避承运商体积重量附加费。**

BoxMetric 用基于 ISO/IEC 7810 ID-1 卡片的 4 角平面单应性光学校准器取代了易漂移的 ARCore 尺子，并配备交互式 3D 等轴纸箱展开与高度修剪裁剪模拟器。

## 核心功能
• CameraX 4角平面单应性卡片校准器
• USPS (166)、UPS/FedEx (139) 及国际 (5000 cm³/kg) 体积重量矩阵
• 交互式 3D 等轴纸箱展开与高度修剪模拟器
• 快速设置磁贴（“测量包裹”）与主屏幕 Glance 小部件
• 单包裹文本规格与 CSV 导出
• Gemini 2.5 Flash 多模态桌面打包器 (Pro)
• 品牌化 PDF 装箱单与运费审计 (Pro)
• 自定义承运商协定除数配置文件 (Pro)
• 多设备 Google 登录 + 云端 Firestore 同步 (Pro)

## 许可与隐私
由 **Northfield Software LTD** 在 Apache 2.0 许可下发布。请查阅我们的[隐私政策](PRIVACY_POLICY.zh-CN.md)。
''',
        'privacy': '''# 隐私政策 — BoxMetric (`com.northfield.boxmetric`)

**生效日期：** 2026年12月27日  
**发布方：** Northfield Software LTD (Maani Singh)  
**地址：** 89 Queens Head Road, Birmingham, UK  
**支持与隐私联系邮箱：** `maanindersinghsidhu@gmail.com` · `+447821354276`  
**托管政策网址：** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#box-metric

## 1. 本地优先测量与无需强制账号
BoxMetric 的核心光学校准、平面单应性计算、体积重量计算、3D 裁剪模拟器以及 CSV/JSON 导出功能均**在您的设备上 100% 本地运行**，无需创建账号或上传相机画面。

## 2. 相机与照片权限
- **相机权限 (`android.permission.CAMERA`)：** 专用于渲染 CameraX 实时包裹校准取景器以及在设备上冻结画面。
- 相机画面绝不会被录制、远程存储或与第三方广告商共享。

## 3. 可选 Pro 功能（AI 打包与云同步）
如果您选择升级到 BoxMetric Pro 并主动触发云端功能：
- **Google 登录与 Firebase Auth：** 仅当您在设置中点击 **使用谷歌账号登录** 时，才会进行绑定到您账号 (`uid`) 的可选认证。
- **云端 Firestore 同步：** 只有您保存的包裹尺寸、SKU 纸箱预设以及自定义承运商除数配置文件会同步到您的私有路径 `/users/{uid}/` 下。
- **Gemini 2.5 Flash AI 打包器：** 当您分析桌面上物品时，所选的物品描述和可选照片将发送至 Firebase AI Logic，仅用于返回结构化的纸箱推荐。

## 4. 零广告与零第三方追踪器
BoxMetric 不包含任何广告 SDK 或行为分析工具，亦不出售任何个人数据。

## 5. 数据删除与联系方式
您可以在日志中随时删除本地包裹测量记录，在设置中退出云同步，或通过发送邮件至 `maanindersinghsidhu@gmail.com` 请求删除已同步的云端记录。
'''
    },
    'hi': {
        'readme': '''# BoxMetric — ऑप्टिकल पार्सल कैलिब्रेटर और डायमेंशनल वेट ऑप्टिमाइज़र

[![Google Play](https://img.shields.io/badge/Google%20Play-BoxMetric-0D9488?logo=google-play&logoColor=white)](https://play.google.com/store/apps/details?id=com.northfield.boxmetric)

**सटीक L×W×H लॉक करने और वाहक के आयामी वजन अधिभार से बचने के लिए मानक कार्ड के पास पार्सल रखें।**

BoxMetric अस्थिर ARCore रूलर को ISO/IEC 7810 ID-1 कार्ड कैलिब्रेटर और 3D आइसोमेट्रिक बॉक्स अनफोल्ड सिम्युलेटर के साथ बदलता है।

## मुख्य विशेषताएँ
• CameraX 4-कॉर्नर प्लानर होमोग्राफी कार्ड कैलिब्रेटर
• USPS (166), UPS/FedEx (139) और अंतरराष्ट्रीय मैट्रिक्स
• 3D आइसोमेट्रिक बॉक्स अनफोल्ड और हाइट-ट्रिम सिम्युलेटर
• क्विक सेटिंग्स टाइल और होम स्क्रीन विजेट
• पार्सल विनिर्देश और CSV निर्यात
• Gemini 2.5 Flash टेबल पैकर (Pro)
• ब्रांडेड PDF पैकिंग स्लिप (Pro)
• कस्टम कैरियर डिवाइज़र (Pro)
• क्लाउड Firestore सिंक (Pro)

## लाइसेंस और गोपनीयता
**Northfield Software LTD** द्वारा Apache 2.0 लाइसेंस के तहत प्रकाशित। [गोपनीयता नीति](PRIVACY_POLICY.hi.md) देखें।
''',
        'privacy': '''# गोपनीयता नीति — BoxMetric (`com.northfield.boxmetric`)

**प्रभावी तिथि:** 27 दिसंबर 2026  
**प्रकाशक:** Northfield Software LTD (Maani Singh)  
**पता:** 89 Queens Head Road, Birmingham, UK  
**सहायता और गोपनीयता संपर्क:** `maanindersinghsidhu@gmail.com` · `+447821354276`  
**होस्ट की गई नीति URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#box-metric

## 1. स्थानीय-प्रथम माप और कोई अनिवार्य खाता नहीं
BoxMetric के मुख्य कार्य **आपके डिवाइस पर 100% स्थानीय रूप से** चलते हैं, बिना खाता बनाए या कैमरा फ्रेम अपलोड किए।

## 2. कैमरा और फोटो एक्सेस
- **कैमरा अनुमति (`android.permission.CAMERA`):** केवल CameraX पार्सल कैलिब्रेशन व्यूफ़ाइंडर रेंडर करने के लिए उपयोग की जाती है।
- कैमरे के फ्रेम कभी भी रिकॉर्ड या साझा नहीं किए जाते हैं।

## 3. वैकल्पिक Pro सुविधाएँ
यदि आप Pro पर अपग्रेड करते हैं और क्लाउड सुविधाओं को सक्षम करते हैं:
- **Google साइन-इन और Firebase Auth:** वैकल्पिक प्रमाणीकरण।
- **क्लाउड Firestore सिंक:** आपके सहेजे गए पार्सल और SKU बॉक्स सिंक होते हैं।

## 4. शून्य विज्ञापन और शून्य ट्रैकर
कोई विज्ञापन SDK या व्यवहार संबंधी विश्लेषण नहीं।

## 5. डेटा विलोपन और संपर्क
आप कभी भी स्थानीय माप हटा सकते हैं या `maanindersinghsidhu@gmail.com` पर संपर्क कर सकते हैं।
'''
    },
    'id': {
        'readme': '''# BoxMetric — Kalibrator Paket Optik & Pengoptimal Berat Dimensi

[![Google Play](https://img.shields.io/badge/Google%20Play-BoxMetric-0D9488?logo=google-play&logoColor=white)](https://play.google.com/store/apps/details?id=com.northfield.boxmetric)

**Letakkan paket di sebelah kartu standar untuk mengunci ukuran P×L×T persis dan menghindari biaya tambahan berat dimensi.**

BoxMetric menggantikan penggaris ARCore dengan kalibrator kartu homografi planar 4 sudut (ISO/IEC 7810 ID-1), dipasangkan dengan simulator lipatan kotak isometrik 3D interaktif.

## Fitur Utama
• Kalibrator kartu homografi planar 4 sudut CameraX
• Matriks berat dimensi USPS (166), UPS/FedEx (139) & Intl (5000 cm³/kg)
• Simulator lipatan kotak isometrik 3D interaktif
• Tombol Pengaturan Cepat ('Ukur Paket') & Widget Glance Layar Utama
• Ekspor spesifikasi teks dan CSV
• Gemini 2.5 Flash Table Packer multimodal (Pro)
• Slip pengiriman PDF bermerek & audit biaya (Pro)
• Profil divisor kurir hasil negosiasi kustom (Pro)
• Sinkronisasi Cloud Firestore multi-perangkat (Pro)

## Lisensi & Privasi
Dipublikasikan oleh **Northfield Software LTD** di bawah Lisensi Apache 2.0. Lihat [Kebijakan Privasi](PRIVACY_POLICY.id.md).
''',
        'privacy': '''# Kebijakan Privasi — BoxMetric (`com.northfield.boxmetric`)

**Tanggal Efektif:** 27 Desember 2026  
**Penerbit:** Northfield Software LTD (Maani Singh)  
**Alamat:** 89 Queens Head Road, Birmingham, UK  
**Kontak Dukungan & Privasi:** `maanindersinghsidhu@gmail.com` · `+447821354276`  
**URL Kebijakan:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#box-metric

## 1. Pengukuran Lokal & Tanpa Akun Wajib
Kalibrasi optik inti, homografi planar, perhitungan berat dimensi, simulator pemotongan 3D, dan ekspor CSV BoxMetric beroperasi **100% secara lokal di perangkat Anda** tanpa membuat akun atau mengunggah bingkai kamera.

## 2. Akses Kamera & Foto
- **Izin Kamera (`android.permission.CAMERA`):** Digunakan secara eksklusif untuk merender jendela bidik kalibrasi paket langsung CameraX.
- Bingkai kamera tidak pernah direkam, disimpan jarak jauh, atau dibagikan dengan pengiklan pihak ketiga.

## 3. Fitur Pro Opsional (Pengepakan AI & Sinkronisasi)
Jika Anda memilih untuk meningkatkan ke BoxMetric Pro dan memicu fitur cloud:
- **Google Sign-In & Firebase Auth:** Autentikasi opsional yang dicakupkan ke akun Anda (`uid`) saat Anda mengetuk **Masuk dengan Google**.
- **Sinkronisasi Cloud Firestore:** Hanya dimensi paket yang disimpan, kotak SKU, dan profil divisor kurir yang disinkronkan di jalur pribadi Anda `/users/{uid}/`.
- **Gemini 2.5 Flash AI Packer:** Saat Anda menganalisis barang di atas meja, deskripsi dan foto opsional dikirimkan ke Firebase AI Logic semata-mata untuk mengembalikan rekomendasi kotak terstruktur.

## 4. Tanpa Iklan & Tanpa Pelacak
BoxMetric tidak berisi SDK iklan, analitik perilaku, dan tidak menjual data pribadi apa pun.

## 5. Penghapusan Data & Kontak
Anda dapat menghapus pengukuran lokal kapan saja di log, keluar dari sinkronización Cloud di Pengaturan, atau meminta penghapusan catatan cloud dengan mengirim email ke `maanindersinghsidhu@gmail.com`.
'''
    },
    'tr': {
        'readme': '''# BoxMetric — Optik Paket Kalibratörü ve Boyutsal Ağırlık Optimizeri

[![Google Play](https://img.shields.io/badge/Google%20Play-BoxMetric-0D9488?logo=google-play&logoColor=white)](https://play.google.com/store/apps/details?id=com.northfield.boxmetric)

**Tam U×G×Y ölçülerini kilitlemek ve taşıyıcıların boyutsal ağırlık ek ücretlerini önlemek için paketi herhangi bir standart kartın yanına yerleştirin.**

BoxMetric, kararsız ARCore cetvellerini ISO/IEC 7810 ID-1 karta karşı kalibre edilmiş 4 Köşeli Düzlemsel Homografi Kart Kalibratörü ve interaktif 3D Kutu Açılım Simülatörü ile değiştirir.

## Temel Özellikler
• CameraX 4 Köşeli Düzlemsel Homografi Kart Kalibratörü
• USPS (166), UPS/FedEx (139) ve Uluslararası (5000 cm³/kg) Ağırlık Matrisi
• İnteraktif 3D izometrik kutu açılımı ve yükseklik kırpma simülatörü
• Hızlı Ayarlar Kutucuğu ('Paketi Ölç') ve Ana Ekran Glance Widget'ı
• Metin ve CSV formatında şartname dışa aktarma
• Gemini 2.5 Flash Multimodal Masaüstü Paketleyici (Pro)
• Markalı PDF Paketleme Fişi ve Ek Ücret Denetimi (Pro)
• Özel Taşıyıcı Anlaşmalı Bölen Profilleri (Pro)
• Çoklu Cihaz Google Sign-In + Cloud Firestore Senkronizasyonu (Pro)

## Lisans ve Gizlilik
**Northfield Software LTD** tarafından Apache 2.0 Lisansı altında yayınlanmıştır. [Gizlilik Politikamızı](PRIVACY_POLICY.tr.md) inceleyin.
''',
        'privacy': '''# Gizlilik Politikası — BoxMetric (`com.northfield.boxmetric`)

**Yürürlük Tarihi:** 27 Aralık 2026  
**Yayıncı:** Northfield Software LTD (Maani Singh)  
**Adres:** 89 Queens Head Road, Birmingham, UK  
**Destek ve Gizlilik İletişim:** `maanindersinghsidhu@gmail.com` · `+447821354276`  
**Barındırılan Politika URL\'si:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#box-metric

## 1. Yerel Odaklı Ölçüm ve Zorunlu Hesap Yok
BoxMetric\'in çekirdek optik kalibrasyonu, düzlemsel homografi hesaplamaları, boyutsal ağırlık hesaplamaları, 3D kesme simülatörü ve CSV dışa aktarımları, hesap oluşturmadan veya kamera karelerini yüklemeden **cihazınızda %100 yerel olarak** çalışır.

## 2. Kamera ve Fotoğraf Erişimi
- **Kamera İzni (`android.permission.CAMERA`):** Yalnızca CameraX canlı paket kalibrasyon vizörünü oluşturmak ve cihaz üzerinde bir kareyi dondurmak için kullanılır.
- Kamera kareleri asla kaydedilmez, uzakta saklanmaz veya üçüncü taraf reklam verenlerle paylaşılmaz.

## 3. İsteğe Bağlı Pro Özellikler (AI Paketleme ve Senkronizasyon)
BoxMetric Pro\'ya yükseltmeyi seçerseniz ve bulut özelliklerini tetilerseniz:
- **Google Sign-In ve Firebase Auth:** Ayarlarda **Google ile Oturum Aç** seçeneğine dokunduğunuzda yalnızca hesabınıza (`uid`) bağlı isteğe bağlı kimlik doğrulama.
- **Cloud Firestore Senkronizasyonu:** Yalnızca kaydedilen paket boyutlarınız, SKU kutu şablonlarınız ve özel taşıyıcı bölen profilleriniz `/users/{uid}/` özel yolunuz altında senkronize edilir.
- **Gemini 2.5 Flash AI Paketleyici:** Masadaki öğeleri analiz ettiğinizde, seçilen öğe açıklaması ve isteğe bağlı fotoğraf, yalnızca yapılandırılmış bir kutu önerisi döndürmek için Firebase AI Logic\'e gönderilir.

## 4. Sıfır Reklam ve Sıfır Takipçi
BoxMetric hiçbir reklam SDK\'sı, davranışsal analiz içermez ve kişisel verileri satmaz.

## 5. Veri Silme ve İletişim
Yerel ölçümleri günlüğünden dilediğiniz zaman silebilir, bulut senkronizasyonundan çıkış yapabilir veya bulut kayıtlarının silinmesini `maanindersinghsidhu@gmail.com` adresine e-posta göndererek talep edebilirsiniz.
'''
    },
    'ar': {
        'readme': '''# BoxMetric — معايرة الطرود البصرية ومحسن الوزن الحجمي

[![Google Play](https://img.shields.io/badge/Google%20Play-BoxMetric-0D9488?logo=google-play&logoColor=white)](https://play.google.com/store/apps/details?id=com.northfield.boxmetric)

**ضع طرداً بجوار أي بطاقة قياسية لضبط الطول والعرض والارتفاع الدقيق وتجنب رسوم الوزن الحجمي الإضافية للناقل.**

يستبدل BoxMetric مسطورات ARCore بمعايرة بصرية متطورة للبطاقات رباعية الزوايا (ISO/IEC 7810 ID-1)، إلى جانب محاكاة تفاعلية ثلاثية الأبعاد لفرد الصناديق وتقليص الارتفاع.

## الميزات الرئيسية
• معايرة بصرية رباعية الزوايا عبر CameraX
• مصفوفة الوزن الحجمي لـ USPS (166) وUPS/FedEx (139) والدولي (5000 سم³/كغ)
• محاكاة تفاعلية ثلاثية الأبعاد لفرد الصناديق وتقليص الارتفاع
• بلاط الإعدادات السريعة ('قياس الطرد') وعنصر واجهة مستخدم Glance
• تصدير المواصفات بصيغة نصية وCSV
• معبئ الطاولة Gemini 2.5 Flash المتعدد الوسائط (Pro)
• إيصال تعبئة PDF مخصص مع تدقيق الرسوم (Pro)
• مقومات النقل المخصصة والمتفق عليها (Pro)
• مزامنة Cloud Firestore السحابية عبر عدة أجهزة (Pro)

## الترخيص والخصوصية
نُشر بواسطة **Northfield Software LTD** بموجب ترخيص Apache 2.0. راجع [سياسة الخصوصية](PRIVACY_POLICY.ar.md).
''',
        'privacy': '''# سياسة الخصوصية — BoxMetric (`com.northfield.boxmetric`)

**تاريخ النفاذ:** 27 ديسمبر 2026  
**الناشر:** Northfield Software LTD (Maani Singh)  
**العنوان:** 89 Queens Head Road, Birmingham, UK  
**اتصال الدعم والخصوصية:** `maanindersinghsidhu@gmail.com` · `+447821354276`  
**رابط السياسة المضاف:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#box-metric

## 1. القياس المحلي أولاً وعدم وجود حساب إلزامي
تعمل وظائف معايرة BoxMetric الأساسية وعمليات حساب الوزن الحجمي ومحاكاة التقليص ثلاثي الأبعاد وتصدير CSV **بنسبة 100% محلياً على جهازك** دون إنشاء حساب أو تحميل إطارات الكاميرا.

## 2. الوصول إلى الكاميرا والصور
- **إذن الكاميرا (`android.permission.CAMERA`):** يُستخدم حصرياً لعرض نافذة معايرة الطرود المباشرة عبر CameraX وتجميد الإطار على الجهاز اختيارياً.
- لا يتم تسجيل إطارات الكاميرا أو تخزينها عن بُعد أو مشاركتها مع أي معلنين خارجيين.

## 3. ميزات Pro الاختيارية (التعبئة بالذكاء الاصطناعي والمزامنة)
إذا اخترت الترقية إلى BoxMetric Pro وفعّلت ميزات السحابة:
- **تسجيل الدخول عبر Google وFirebase Auth:** مصادقة اختيارية مرتبطة بحسابك (`uid`) فقط عند النقر فوق **تسجيل الدخول باستخدام Google**.
- **مزامنة Cloud Firestore:** تتم مزامنة أبعاد طرودك المحفوظة وصناديق SKU ومقومات النقل الخاصة بك ضمن مسارك الخاص `/users/{uid}/`.
- **معبئ الذكاء الاصطناعي Gemini 2.5 Flash:** عند تحليل العناصر على الطاولة، يتم إرسال الوصف والصورة الاختيارية إلى Firebase AI Logic حصرياً لإرجاع توصية منظمة للصندوق.

## 4. صفر إعلانات وصفر أدوات تتبع
لا يحتوي BoxMetric على أي أدوات SDK للإعلانات أو تحليلات سلوكية، ولا يبيع أي بيانات شخصية.

## 5. حذف البيانات والاتصال
يمكنك حذف القياسات المحلية في أي وقت في السجل، أو تسجيل الخروج من المزامنة في الإعدادات، أو طلب حذف السجلات السحابية عبر إرسال بريد إلكتروني إلى `maanindersinghsidhu@gmail.com`.
'''
    }
}

i18n_dir = r'D:\App Factory\apps\box-metric\docs\i18n'
os.makedirs(i18n_dir, exist_ok=True)

for dloc, contents in docs_data.items():
    # README.<dloc>.md
    readme_path = os.path.join(i18n_dir, f'README.{dloc}.md')
    with open(readme_path, 'w', encoding='utf-8') as f:
        f.write(contents['readme'])
        
    # PRIVACY_POLICY.<dloc>.md
    privacy_path = os.path.join(i18n_dir, f'PRIVACY_POLICY.{dloc}.md')
    with open(privacy_path, 'w', encoding='utf-8') as f:
        f.write(contents['privacy'])

print("All translated documentation generated successfully!")
