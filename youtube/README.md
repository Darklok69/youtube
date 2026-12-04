# VibeYouTube 🎬

A **liquid glass** YouTube client for Android with a super vibe-coded UI, built for the Redmi Note 11. No ads, no tracking, just pure video vibes.

## ✨ Features

### 🎨 Liquid Glass UI
- **Glassmorphism** everywhere - surfaces, cards, buttons, sheets, navigation
- **Dynamic blur effects** with animated highlights and shadows
- **Smooth spring animations** for all interactions
- **4 Theme modes**: System, Light, Dark, AMOLED Black
- **Adjustable glass intensity** - make it as frosty as you like

### 🚀 Performance Optimized for Redmi Note 11
- **200MB video cache** + **500MB download cache** with LRU eviction
- **ExoPlayer** with custom DataSource for optimal streaming
- **Paging 3** for infinite scrolling without memory bloat
- **Coil** for efficient image loading with memory/disk cache
- **WorkManager** for background downloads
- **Hilt** dependency injection for clean architecture
- **ProGuard/R8** optimized release builds

### 🎬 Video Player
- **Ad-free streaming** via InnerTube Android VR client
- **Quality selector** (144p → 4K) with adaptive bitrate
- **Playback speed** (0.25x → 2x)
- **Picture-in-Picture** mode
- **Background audio playback** with media session
- **SponsorBlock** integration - auto-skip sponsors, intros, outros, etc.
- **Chapters** support
- **Captions/subtitles** support
- **Auto-play next** with "Up next" preview

### 🔍 Search & Discovery
- **Real-time search** with suggestions
- **Search history** with clear option
- **Trending searches**
- **Category browsing** (Music, Gaming, Learning, Live, Shorts)

### 📚 Library
- **Watch History** with progress tracking
- **Watch Later** playlist
- **Liked Videos**
- **Downloads** for offline viewing
- **Playlists** management

### ⚙️ Settings
- **Theme & glass intensity** customization
- **Default video quality**
- **Data saver mode**
- **SponsorBlock categories** (choose what to skip)
- **Language & Region** selection
- **Cache & History clearing**
- **Reduced motion** for accessibility

## 🛠 Tech Stack

| Layer | Technology |
|-------|------------|
| **UI** | Jetpack Compose, Material 3, Custom Glass Components |
| **Architecture** | MVVM, Clean Architecture, Hilt DI |
| **Video** | ExoPlayer 2.19, Media3 Session |
| **Network** | OkHttp 4.12, InnerTube API (Android VR client) |
| **Database** | Room 2.6 (WAL mode, Paging 3) |
| **Preferences** | DataStore Preferences |
| **Images** | Coil 2.6 |
| **Background** | WorkManager 2.9 |
| **DI** | Hilt 2.48 |
| **Serialization** | Kotlinx Serialization |
| **Coroutines** | Kotlinx Coroutines 1.8 |

## 📱 Requirements

- **Android 7.0+** (API 24)
- **Redmi Note 11** optimized (works on all Android 7+ devices)
- **Internet connection** for streaming
- **Storage permission** for downloads

## 🚀 Building

```bash
# Clone the repo
git clone https://github.com/yourusername/VibeYouTube.git
cd VibeYouTube

# Build debug APK
./gradlew assembleDebug

# Build release APK (optimized, minified)
./gradlew assembleRelease
```

## 📦 Project Structure

```
app/
├── src/main/
│   ├── java/com/vibeyoutube/player/
│   │   ├── data/
│   │   │   ├── api/           # InnerTube API client
│   │   │   ├── db/            # Room database, DAOs, entities
│   │   │   ├── model/         # Data models (Video, Stream, etc.)
│   │   │   └── repository/    # VideoRepository
│   │   ├── di/                # Hilt modules
│   │   ├── download/          # DownloadManager
│   │   ├── player/            # VibePlayer, VibeMediaController
│   │   ├── sponsorblock/      # SponsorBlock API integration
│   │   ├── ui/
│   │   │   ├── components/    # GlassSurface, GlassCard, GlassButton, etc.
│   │   │   ├── home/          # HomeScreen, HomeViewModel
│   │   │   ├── search/        # SearchScreen, SearchViewModel
│   │   │   ├── player/        # PlayerScreen, PlayerViewModel
│   │   │   ├── library/       # LibraryScreen, LibraryViewModel
│   │   │   └── settings/      # SettingsScreen, SettingsViewModel
│   │   └── ui/theme/          # VibeYouTubeTheme, colors, typography
│   └── res/
│       ├── values/            # Colors, strings, themes
│       ├── drawable/          # Vector icons
│       └── xml/               # File provider, backup rules
```

## 🎯 Key Optimizations for Redmi Note 11

1. **Memory Management**
   - `largeHeap="true"` in manifest
   - LRU caches with size limits (200MB video, 500MB downloads)
   - Paging 3 for list virtualization
   - Image loading with Coil's memory/disk cache

2. **Battery Efficiency**
   - WorkManager for deferred downloads
   - Foreground service only during active playback
   - ExoPlayer's built-in buffer management
   - Reduced motion option

3. **Network Optimization**
   - OkHttp connection pooling
   - Gzip compression
   - Cache-Control headers respected
   - Data saver mode lowers default quality

4. **Rendering Performance**
   - Compose's skip/restart mechanisms
   - `graphicsLayer` for transform animations
   - Minimal recomposition with stable keys
   - Efficient lazy lists

## 🔒 Privacy & Security

- **No Google Play Services required**
- **No account/sign-in needed**
- **No analytics or tracking**
- **No crash reporting to third parties**
- **All data stored locally** (Room database)
- **InnerTube API key** is public (not a secret)
- **Open source** - audit the code yourself

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Run `./gradlew detekt` for linting
5. Submit a PR

## 📄 License

MIT License - see LICENSE file for details

## 🙏 Acknowledgments

- **InnerTube API** - Reverse engineered by the community
- **SponsorBlock** - Crowdsourced sponsor segments
- **ExoPlayer** - Google's media player
- **Jetpack Compose** - Modern Android UI toolkit
- **Material 3** - Design system
- **NewPipe** - Inspiration for ad-free YouTube

---

**Made with ❤️ for the Redmi Note 11 community**

*VibeYouTube is not affiliated with YouTube or Google. Use responsibly.*