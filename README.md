<div align="center">

# Family TV Home

A home screen for an Android TV, made for my grandfather. It greets him by name, shows his family and tells him when Liverpool play next.

![Android TV 12](https://img.shields.io/badge/Android_TV-12-222222?style=flat-square) ![Java](https://img.shields.io/badge/Java-no_app_libraries-222222?style=flat-square) ![License: MIT](https://img.shields.io/badge/license-MIT-222222?style=flat-square)

<img src="docs/images/home.jpg" alt="Home screen in Thai: a greeting, a large clock, the weather, the next Liverpool match and five app buttons beside my grandfather giving a thumbs up on his red scooter" width="100%" />

</div>

<sub>The man on the red scooter is my grandfather. The sample family in <code>photos/</code> is a cartoon, so you can build and try the app without your own pictures.</sub>

## The project

The TV's own home screen has many rows and small text. This one has the things my grandfather uses: his channels, the football, and pictures of his family.

It is in Thai, readable from the sofa, and works with the arrows, OK and Back on a normal remote.

## What is on it

### Football first

The next Liverpool match in Thai time with a countdown, the following three fixtures, the latest results and the league position.

<img src="docs/images/football.jpg" alt="Football page with the next match, later fixtures and recent results" width="100%" />

### The day at a glance

Weather and dust with one line of plain advice, the next Buddhist holy days, and the latest Thai lottery draw.

<img src="docs/images/today.jpg" alt="Today page with weather, holy days and lottery numbers" width="100%" />

### Family everywhere

Photos fill the album, the backgrounds and the screensaver.

| Album | Links |
| :---: | :---: |
| <img src="docs/images/album.jpg" alt="Family album with captioned pictures" /> | <img src="docs/images/links.jpg" alt="Links page with large rows" /> |
| **New clips from chosen YouTube channels** | **Settings in six rows** |
| <img src="docs/images/clips.jpg" alt="Six recent clips" /> | <img src="docs/images/settings.jpg" alt="Settings page" /> |

## How it works

<img src="docs/images/flow.png" alt="Hand-drawn diagram: family.json and photos go through make_assets.py and build.sh to become an APK sent to the TV over ADB. The TV fetches football, weather, YouTube and lottery data itself every one to three hours." width="100%" />

- **A web page inside a small Android app.** The interface is plain HTML, CSS and JavaScript in a WebView. Java handles the remote, apps, HDMI inputs, settings and downloads.
- **Pictures are baked.** Blur, masks and stadium lights are drawn once on a computer, so the TV only shows a JPEG.
- **The last good data stays.** If a source fails, the screen keeps what it had and tries again after ten minutes.
- **Outside pages are kept apart.** Saved links open in a separate WebView with no access to the app's functions.

| Data | Source | Refresh |
| --- | --- | --- |
| Fixtures, results, table | [fixturedownload.com](https://fixturedownload.com) | 3 hours |
| Weather and PM2.5 | [Open-Meteo](https://open-meteo.com) | 1 hour |
| New clips | YouTube channel RSS | 2 hours |
| Lottery | The endpoint used by the [GLO website](https://www.glo.or.th), not a documented public API | 1 hour |
| Holy days | Built in for 2027 only | by hand |

## Put your own family in it

You need Python 3.9+, Java 11+ and the Android SDK (platform 34, build-tools 34.0.0).

```bash
git clone https://github.com/Teera235/family-tv-home.git
cd family-tv-home
pip install playwright pillow && playwright install chromium

# keep your pictures outside this repository
mkdir ~/my-family && cp -r family.json photos ~/my-family/
# edit ~/my-family/family.json and replace the pictures, then:
python3 tools/make_assets.py ~/my-family
ANDROID_HOME=/path/to/android-sdk bash app/build.sh
```

Generated pictures and the APK are in `.gitignore`, so your family does not end up in a commit. Keep `app/putv.keystore`: updates must be signed with the same key.

## Install it on the TV

<img src="docs/images/install.png" alt="Hand-drawn diagram: check the board and Wi-Fi, install and start the app, a person confirms it works, then the old home is disabled and the Home button is checked. If the wrong app answers, the old home is put back." width="100%" />

> [!WARNING]
> The scripts are written for one TV: a Toshiba 4K with board `lushan`, Android TV 12, build `STT2.230929.001`. They stop on any other board. Replacing a home screen on another model can leave it without one.

The scripts are for macOS. Turn on USB debugging on the TV, then double-click the files in `tv/`:

| File | What it does |
| --- | --- |
| `1-clean-tv.command` | Disables up to eight optional packages. Nothing is uninstalled |
| `2-undo.command` | Turns those packages back on |
| `3-check-wifi.command` | Read only. Checks that the switch will not drop the Wi-Fi network |
| `4-install-home.command` | Installs or updates the app |
| `5-old-home.command` | Brings the original home screen back |
| `6-update-links.command` | Sends `links.txt`, `channels.txt` and `place.txt` to the TV |

To set links, channels and the weather location, copy the three `.example.txt` files without `.example` and edit them. Turn USB debugging off when you are done.

## Known limits

- It runs on one real TV so far. Switching to HDMI and the antenna has not been confirmed there yet.
- Football results can arrive late. This is not a live score.
- Holy days stop at the end of 2027 until someone adds the next year.
- The interface is in Thai only.

## Credits

Designed and developed by [Teerathap Yaisungnoen](https://github.com/Teera235) for his grandfather, with Claude.

The scripts download and use the ADB and debloat tools from [gathin23/cleanyourtv](https://github.com/gathin23/cleanyourtv) (MIT), whose notes on this board made the project possible. Fonts: Inter and Noto Sans Thai (SIL Open Font License). Weather data by Open-Meteo (CC BY 4.0).

Not affiliated with Liverpool FC, Toshiba, YouTube or the Government Lottery Office.

## License

[MIT](LICENSE)
