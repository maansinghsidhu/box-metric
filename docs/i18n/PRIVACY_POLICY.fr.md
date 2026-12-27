# Politique de Confidentialité — BoxMetric (`com.northfield.boxmetric`)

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
