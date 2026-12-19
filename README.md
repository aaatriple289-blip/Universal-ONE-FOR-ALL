# NEXORA — ONE FOR ALL

NEXORA is an Android-first super-app MVP with a premium Liquid Glass-inspired interface.

## MVP scope

- **Home:** unified entry point for the NEXORA ecosystem.
- **Watch:** a small, clearly attributed collection of freely streamable open-movie samples, plus links to discover videos from official providers.
- **Browser:** built-in Android WebView browser with URL/search input, back/forward, refresh, progress, and safe browsing settings.
- **Life:** personal task list stored on the device for this MVP.
- **AI:** integration-ready screen; a real AI backend/provider must be configured before AI chat can be enabled.

## Important product limitations

NEXORA does not host, rip, or redistribute copyrighted movies. Watch uses directly playable open-movie samples and sends discovery searches to official video providers. Availability, advertisements, regional restrictions, and playback rules are controlled by those providers.

This first MVP does not yet include cloud accounts, cross-device synchronization, cloud file storage, or a connected AI service. Those require a separately deployed backend and provider credentials. No fake connected services are presented as working.

## Build

The GitHub Actions workflow installs Gradle, generates the Gradle wrapper in the runner, runs unit tests, builds the debug APK, and publishes it as a prerelease asset.

Local build requirements:
- JDK 17
- Android SDK Platform 35
- Gradle 8.9

Commands:
```bash
gradle wrapper --gradle-version 8.9 --distribution-type bin
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`

## Package

`com.nexora.app`

## License

The NEXORA application source is provided in this repository. Third-party websites and video materials remain subject to their respective terms and licenses.
