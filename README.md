# NEXUS GPT TRADE — Android starter

## Build an APK using only an Android phone

1. Download and extract this ZIP using a file manager that supports ZIP.
2. In your phone browser, sign in to GitHub and create a new empty repository.
3. Upload the contents of this project to the repository. Make sure `.github/workflows/android.yml` is included. If the GitHub mobile upload page hides dot-folders, use GitHub's web editor or upload from a browser in desktop mode.
4. Open the repository's Actions tab.
5. Select **Build NEXUS GPT TRADE APK** and press **Run workflow**.
6. When the run finishes, open it and download the artifact named **NEXUS-GPT-TRADE-debug**.
7. Extract the downloaded artifact and install `app-debug.apk`. Android may ask you to allow installation from that browser/file manager.

## Project status
This is a starter UI project. It has LIVE/OTC mode selection, asset/timeframe selectors and an analysis placeholder. It does NOT yet connect to a market data provider, calculate live signals, access broker accounts, or guarantee trading outcomes.

OTC prices are platform-specific. A real OTC analysis feature needs a permitted data source for each platform. Do not share broker passwords, session cookies, or account tokens.
