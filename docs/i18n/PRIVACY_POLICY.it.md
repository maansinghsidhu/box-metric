# Informativa sulla Privacy — BoxMetric (`com.northfield.boxmetric`)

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
