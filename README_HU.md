# ANIME SINGULARITY ∞ – Android v1.0

## Mi működik ebben az MVP-ben?
- Natív Android alkalmazás Kotlin nyelven.
- Sötét, neonlila felület.
- Animekeresés az AniList GraphQL API-ján.
- Karakterkeresés az AniList GraphQL API-ján.
- Találatok, alapadatok, leírás és adatlap-hivatkozás.

## Mi nincs még benne?
- Gemini / Claude / OpenAI modellek integrációja.
- trace.moe és SauceNAO képfelismerés.
- Képfeltöltéses jelenetkeresés.
- Saját backend, felhasználói fiók és adatbázis.

Ezeket a következő verziókban lehet hozzáadni. A több AI-modell valós API-integrációt és szolgáltatói hozzáférést igényel; a prompt önmagában nem futtatja őket.

## APK készítése Android Studio segítségével
1. Telepítsd az Android Studio stabil verzióját.
2. Csomagold ki az `AnimeSingularityAndroid.zip` fájlt.
3. Android Studio → Open → válaszd ki az `AnimeSingularityAndroid` mappát.
4. Várd meg a Gradle szinkronizálását és az Android SDK letöltését.
5. Build → Build Bundle(s) / APK(s) → Build APK(s).
6. Az APK tipikus helye: `app/build/outputs/apk/debug/app-debug.apk`.

## Követelmények
- Android Studio
- JDK 17
- Android SDK 35
- Internetkapcsolat az AniList kereséshez és a Gradle függőségek letöltéséhez

## Technikai adatok
- Application ID: `com.animesingularity.app`
- Minimum Android: API 23
- Target SDK: 35
- AniList GraphQL: `https://graphql.anilist.co`

Az alkalmazás nem tartalmaz fizetős API-kulcsot. Az AniList nyilvános GraphQL API-ját használja.
