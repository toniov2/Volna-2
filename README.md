<div align="center">

<img src="docs/images/volna_icon.jpg" alt="Volna Audio Client logo" width="124" style="border-radius: 28px;" />

# Volna Audio Client

**Hi-Res аудиоплеер для Android и планшетов в эстетике Material 3 Expressive**

*Чистый открытый главный экран, плавный морфинг мини-плеера в полноэкранный, энергоэффективные анимации с авто-паузой, студия текстов песен в реальном времени, 3D Cover Flow, 64-битный DSP и вход Spotify через Chrome Custom Tabs (Google / Facebook / Apple / Email).*

<p>
  <a href="https://github.com/toniov2/Volna/releases"><img src="https://img.shields.io/badge/Скачать_APK-0.3.2--beta-9ACBFB?style=for-the-badge&logo=android&logoColor=0E141B" alt="Download APK" /></a>
  <a href="https://toniov2.github.io/Volna/"><img src="https://img.shields.io/badge/Живое_демо-Material_Web-CBBFFE?style=for-the-badge&logo=googlechrome&logoColor=0E141B" alt="Live Demo" /></a>
  <a href="#-spotify-oauth-20-pkce"><img src="https://img.shields.io/badge/Spotify-OAuth_2.0_PKCE-83DCC7?style=for-the-badge&logo=spotify&logoColor=0E141B" alt="Spotify PKCE" /></a>
  <a href="https://github.com/toniov2/Volna/issues"><img src="https://img.shields.io/badge/Баг--репорты-Issues-FFB4AB?style=for-the-badge&logo=github&logoColor=0E141B" alt="Issues" /></a>
</p>

<p>
  <img src="https://img.shields.io/badge/Kotlin-2.x-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203%20Expressive-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Media3-ExoPlayer%20Hi--Res-00C853?style=flat-square" alt="Media3 ExoPlayer" />
  <img src="https://img.shields.io/badge/Typography-Onest%20%2B%20Golos%20Text-1F608F?style=flat-square" alt="Typography" />
  <img src="https://img.shields.io/badge/Audio-64--bit%20Float%20DSP-E7CE9B?style=flat-square" alt="64-bit DSP" />
  <img src="https://img.shields.io/badge/Languages-RU%20%7C%20EN-38BDF8?style=flat-square" alt="RU | EN" />
</p>

