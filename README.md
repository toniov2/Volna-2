<div align="center">

<img src="docs/images/volna_icon.jpg" alt="Логотип Волна Audio Client" width="124" style="border-radius: 28px;" />

# Волна Audio Client

**Hi-Res аудиоплеер для Android и планшетов в эстетике Material 3 Expressive**

*Уникальный главный экран с bento-плитками, редакционная студия текстов песен в реальном времени, плавный волновой прогресс-бар с полной остановкой на паузе, выразительный морфинг кнопок, 3D Cover Flow, 64-битный DSP и глубокая интеграция со Spotify.*

<p>
  <a href="https://github.com/toniov2/Volna/releases"><img src="https://img.shields.io/badge/Скачать_APK-Beta_Release-9ACBFB?style=for-the-badge&logo=android&logoColor=0E141B" alt="Download APK" /></a>
  <a href="https://toniov2.github.io/Volna/"><img src="https://img.shields.io/badge/Живое_демо-Material_Web-CBBFFE?style=for-the-badge&logo=googlechrome&logoColor=0E141B" alt="Live Demo" /></a>
  <a href="#-интеграция-со-spotify-oauth-20-pkce"><img src="https://img.shields.io/badge/Spotify-OAuth_2.0_PKCE-83DCC7?style=for-the-badge&logo=spotify&logoColor=0E141B" alt="Spotify PKCE" /></a>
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

