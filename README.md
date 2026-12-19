# NEXORA — ONE FOR ALL

NEXORA is an Android-first super-app MVP with a premium dark Liquid Glass-inspired interface.

## Current Android MVP (0.2.0)

- **Home:** unified entry point for the available NEXORA modules.
- **Watch:** built-in Media3 playback for the openly licensed Big Buck Bunny sample; multi-provider discovery pages for movies, animation, documentaries, Shorts, sports and education. Shorts include TikTok, Instagram Reels, YouTube Shorts and Dailymotion; other categories use suitable providers such as YouTube, Vimeo, Internet Archive, Khan Academy and TED. Search terms can be edited inside Watch, and results open in the built-in browser. External provider availability, login requirements and regional restrictions apply.
- **Browser:** built-in Android WebView browser with URL/search input, back/forward, refresh, quick links, persistent bookmarks, progress indicator and browser downloads through Android DownloadManager.
- **Life:** personal notes and task list saved locally on the device in this MVP.
- **Learn:** links to public learning resources.
- **AI:** clearly marked integration-ready screen; AI chat is not active until a real backend and provider credentials are configured.
- **Profile:** app and privacy information.

## Video rights and free viewing

NEXORA does not host, rip, or redistribute copyrighted movies. The built-in player features Big Buck Bunny by the Blender Foundation, licensed under Creative Commons Attribution 3.0 (CC BY 3.0). Watch opens official provider search or category pages in the built-in browser, so playback stays on the provider's site. It does not scrape private feeds, bypass logins, or download/rehost platform videos. Public embeds and provider APIs have separate platform rules and access requirements. Other categories use discovery searches on official video providers; users must follow each provider's terms, ads, licensing and regional restrictions. NEXORA does not promise access to every commercial film or new theatrical release for free.

## MVP limitations

This release is a functional Android client MVP, not the complete cloud super-app. Cloud accounts, cross-device synchronization, cloud file storage, connected AI, full social networking, and a hosted movie catalogue are not implemented yet. The Life module currently stores notes and tasks locally. No fake connected services are presented as working.

The Android client is online-capable and uses the internet for browser and provider video discovery/playback. Some personal MVP data remains local until the authenticated cloud backend is deployed.

## Build and release

GitHub Actions runs unit tests, builds the debug APK, uploads a workflow artifact, and publishes the APK as a GitHub prerelease asset on pushes to `main`.

Local build requirements:
- JDK 17
- Android SDK Platform 35
- Gradle 8.9

Commands:
```bash
gradle wrapper --gradle-version 8.9 --distribution-type bin
./gradlew --no-daemon :app:testDebugUnitTest :app:assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`

## Package

Debug application ID: `com.nexora.app.debug`

## License

The NEXORA application source is provided in this repository. Third-party websites, services and video materials remain subject to their respective terms and licenses.
