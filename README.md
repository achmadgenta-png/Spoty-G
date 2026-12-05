# spotui

## Spoty G release signing — DO NOT CHANGE

Spoty G is signed with ONE permanent release key: `spotyg-release.keystore`
in this repo root (alias `spotyg`, RSA 2048, valid until 2051). **Never
replace or delete this file.** If it is lost, every user must uninstall
Spoty G before installing any later build, because Android refuses an
update signed with a different key.

Passwords are NOT in this repo. They live only in GitHub Actions Secrets
(`KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`); the build workflow
writes `keystore.properties` from those secrets before building. A backup
of the passwords is kept with the app owner, outside the repo.

Note: builds before this change were signed with throwaway debug keys, so
the first build signed with this key CANNOT update those installs directly
— uninstall once, install this build, and every build after it will update
normally.

---

A Spotify clone for Android, built with Jetpack Compose.

It connects to your real Spotify account and mirrors the Spotify experience:

- 🎵 **Playlists** — browse, play, add/remove tracks, create new playlists, all synced with your Spotify account
- 📝 **Lyrics** — Spotify's own synced lyrics, with a live preview on the player and a full-screen view
- 📻 **Spotify recommendations** — the queue continues with Spotify's real track radio (autoplay), so "up next" matches what open.spotify.com would play
- ❤️ Liked songs, followed artists, listening history and downloads (including lossless FLAC)

## Screenshot

<img src="assets/screenshot-player.png" width="360" alt="Now playing screen"/>

## Credits

spotui builds on the work of several open-source projects:

- [Meld](https://github.com/) — Spotify metadata + YouTube streaming layer
- [Neptune](https://github.com/navneet851/spotify-clone-jetpack-compose) — the original Jetpack Compose Spotify clone this app started from
- [SimpMusic](https://github.com/maxrave-dev/SimpMusic) — crossfade / DJ-style audio filter processing

## Disclaimer

This project is for educational purposes only. Spotify is a trademark of Spotify AB.
