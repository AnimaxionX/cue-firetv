# Cue for Fire TV

Cue is a movie picker for your TV: three picks for tonight, rows of films chosen for your taste, and a big on-screen keyboard for search. Everything works with the Fire TV remote (arrows, OK, Back).

The TV interface lives in `app/src/main/assets/cue/index.html`. The Android part is one small Java file that shows it full screen and passes the Back button to it.

## Posters, where to watch and free films

- **Posters and where to watch** come from TMDB (themoviedb.org), with streaming data from JustWatch. Get a free API key at themoviedb.org under Settings > API. Either enter it in Cue's **Settings** screen with the remote, or add it to the GitHub repo as a secret called `TMDB_KEY` so every build includes it.
- **Watch on Netflix (or Max, Disney+, Tubi…)** opens that app on your Fire TV. If it isn't installed, Cue opens its Appstore page. You may need to search for the title once inside the app.
- **Play free now** appears on public-domain films found on the Internet Archive (try the "Free classics" row) and plays right inside Cue. OK pauses, left and right skip 10 seconds, Back closes.
- This product uses the TMDB API but is not endorsed or certified by TMDB.

## Get the APK (the install file)

**Easiest: let GitHub build it.** Put this folder in a GitHub repository. The workflow in `.github/workflows/build-apk.yml` builds the app on every push. Open the repo's **Actions** tab, click the latest run and download **Cue-FireTV-apk**. Unzip it to get `app-debug.apk`.

**Or build it on your computer.** Install Android Studio, choose Open, pick this folder, then Build > Build APK(s).

## Install it on your Firestick

1. On the Firestick go to **Settings > My Fire TV > Developer options**. If you don't see Developer options, open **About**, highlight your Fire TV's name and press OK seven times.
2. Turn on **Install unknown apps** for the **Downloader** app (install Downloader from the Amazon Appstore first; it's free).
3. Open Downloader and type `animaxionx.github.io/cue-firetv` (every build on `main` updates it). It downloads, then asks to install. Long form if that page is down: `github.com/AnimaxionX/cue-firetv/releases/latest/download/app-debug.apk`.
4. Cue appears under **Your Apps & Channels**. Hold the Home button > Apps to pin it to the front row.

Alternative for people comfortable with a terminal: turn on **ADB debugging** in Developer options, then from a computer on the same Wi-Fi run `adb connect <firestick-ip>` and `adb install app-debug.apk`.

## Putting it in the Amazon Appstore

1. Create a free account at developer.amazon.com.
2. Build a signed release APK (Android Studio: Build > Generate Signed Bundle / APK). Keep the keystore safe; updates must be signed with the same key.
3. Add a new app, choose Fire TV as the device, upload the APK, screenshots (1920x1080), the 512x512 icon and a description.
4. Amazon reviews it, usually within a few days.

## Before a public release

- Movie data: search covers about 14,000 American films from 1960 to mid-2023, built from the open Wikipedia movie dataset (github.com/prust/wikipedia-movie-data); summaries are from Wikipedia under CC BY-SA, credited on each film's page. For posters, newer films and non-American films, connect a movie database API such as TMDB (free API key, attribution required).
- Where to watch: connect a licensed availability source so "Watch on" opens the real streaming app. Cue never plays films itself; it sends you to services you already pay for.
- Fonts load from Google Fonts when online and fall back to system fonts offline.