[О проекте](#-о-проекте) • [Скриншоты](#-интерфейс) • [Возможности](#-ключевые-возможности) • [Архитектура](#-архитектура) • [Spotify PKCE](#-spotify-oauth-20-pkce) • [Сборка и CI](#-сборка-тесты-и-ci)

</div>

---

## 🎯 О проекте

**Volna** — современный нативный аудиоплеер для Android, спроектированный с акцентом на визуальную чистоту **Material 3 Expressive**, энергоэффективность, предсказуемые пружинные жесты и студийное качество звучания.

---

## 📸 Интерфейс

| Плеер • Активная волна | Плеер • Янтарная палитра | Плеер • Пауза | Главный экран | Профиль и настройки |
| :---: | :---: | :---: | :---: | :---: |
| <img src="docs/images/real_player_playing.png" alt="Volna плеер с активной волной" width="175" /> | <img src="docs/images/real_player_amber.png" alt="Volna плеер с янтарной палитрой" width="175" /> | <img src="docs/images/real_player_paused.png" alt="Volna плеер на паузе" width="175" /> | <img src="docs/images/real_home.png" alt="Главный экран Volna" width="175" /> | <img src="docs/images/real_profile.png" alt="Профиль и настройки Volna" width="175" /> |

<div align="center">

| Адаптивный режим для планшетов (`NavigationRail` и сплит-панели) |
| :---: |
| <img src="docs/images/volna_tablet.jpg" alt="Планшетный режим Volna" width="560" /> |

</div>

---

## ✨ Ключевые возможности

<table>
<tr>
<td width="50%" valign="top">

### 🏠 Главный экран и Медиатека
- **Чистый открытый канвас «Ваш микс»:** коллаж обложек, крупные морфинг-кнопки *Слушать* и *Перемешать*, без лишних декоративных рядов.
- **Быстрые разделы и «Микс дня»:** мгновенный запуск *Любимых*, *Радио-потока*, *Новинок* и *Офлайн-коллекции*.
- **Удобные вкладки Медиатеки сверху:** крупные пилл-кнопки `48.dp` с иконками и подписями.
- **Эластичные свайпы на треках:** iOS-подобное действие для добавления в любимые, очередь и быстрых операций.

</td>
<td width="50%" valign="top">

### 🎛️ Мини-плеер, жесты и энергия
- **Бесшовный морфинг мини-плеера ↔ большого плеера:** втягивание и разворачивание по единой пружинной траектории.
- **Плавный Play/Pause и волна:** кнопка плавно перетекает между кругом и мягким скруглённым квадратом (сквирклом), с опциональной волной-импульсом.
- **Жесты:** свайп влево/вправо для смены трека, двойной тап — лайк с пульсом сердца, потяг вверх — развернуть, вниз — скрыть.
- **Энергоэффективность:** фоновые циклы анимации автоматически замирают на паузе и вне экрана; API 31+ `motionBlur` включается только на долю секунды при переходе вкладок.

</td>
</tr>
<tr>
<td width="50%" valign="top">

### 📝 Студия текстов и артистов
- **Живой градиент без рамок:** цвет свечения подстраивается под обложку и останавливается на паузе.
- **Синхронизация LRCLIB:** быстрый поиск, переключатели `LRC` / `TXT`, встроенный редактор и полноэкранный режим.
- **Карточки артистов:** строгий фильтр совпадений Wikipedia без случайных групп и аккуратный fallback на обложку.

</td>
<td width="50%" valign="top">

### 🔊 Hi-Res аудио, DSP и 3D Cover Flow
- **Lossless и форматы:** `FLAC`, `WAV`, `ALAC`, `OPUS`, `OGG`, `MP3` с отображением битрейта и частоты.
- **10-полосный 64-bit Float EQ:** `31 Гц – 16 кГц`, Bass Boost, 3D Virtualizer, баланс `L/R`, нормализация, моно, Auto-EQ под Bluetooth.
- **Надёжный 3D Cover Flow на смартфонах:** поворот телефона больше не включает планшетный интерфейс.
- **4 виджета рабочего стола** и мгновенное переключение **RU / EN**.

</td>
</tr>
</table>

---

## 🏗️ Архитектура

```text
app/src/main/java/com/example/
├── data/
│   ├── local/        # DataStore (PrefsDataStore), кэш, MediaStore, SAF-сканер, импорт плейлистов
│   ├── model/        # Неизменяемые модели (Track, PlaybackUiState, AudioCapabilitiesReport)
│   └── remote/       # Spotify OAuth 2.0 PKCE (Chrome Custom Tabs) + LRCLIB + Wikipedia
├── player/           # Media3 ExoPlayer, VolnaPlaybackService, 64-bit DSP, LrcParser, TWS-инспектор
├── ui/
│   ├── components/   # Морфинг-компоненты, WavyProgressSeekBar, Navigation Pill/Rail, Cover Flow
│   ├── screens/      # HomeScreen, SearchScreen, LibraryScreen, PlayerOverlay, SyncedLyricsView, SettingsScreen
│   ├── theme/        # Material 3 Expressive палитры, Onest + Golos Text, VolnaMotion
│   └── i18n/         # Полная локализация RU / EN
└── widget/           # 4 адаптивных виджета для рабочего стола Android
```

---

## 🎧 Spotify OAuth 2.0 PKCE

**Volna** открывает вход Spotify через системные **Chrome Custom Tabs** (с объявленным `<queries>` в `AndroidManifest.xml`), поэтому поддерживаются реальные браузерные сессии, вход через **Google**, **Facebook**, **Apple**, **Email** и ключи доступа (**passkeys**).

1. Создайте приложение в [Spotify Developer Dashboard](https://developer.spotify.com/dashboard).
2. Добавьте Redirect URI: `volna://spotify-callback`.
3. В режиме *Development Mode* добавьте свой email в **User Management**.
4. Укажите `Client ID` в **Настройки → Аккаунты → Spotify** или передайте через секрет `SPOTIFY_CLIENT_ID` (`.env` / GitHub Secrets).

---

## 🧪 Сборка, тесты и CI

```bash
# Запустить все модульные и Robolectric-тесты
./gradlew :app:testDebugUnitTest --console=plain

# Собрать Debug APK
./gradlew :app:assembleDebug
```

В репозитории настроен GitHub Actions workflow (`.github/workflows/build-apk.yml`): автоматически ставит JDK 21, Android SDK 36/36.1 и Gradle 9.3.1, прогоняет unit-тесты, собирает `Debug APK` (и `Release APK` при заданных секретах подписи `SIGNING_KEYSTORE_BASE64`, `STORE_PASSWORD`, `KEY_PASSWORD`) и при тегах `v*` публикует GitHub Release.

---

<div align="center">

**Volna** — сделано с вниманием к звуку, плавности и автономности.

</div>
