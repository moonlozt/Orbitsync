<div align="center">
  <br />
  <img src="app/src/main/res/drawable-nodpi/orbitsync_logo.png" alt="Orbitsync" width="116" />
  <h1>Orbitsync</h1>
  <p><strong>Listen to the sound of the wave.</strong></p>
  <p>A minimal, open source music player. No ads, no trackers, just music.</p>

  <p>
    <img src="https://img.shields.io/badge/ANDROID-8.0%2B-0D0D0D?style=flat-square&logo=android&logoColor=white" alt="Android 8.0+" />
    <img src="https://img.shields.io/badge/KOTLIN-COMPOSE-0D0D0D?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin & Compose" />
    <img src="https://img.shields.io/badge/LICENSE-GPLv3-0D0D0D?style=flat-square" alt="GPLv3" />
    <a href="https://github.com/moonlozt/Orbitsync/issues">
      <img src="https://img.shields.io/badge/GITHUB-ISSUES-0D0D0D?style=flat-square&logo=github&logoColor=white" alt="GitHub Issues" />
    </a>
  </p>

  <p>
    <a href="#features">Features</a> &nbsp;·&nbsp;
    <a href="#architecture">Architecture</a> &nbsp;·&nbsp;
    <a href="#environment">Environment</a> &nbsp;·&nbsp;
    <a href="#download">Download</a> &nbsp;·&nbsp;
    <a href="#issues">Issues</a> &nbsp;·&nbsp;
    <a href="#credits">Credits</a>
  </p>
  <br />
  <img src="assets/orbitsync-showcase.png" alt="Orbitsync Showcase" width="100%" />
  <br />
</div>

## Features

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>Playback &amp; Offline</h3>
      <p>Background and lockscreen playback powered by Media3, gapless audio, skip silence, playback speed, SponsorBlock skipping, and offline track and playlist downloads.</p>
    </td>
    <td width="50%" valign="top">
      <h3>Player &amp; Lyrics</h3>
      <p>Gesture driven full screen player, swipe up queue, tap cover inline lyrics, fullscreen word by word LRCLIB lyrics with tap to seek, custom seek bar styles, and custom font import.</p>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>Discovery &amp; Library</h3>
      <p>Dynamic Home shelves, instant search with prefix suggestions and quick matches, full artist discographies, custom cover playlists, Favorites, Downloads, and daily stats.</p>
    </td>
    <td width="50%" valign="top">
      <h3>Sync, Rooms &amp; Privacy</h3>
      <p>Host or join live Listen Together rooms with host controlled playback, optional YouTube Music library sync, and zero ads, analytics, or crash trackers.</p>
    </td>
  </tr>
</table>

## Architecture

```mermaid
flowchart TD
    UI(["Jetpack Compose UI: Home, Search, Library, Player"]):::surface

    Rooms["Listen Together Client"]:::core
    Playback["Media3 Playback Service & ExoPlayer"]:::core
    Catalog["Catalog, Search & Lyrics Clients"]:::core

    Relay(["Listen Together Relay"]):::external
    Storage[("Local Storage: DataStore, Cache & Downloads")]:::storage
    Resolver["Audio Stream Resolver"]:::core
    APIs(["Music Catalog, LRCLIB & SponsorBlock"]):::external

    UI --> Rooms
    UI --> Playback
    UI --> Catalog

    Rooms -->|Sync commands| Playback
    Rooms -->|WebSocket| Relay

    Playback -->|Offline & cache| Storage
    Playback -->|Online stream| Resolver

    Resolver --> APIs
    Catalog --> APIs

    classDef surface fill:#111111,stroke:#FFFFFF,stroke-width:1.5px,color:#FFFFFF
    classDef core fill:#1E1E1E,stroke:#888888,stroke-width:1.2px,color:#F5F5F5
    classDef storage fill:#262626,stroke:#AAAAAA,stroke-width:1.2px,color:#FFFFFF
    classDef external fill:#0A0A0A,stroke:#777777,stroke-width:1.2px,stroke-dasharray: 4 3,color:#E0E0E0
```

## Environment

| Category | Details |
| :--- | :--- |
| **Platform** | Android 8.0+ (`minSdk 26`), `targetSdk 35`, `compileSdk 37` (phones &amp; tablets) |
| **Stack** | Kotlin `2.4.21` · Jetpack Compose · Media3 `1.5.1` · Ktor `3.0.3` · Coil `2.7.0` · DataStore |
| **Build Tools** | JDK 17 · Gradle `9.6.0` · Android Gradle Plugin `9.5.1` |
| **Permissions** | Network, foreground media playback, wake lock, and notifications only |
| **Privacy** | Preferences, caches, downloads, and optional sessions stay strictly on device |

## Download

<div align="center">
  <p>
    <a href="https://github.com/moonlozt/Orbitsync/releases">
      <img src="assets/badges/get-it-on-github.svg" alt="Get it on GitHub" height="60" />
    </a>
    &nbsp;
    <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22com.orbitsync.music%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Fmoonlozt%2FOrbitsync%22%2C%22author%22%3A%22moonlozt%22%2C%22name%22%3A%22Orbitsync%22%7D">
      <img src="assets/badges/get-it-on-obtainium.png" alt="Get it on Obtainium" height="60" />
    </a>
    &nbsp;
    <a href="https://moonlozt.github.io/Orbitsync/">
      <img src="assets/badges/get-it-on-fdroid.png" alt="Get it on F-Droid" height="60" />
    </a>
  </p>
  <p><sub>Android 8.0 (API 26) or newer &nbsp;·&nbsp; Direct APK, Obtainium auto updates, or self hosted F-Droid repo</sub></p>
</div>

### Build from Source

Requires Android Studio and JDK 17.

```bash
git clone https://github.com/moonlozt/Orbitsync.git
cd Orbitsync
./gradlew :app:assembleDebug
```

> Windows PowerShell: run `.\gradlew.bat :app:assembleDebug`  
> Keep signing files (`.jks`, `.keystore`, `keystore.properties`, `local.properties`) out of Git.

## Issues

| Need | Link |
| :--- | :--- |
| **Bug Report** | [Report a bug](https://github.com/moonlozt/Orbitsync/issues/new?template=bug_report.yml) |
| **Feature Request** | [Request a feature](https://github.com/moonlozt/Orbitsync/issues/new?template=feature_request.yml) |
| **Contributing** | [Read contributing guide](CONTRIBUTING.md) |
| **Security** | [Report a vulnerability privately](SECURITY.md) |

## Credits

| Project | Role |
| :--- | :--- |
| **[InnerTune](https://github.com/z-huang/InnerTune)** | Core inspiration |
| **[InnerTubeX](https://github.com/MetrolistGroup/innertubex)** | Open source Kotlin client library |
| **[Metroserver](https://github.com/MetrolistGroup/metroserver)** | Listen Together room server architecture |
| **[NewPipeExtractor](https://github.com/TeamNewPipe/NewPipeExtractor)** | Media stream extraction library |
| **[LRCLIB](https://lrclib.net/)** | Synchronized lyrics database |
| **[SponsorBlock](https://sponsor.ajay.app/)** | Crowdsourced non music segment skipping |

## License

Orbitsync is an independent open source project not affiliated with YouTube, YouTube Music, or Google LLC.  
Licensed under the **GNU General Public License v3.0 (GPLv3)**. See `LICENSE` for details.
