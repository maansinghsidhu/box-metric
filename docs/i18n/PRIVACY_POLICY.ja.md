# プライバシーポリシー — BoxMetric (`com.northfield.boxmetric`)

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
