# Política de Privacidad — BoxMetric (`com.northfield.boxmetric`)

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
