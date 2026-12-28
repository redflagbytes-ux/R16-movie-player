# R16 MOVIE

A lightweight, open-source Android media-player starter built with Kotlin and AndroidX Media3.

## Design goals
- Small dependency footprint; no bundled FFmpeg or libmpv native binaries in this Lite edition.
- No ads, analytics SDKs, account requirement or tracking code.
- Uses Android's system media decoders through Media3.
- Minimal dark UI.

## Included in this source version
- Open local audio/video using Android's Storage Access Framework file picker.
- Play an HTTPS media URL.
- Media3 playback controls.
- Audio-only mode: disables the video track while retaining the audio track. This does not export an MP3/M4A file.
- Playback speed presets: 0.75x, 1x, 1.25x, 1.5x and 2x.
- Fit, crop and stretch display modes.
- Sleep timer: 15, 30 or 60 minutes.
- Basic video-track diagnostics: source resolution, MIME codec, reported frame rate and bitrate.
- 4K/8K source identification based on track dimensions.

## 4K / 8K and quality
R16 MOVIE does not intentionally transcode or recompress local playback. Media3 uses Android platform decoders. The device must support the video's codec, profile, bit depth, resolution and frame rate. A phone may identify an 8K source but still fail to decode it smoothly. A 1080p screen cannot display all 8K source pixels.

This Lite build does not promise universal 4K/8K playback, Dolby Vision/HDR10+ passthrough, or a particular decoder. Those are device- and format-dependent and require testing on physical devices.

## Inspired by
- mpv-android: hardware/software decoding concepts, advanced playback, subtitle and gesture feature ideas. The upstream project notes that it is not provided as an importable Android library; this Lite edition therefore does not embed libmpv.
- Just Player: lightweight Media3/ExoPlayer approach, track diagnostics, speed and resize controls.
- VLC: broad-format compatibility goals. VLC/FFmpeg native libraries are not bundled in this Lite edition.

No source code from these projects is copied into this starter. See their project pages:
- https://github.com/mpv-android/mpv-android
- https://github.com/ShareASmile/JustPlayer
- https://code.videolan.org/videolan/vlc-android

## Not yet implemented
- Persistent media library and thumbnails.
- Background playback service and lock-screen/notification controls.
- External subtitle file picker and subtitle styling.
- Gesture seek/brightness/volume, A-B repeat, loop, shuffle and touch lock.
- MP3/M4A audio export from MP4.
- Equalizer, audio passthrough and advanced audio codecs.
- Picture-in-Picture and casting.
- libmpv/libass shader rendering and advanced upscaling.
- Detailed hardware decoder name, HDR metadata and dropped-frame telemetry.

## Build
1. Extract `R16Movie-v6.zip`.
2. Open the extracted project folder in Android Studio.
3. Use JDK 17 and let Gradle sync.
4. Build > Build Bundle(s) / APK(s) > Build APK(s).

## Download the Android app
The GitHub Actions workflow builds the Android project in `R16Movie-v6.zip` when changes are pushed to `main` or `master`, or when manually started from the Actions tab. Open a successful **Build R16 MOVIE APK** run and download the `R16-MOVIE-v6-apks` artifact. It contains ABI-specific APKs; install the APK matching your device architecture.

## License
This starter project is provided under Apache-2.0. Third-party dependencies retain their own licenses.