[О проекте](#-о-проекте) • [Скриншоты](#-витрина-интерфейса) • [Возможности](#-ключевые-возможности) • [Архитектура](#-архитектура) • [Spotify PKCE](#-интеграция-со-spotify-oauth-20-pkce) • [Сборка и тесты](#-сборка-и-тесты) • [Вдохновение](#-вдохновение-и-благодарности)

</div>

---

## 🎯 О проекте

**Волна (Volna)** — это современный нативный аудиоплеер для Android, спроектированный с акцентом на визуальную тишину, выразительную тактильную физику **Material 3 Expressive** и студийное качество звучания.

Каждая деталь продумана для ежедневного прослушивания: от нового адаптивного значка и шрифтовой пары **Onest + Golos Text** с безупречной кириллицей до бесшовных пружинных переходов и студии текстов песен, которая дышит в цвет обложки альбома.

---

## 📸 Витрина интерфейса

| Плеер • Активная волна | Плеер • Янтарная палитра | Плеер • Остановка на паузе | Главный экран | Профиль и настройки |
| :---: | :---: | :---: | :---: | :---: |
| <img src="docs/images/real_player_playing.png" alt="Плеер Волна с активной волной" width="175" /> | <img src="docs/images/real_player_amber.png" alt="Плеер Волна с янтарной темой" width="175" /> | <img src="docs/images/real_player_paused.png" alt="Плеер Волна на паузе" width="175" /> | <img src="docs/images/real_home.png" alt="Главный экран Волна" width="175" /> | <img src="docs/images/real_profile.png" alt="Профиль и настройки" width="175" /> |

<div align="center">

| Адаптивный режим для планшетов (`NavigationRail` и сплит-панели) |
| :---: |
| <img src="docs/images/volna_tablet.jpg" alt="Планшетный режим Волна" width="560" /> |

</div>

---

## ✨ Ключевые возможности

<table>
<tr>
<td width="50%" valign="top">

### 🏠 Обновлённый главный экран
- **Карточка-студия «Ваш микс»:** широкоформатный заголовок без обрезаний, стопка из 3 обложек, морфинг кнопок *Слушать* и *Перемешать*.
- **Bento-сетка 2×2:** быстрый доступ к *Любимым*, *Радио-потоку*, *Открытиям* и *Офлайн-коллекции*.
- **Чипы настроений:** мгновенная фильтрация и запуск умных миксов с морфингом скруглений.
- **Типографика Onest + Golos Text:** тонкие, воздушные начертания с нативной поддержкой кириллицы и латиницы.

</td>
<td width="50%" valign="top">

### 📝 Студия текстов в реальном времени
- **Атмосферный фон без рамок:** живое градиентное свечение в цвет обложки, плавно замирающее на паузе.
- **Чистая типографика:** крупная активная строка без громоздких прямоугольных подложек, мягкое затухание и пружинный масштаб.
- **Короткие переключатели `LRC` / `TXT`:** мгновенный поиск в **LRCLIB**, встроенный редактор и полноэкранный режим погружения.
- **Волновой сикбар и транспорт:** плавное управление прямо из экрана текста.

</td>
</tr>
<tr>
<td width="50%" valign="top">

### 🌊 Волновой визуализатор и морфинг
- **Гладкая синусоида:** `WavyProgressSeekBar` и `VolnaAudioVisualizer` (*Волна*, *Аврора*, *Спектр*, *Точки*) с ореолом и **полной остановкой на паузе**.
- **Выразительный морфинг кнопок:** скругления и форма плавно меняются при переключении *Play/Pause* и при нажатии (без «проваливания» кнопок внутрь).
- **Кинематографичная смена обложки:** направленный слайд на `420 мс` при переключении трека кнопками и пальцем.
- **Плавное сворачивание:** кнопка сворачивания сверху мягко возвращает плеер в мини-плеер с той же траекторией, что и жест.

</td>
<td width="50%" valign="top">

### ⚙️ Настройки Material 3 Expressive
- **Чёткая тональная иерархия:** сгруппированные карточки *Звук и медиатека*, *Внешний вид и поведение*, *Система и аккаунт*.
- **Яркие тональные бейджи:** выразительные скруглённые контейнеры иконок и капсулы-стрелки.
- **Гибкая кастомизация:** 10 палитр (включая свой HEX-цвет), AMOLED-режим, прозрачность, стили обложки, скорость анимации, живой поиск по настройкам.
- **Импорт плейлистов:** поддержка файлов плейлистов и умный авто-сканер папок SAF/MediaStore.

</td>
</tr>
<tr>
<td width="50%" valign="top">

### 🎛️ Hi-Res аудиодвижок и 64-bit DSP
- **Поддержка lossless:** `FLAC`, `WAV`, `ALAC`, `OPUS`, `OGG`, `MP3`, отображение битрейта и частоты дискретизации.
- **10-полосный 64-bit Float EQ:** диапазон `31 Гц – 16 кГц`, Bass Boost, 3D Virtualizer, баланс `L/R`, нормализация громкости и моно-режим.
- **Auto-EQ профили Bluetooth:** автоматическое запоминание настроек под каждые наушники.
- **Экран Redmi Buds TWS:** кольца заряда `L / R / Кейс` и информация о кодеке.

</td>
<td width="50%" valign="top">

### 📱 3D Cover Flow и адаптивность
- **Cover Flow в альбомной ориентации:** объёмная карусель обложек для компактных телефонов при повороте экрана.
- **Полная адаптация под планшеты:** `WindowSizeClass`, `NavigationRail`, сплит-панель настроек и широкоформатная студия текстов.
- **4 виджета рабочего стола:** компактный, расширенный, квадратный и «Ваш микс».
- **Двуязычный интерфейс:** мгновенное переключение **Русский / English**.

</td>
</tr>
</table>

---

## 🏗️ Архитектура

```text
app/src/main/java/com/example/
├── data/
│   ├── local/        # DataStore (PrefsDataStore), кэш, MediaStore, SAF-сканер, импорт плейлистов
│   ├── model/        # Неизменяемые UI-модели (Track, PlaybackUiState, AudioCapabilitiesReport)
│   └── remote/       # Spotify OAuth 2.0 PKCE + LRCLIB клиент + Wikipedia об артистах
├── player/           # Media3 ExoPlayer, VolnaPlaybackService, 64-bit DSP, LrcParser, TWS-инспектор
├── ui/
│   ├── components/   # Морфинг-компоненты, WavyProgressSeekBar, LastWaveRefreshIndicator, шторки
│   ├── screens/      # HomeScreen, SearchScreen, LibraryScreen, PlayerOverlay, SyncedLyricsView, SettingsScreen
│   ├── theme/        # Material 3 Expressive палитры, Onest + Golos Text, VolnaMotion
│   └── i18n/         # Полная локализация RU / EN
└── widget/           # 4 адаптивных виджета для рабочего стола Android
```

---

## 🎧 Интеграция со Spotify (OAuth 2.0 PKCE)

1. Создайте приложение в [Spotify Developer Dashboard](https://developer.spotify.com/dashboard).
2. Добавьте Redirect URI: `volna://spotify-callback`.
3. В режиме *Development Mode* добавьте свой email во вкладку **User Management**.
4. Укажите `Client ID` в **Настройки → Аккаунты → Spotify** или через переменную окружения `SPOTIFY_CLIENT_ID`.

---

## 🌐 Веб-сайт витрины (Material Web)

Интерактивный сайт находится в `docs/index.html` и корневом `index.html` (готово для **GitHub Pages**). Сайт использует настоящие веб-компоненты **Material Design 3** ([MDUI 2](https://github.com/zhdxiong/mdui) — Material 3 Web Components), живой `<canvas>` с волновым визуализатором, переключатель палитр, светлую/тёмную тему и переключатель языка **RU / EN**.

---

## 🧪 Сборка и тесты

```bash
# Запустить все модульные и Robolectric-тесты
./gradlew :app:testDebugUnitTest --console=plain

# Собрать Debug APK
./gradlew assembleDebug
```

---

## 🗺️ Дорожная карта

- [x] Новый адаптивный значок и шрифты `Onest` + `Golos Text`
- [x] Редизайн главного экрана (карточка-студия «Ваш микс» + bento-плитки 2×2)
- [x] Редизайн студии текстов в реальном времени (атмосферный градиент без рамок)
- [x] Материальные сгруппированные карточки настроек с тональными бейджами
- [x] Исправлены морфинг кнопок, анимация смены обложки и сворачивание плеера
- [ ] Синхронизированная караоке-подсветка по словам (word-by-word LRC/TTML)
- [ ] Программное аудио-ядро на Rust (FFI) для сверхбыстрого анализа спектра и декодирования ReplayGain
- [ ] Интеграция Android Auto и Wear OS компаньона

---

## 💡 Вдохновение и благодарности

Проект вдохновлён лучшими открытыми и авторскими музыкальными клиентами и дизайн-системами:

- **[LastWave](https://github.com/)** — за вдохновение спокойной типографической эстетикой, чистыми палитрами, индикатором обновления с вращающимися формами и идеей бесконечного радио.
- **[Pixel Player](https://github.com/)** — за вдохновение expressiveness **Material 3 Expressive**, сгруппированными настройками, тактильными жестами и вниманием к деталям интерфейса.
- **[material-components/material-web](https://github.com/material-components/material-web)** — официальные веб-компоненты Material Design 3 от Google.
- **[zhdxiong/mdui](https://github.com/zhdxiong/mdui)** — современная библиотека Material 3 Web Components, используемая на промо-сайте.
- **[matraic/m3e](https://github.com/matraic/m3e)** и **[appoxy/material](https://github.com/appoxy/material)** — сообщества и открытые библиотеки компонентов Material 3 Expressive для веба.
- **[LRCLIB](https://lrclib.net/)** — открытая база синхронизированных текстов песен.
- **[AndroidX Media3](https://developer.android.com/media/media3)** — надёжный аудиодвижок нового поколения.

---

<div align="center">

Сделано с вниманием к звуку, движению и тишине.

</div>
