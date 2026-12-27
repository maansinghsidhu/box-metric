import os

fastlane_data = {
    'en-US': {
        'title': 'BoxMetric: Parcel Dim Ruler',
        'short': 'Snap a parcel beside any standard card to lock exact L×W×H and dim weight.',
        'full': 'BoxMetric replaces drift-prone ARCore rulers with an offline 4-Corner Planar Homography Card Calibrator calibrated against any ISO/IEC 7810 ID-1 card (85.60 × 53.98 mm), paired with an interactive 3D Isometric Box Unfold & Height-Trim Cutdown Simulator.\n\nKey Features:\n• CameraX 4-Corner Planar Homography Card Calibrator\n• USPS (166), UPS/FedEx (139) & Intl (5000 cm³/kg) Matrix\n• 3D Isometric Unfold & Height-Trim Cutdown Simulator\n• Quick Settings Tile & Glance Widget\n• Single-Parcel Text Spec & CSV Export\n• Gemini 2.5 Flash Multimodal Tabletop Packer (Pro)\n• Branded PDF Packing Slip & Surcharge Audit (Pro)\n• Custom Negotiated Carrier Divisors (Pro)\n• Multi-Device Google Sign-In + Cloud Firestore Sync (Pro)\n\nPublished by Northfield Software LTD.',
        'changelog': 'Initial release of BoxMetric: optical parcel card calibration, 3D box cutdown simulator, carrier dim-weight matrix, and Gemini 2.5 Flash AI packing.'
    },
    'es-ES': {
        'title': 'BoxMetric: Regla de Paquetes',
        'short': 'Coloca una tarjeta junto al paquete para bloquear L×An×Al y peso dimensional.',
        'full': 'BoxMetric reemplaza las reglas ARCore inestables con un calibrador óptico de tarjetas de 4 esquinas (ISO/IEC 7810 ID-1), junto con un simulador interactivo de despliegue isométrico 3D y corte de altura.\n\nCaracterísticas principales:\n• Calibrador óptico con tarjeta de referencia\n• Matriz de peso dimensional USPS, UPS/FedEx e internacional\n• Simulador de reducción de cajas en 3D\n• Widget Glance y mosaico de ajustes rápidos\n• Exportación de especificaciones a CSV\n• Empacador de mesa Gemini 2.5 Flash (Pro)\n• Comprobante de empaque PDF y auditoría (Pro)\n• Divisores de transportista personalizados (Pro)\n• Sincronización Cloud Firestore (Pro)\n\nPublicado por Northfield Software LTD.',
        'changelog': 'Lanzamiento inicial de BoxMetric: calibración óptica de paquetes, simulador de reducción 3D y empaque con Gemini AI.'
    },
    'pt-BR': {
        'title': 'BoxMetric: Réguas de Pacotes',
        'short': 'Fotografe um pacote ao lado de um cartão para medir C×L×A e peso cúbico.',
        'full': 'O BoxMetric substitui réguas ARCore imprecisas por um calibrador homográfico planar de 4 cantos calibrado com qualquer cartão ISO/IEC 7810 ID-1, associado a um simulador interativo de desdobramento 3D.\n\nPrincipais recursos:\n• Calibração por cartão de referência\n• Matriz de peso dimensional USPS, UPS/FedEx e Intl\n• Simulador 3D de corte e redução de caixas\n• Widget Glance e Atalho de Configurações\n• Exportação de especificações e CSV\n• Empacotador de mesa Gemini 2.5 Flash (Pro)\n• Comprovante PDF e auditoria (Pro)\n• Divisores de transportadora personalizados (Pro)\n• Sincronização Cloud Firestore (Pro)\n\nPublicado por Northfield Software LTD.',
        'changelog': 'Lançamento inicial do BoxMetric: calibração óptica de pacotes, simulador de redução 3D e empacotamento com Gemini AI.'
    },
    'fr-FR': {
        'title': 'BoxMetric: Règle de Colis',
        'short': 'Cadrez un colis près d\'une carte pour mesurer L×l×H et le poids volumétrique.',
        'full': 'BoxMetric remplace les règles ARCore par un étalonneur optique de carte à homographie planaire à 4 coins (ISO/IEC 7810 ID-1), associé à un simulateur interactif de dépliage 3D.\n\nFonctionnalités clés :\n• Étalonneur optique par carte de référence\n• Matrice de poids volumétrique USPS, UPS/FedEx et Intl\n• Simulateur 3D de réduction de cartons\n• Widget Glance et tuile de paramètres rapides\n• Exportation de spécifications et CSV\n• Emballeur de table Gemini 2.5 Flash (Pro)\n• Bon de colisage PDF personnalisé (Pro)\n• Diviseurs de transporteur personnalisés (Pro)\n• Synchronisation Cloud Firestore (Pro)\n\nPublié par Northfield Software LTD.',
        'changelog': 'Première version de BoxMetric : étalonnage optique, simulateur 3D et emballage Gemini AI.'
    },
    'de-DE': {
        'title': 'BoxMetric: Paket-Lineal',
        'short': 'Paket neben Karte platzieren, um L×B×H und Volumengewicht zu messen.',
        'full': 'BoxMetric ersetzt ungenaue ARCore-Lineale durch einen optischen 4-Ecken-Kartenkalibrator (ISO/IEC 7810 ID-1) mit interaktivem 3D-Kartonabwicklungs- und Kürzungssimulator.\n\nHauptmerkmale:\n• Optische Kartenkalibrierung\n• Volumengewichtsmatrix für USPS, UPS/FedEx & Intl\n• 3D-Kartonkürzungssimulator\n• Glance-Widget & Schnelleinstellungskachel\n• CSV-Export\n• Gemini 2.5 Flash Tischpacker (Pro)\n• Gebrandeter PDF-Packzettel (Pro)\n• Benutzerdefinierte Frachtführerdivisoren (Pro)\n• Cloud Firestore Synchronisierung (Pro)\n\nVeröffentlicht von Northfield Software LTD.',
        'changelog': 'Erstveröffentlichung von BoxMetric: optische Paketkalibrierung, 3D-Kartonkürzung und Gemini AI.'
    },
    'it-IT': {
        'title': 'BoxMetric: Righello Pacchi',
        'short': 'Inquadra un pacco vicino a una carta per calcolare L×P×A e peso dimensionale.',
        'full': 'BoxMetric sostituisce i righelli ARCore con un calibratore ottico a 4 angoli (ISO/IEC 7810 ID-1), abbinato a un simulatore interattivo 3D di apertura e riduzione scatole.\n\nCaratteristiche principali:\n• Calibratore ottico con carta di riferimento\n• Matrice peso dimensionale USPS, UPS/FedEx e Intl\n• Simulatore 3D di riduzione scatole\n• Widget Glance e riquadro impostazioni rapide\n• Esportazione specifiche e CSV\n• Imballatore da tavolo Gemini 2.5 Flash (Pro)\n• Ricevuta di imballaggio PDF personalizzata (Pro)\n• Divisori corriere personalizzati (Pro)\n• Sincronizzazione Cloud Firestore (Pro)\n\nPubblicato da Northfield Software LTD.',
        'changelog': 'Rilascio iniziale di BoxMetric: calibrazione ottica, simulatore 3D e imballaggio Gemini AI.'
    },
    'ja-JP': {
        'title': 'BoxMetric: 小包ディメンション定規',
        'short': 'カードの横で小包を撮影し、正確な寸法と容積重量を瞬時にロック。',
        'full': 'BoxMetricは、不安定なARCore定規を排除し、ISO/IEC 7810 ID-1カードを用いた4隅平面ホモグラフィ光学キャリブレーターと、3Dアイソメトリック展開・高さトリミングシミュレーターを提供します。\n\n主な機能：\n• カメラX 4隅平面ホモグラフィカードキャリブレーター\n• USPS（166）、UPS/FedEx（139）、国際マトリックス\n• 3Dアイソメトリック箱展開・カットダウンシミュレーター\n• クイック設定タイル＆Glanceウィジェット\n• 単一小包テキスト仕様＆CSVエクスポート\n• Gemini 2.5 Flash マルチモーダルテーブルパッカー（Pro）\n• ブランド付きPDF梱包明細書（Pro）\n• カスタムキャリア交渉済み除数（Pro）\n• マルチデバイスGoogleサインイン＋クラウド同期（Pro）\n\nNorthfield Software LTD. が提供します。',
        'changelog': 'BoxMetricの初期リリース：光学式カードキャリブレーション、3D箱カットダウンシミュレーター、Gemini AIパッキング。'
    },
    'ko-KR': {
        'title': 'BoxMetric: 소포 치수 측정기',
        'short': '카드 옆에 소포를 두고 정확한 가로·세로·높이와 부피 중량을 측정하세요.',
        'full': 'BoxMetric은 불안정한 ARCore 측정기를 대신하여 ISO/IEC 7810 ID-1 카드 기반의 4코너 평면 호모그래피 광학 보정기와 3D 등각 투영 상자 전개 및 높이 절단 시뮬레이터를 제공합니다.\n\n주요 기능:\n• CameraX 4코너 평면 호모그래피 카드 보정기\n• USPS(166), UPS/FedEx(139) 및 국제 매트릭스\n• 3D 등각 투영 상자 전개 및 높이 절단 시뮬레이터\n• 빠른 설정 타일 및 Glance 위젯\n• 단일 소포 텍스트 사양 및 CSV 수출\n• Gemini 2.5 Flash 멀티모달 테이블 패커 (Pro)\n• 브랜드 PDF 포장 명세서 (Pro)\n• 사용자 정의 운송사 제수 (Pro)\n• 멀티디바이스 Google 로그인 + 클라우드 동기화 (Pro)\n\nNorthfield Software LTD에서 발행함.',
        'changelog': 'BoxMetric 최초 출시: 광학 카드 보정, 3D 상자 절단 시뮬레이터, Gemini AI 패킹.'
    },
    'zh-CN': {
        'title': 'BoxMetric: 快递包裹尺寸测量仪',
        'short': '将包裹放置在标准卡片旁拍照，精准锁定长宽高与体积重量。',
        'full': 'BoxMetric 用基于 ISO/IEC 7810 ID-1 卡片的 4 角平面单应性光学校准器取代了易漂移的 ARCore 尺子，并配备交互式 3D 等轴纸箱展开与高度修剪裁剪模拟器。\n\n核心功能：\n• CameraX 4角平面单应性卡片校准器\n• USPS (166)、UPS/FedEx (139) 及国际运费矩阵\n• 3D等轴纸箱展开与裁剪高度模拟器\n• 快速设置磁贴与Glance小部件\n• 单包裹文本规格与CSV导出\n• Gemini 2.5 Flash 多模态桌面打包器 (Pro)\n• 品牌化PDF装箱单与 surcharge 审计 (Pro)\n• 自定义承运商协定除数 (Pro)\n• 多设备Google登录 + 云端Firestore同步 (Pro)\n\n由 Northfield Software LTD. 发布。',
        'changelog': 'BoxMetric 首次发布：光学卡片校准、3D纸箱裁剪模拟器、承运商体积重量矩阵与 Gemini AI 打包。'
    },
    'hi-IN': {
        'title': 'BoxMetric: पार्सल डायमेंशन रूलर',
        'short': 'सटीक L×W×H और वॉल्यूमेट्रिक वजन लॉक करने के लिए किसी भी मानक कार्ड के पास पार्सल रखें।',
        'full': 'BoxMetric किसी भी ISO/IEC 7810 ID-1 कार्ड के विरुद्ध कैलिब्रेटेड 4-कॉर्नर प्लानर होमोग्राफी कार्ड कैलिब्रेटर और इंटरैक्टिव 3D आइसोमेट्रिक बॉक्स अनफोल्ड सिम्युलेटर प्रदान करता है।\n\nप्रमुख विशेषताทें:\n• CameraX 4-कॉर्नर प्लानर होमोग्राफी कार्ड कैलिब्रेटर\n• USPS, UPS/FedEx और अंतरराष्ट्रीय मैट्रिक्स\n• 3D आइसोमेट्रिक बॉक्स अनफोल्ड और हाइट-ट्रिम सिम्युलेटर\n• क्विक सेटिंग्स टाइल और विजेट\n• CSV निर्यात\n• Gemini 2.5 Flash टेबल पैकर (Pro)\n• ब्रांडेड PDF पैकिंग स्लिप (Pro)\n• कस्टम कैरियर डिवाइज़र (Pro)\n• क्लाउड सिंक (Pro)\n\nNorthfield Software LTD द्वारा प्रकाशित।',
        'changelog': 'BoxMetric का प्रारंभिक रिलीज़: ऑप्टिकल कार्ड कैलिब्रेशन, 3D बॉक्स कटडाउन और Gemini AI।'
    },
    'id': {
        'title': 'BoxMetric: Penggaris Dimensi Paket',
        'short': 'Letakkan paket di sebelah kartu standar untuk mengunci ukuran P×L×T dan berat dim.',
        'full': 'BoxMetric menggantikan penggaris ARCore dengan kalibrator kartu homografi planar 4 sudut (ISO/IEC 7810 ID-1), ditambah simulator lipatan isometrik 3D interaktif.\n\nFitur Utama:\n• Kalibrator kartu optik CameraX\n• Matriks berat dimensi USPS, UPS/FedEx & Intl\n• Simulator pemotongan kotak 3D\n• Widget Glance & Tombol Pengaturan Cepat\n• Ekspor CSV\n• Gemini 2.5 Flash Table Packer (Pro)\n• Slip pengiriman PDF bermerek (Pro)\n• Divisory kurir kustom (Pro)\n• Sinkronisasi Cloud Firestore (Pro)\n\nDipublikasikan oleh Northfield Software LTD.',
        'changelog': 'Rilis perdana BoxMetric: kalibrasi kartu optik, simulator pemotongan kotak 3D, dan pengepakan Gemini AI.'
    },
    'tr-TR': {
        'title': 'BoxMetric: Paket Boyut Cetveli',
        'short': 'Tam U×G×Y ve hacimsel ağırlığı kilitlemek için paketi bir kartın yanına koyun.',
        'full': 'BoxMetric, kararsız ARCore cetvellerini herhangi bir ISO/IEC 7810 ID-1 karta karşı kalibre edilmiş 4 Köşeli Düzlemsel Homografi Kart Kalibratörü ve interaktif 3D Kutu Açılım Simülatörü ile değiştirir.\n\nTemel Özellikler:\n• CameraX 4 Köşeli Kart Kalibratörü\n• USPS, UPS/FedEx ve Uluslararası Ağırlık Matrisi\n• 3D İzometrik Kutu Açılım ve Yükseklik Kırpma Simülatörü\n• Glance Widget & Hızlı Ayarlar Kutucuğu\n• CSV Dışa Aktarma\n• Gemini 2.5 Flash Masaüstü Paketleyici (Pro)\n• Markalı PDF Paketleme Fişi (Pro)\n• Özel Taşıyıcı Bölenleri (Pro)\n• Cloud Firestore Senkronizasyonu (Pro)\n\nNorthfield Software LTD. tarafından yayınlanmıştır.',
        'changelog': 'BoxMetric ilk sürümü: optik kart kalibrasyonu, 3D kutu kesme simülatörü ve Gemini AI paketleme.'
    },
    'ar': {
        'title': 'BoxMetric: مسطرة أبعاد الطرود',
        'short': 'ضع طرداً بجوار أي بطاقة قياسية لضبط الطول والعرض والارتفاع والوزن الحجمي بدقة.',
        'full': 'يستبدل BoxMetric مسطورات ARCore بمعايرة بصرية متطورة للبطاقات رباعية الزوايا (ISO/IEC 7810 ID-1)، إلى جانب محاكاة تفاعلية ثلاثية الأبعاد لفرد الصناديق وتقليص الارتفاع.\n\nالميزات الرئيسية:\n• معايرة بصرية للكارد عبر CameraX\n• مصفوفة الوزن الحجمي لـ USPS وUPS/FedEx والدولي\n• محاكاة فرد الصناديق ثلاثية الأبعاد وتقليص الارتفاع\n• عنصر واجهة مستخدم Glance ومربع الإعدادات السريعة\n• تصدير المواصفات بصيغة CSV\n• معبئ الطاولة Gemini 2.5 Flash (Pro)\n• إيصال تعبئة PDF مخصص (Pro)\n• مقومات النقل المخصصة (Pro)\n• مزامنة Cloud Firestore السحابية (Pro)\n\nنُشر بواسطة Northfield Software LTD.',
        'changelog': 'الإصدار الأول من BoxMetric: معايرة بصرية للبطاقات، ومحاكاة تقليص الصناديق ثلاثية الأبعاد، وتعبئة Gemini AI.'
    }
}

base_dir = r'D:\App Factory\apps\box-metric\fastlane\metadata\android'

for locale, content in fastlane_data.items():
    loc_dir = os.path.join(base_dir, locale)
    changelog_dir = os.path.join(loc_dir, 'changelogs')
    os.makedirs(changelog_dir, exist_ok=True)
    
    # 1. title.txt <= 30 chars
    title_text = content['title']
    if len(title_text) > 30:
        print(f"WARNING: title for {locale} is {len(title_text)} chars (>30): {title_text}")
    with open(os.path.join(loc_dir, 'title.txt'), 'w', encoding='utf-8') as f:
        f.write(title_text)
        
    # 2. short_description.txt <= 80 chars
    short_text = content['short']
    if len(short_text) > 80:
        print(f"WARNING: short desc for {locale} is {len(short_text)} chars (>80): {short_text}")
    with open(os.path.join(loc_dir, 'short_description.txt'), 'w', encoding='utf-8') as f:
        f.write(short_text)
        
    # 3. full_description.txt <= 3500 chars
    full_text = content['full']
    if len(full_text) > 3500:
        print(f"WARNING: full desc for {locale} is {len(full_text)} chars (>3500)")
    with open(os.path.join(loc_dir, 'full_description.txt'), 'w', encoding='utf-8') as f:
        f.write(full_text)
        
    # 4. changelogs/10000.txt <= 450 chars
    changelog_text = content['changelog']
    if len(changelog_text) > 450:
        print(f"WARNING: changelog for {locale} is {len(changelog_text)} chars (>450)")
    with open(os.path.join(changelog_dir, '10000.txt'), 'w', encoding='utf-8') as f:
        f.write(changelog_text)

print("All Fastlane metadata generated successfully!")
