# Obscura Android + signing setup

## Workspace layout
- Source: `obscura-code/` (unzipped from `obscura-poora-code.zip`)
- Android app: `obscura-code/android-app/` (Chrome-like WebView UI + foreground engine service)
- APK workflow: `obscura-code/.github/workflows/obscura-apk-build.yml` (copy at `obscura-code/obscura-apk-build.yml`)
- Release keystore (outside repo, never commit): `/root/.buddy/work/chats/obscura-poora-code-zip-4e9423/keystore/`
  - `obscura-release.p12` (PKCS12, RSA 2048, alias `obscura-release`, valid 10000 days)
  - `signing.env` (chmod 600: store/key passwords, file path, alias)
  - `info.txt` (non-secret fingerprint/alias summary)

## Release signing on GitHub Actions
Set repository secrets on `sk9784334-gif/obscura` (Settings → Secrets and variables → Actions → New repository secret):
1. `OBSCURA_KEYSTORE_BASE64` — base64 of `obscura-release.p12` (`base64 -w0 obscura-release.p12`)
2. `OBSCURA_STORE_PASSWORD` — value of `OBSCURA_STORE_PASSWORD` in `signing.env`
3. `OBSCURA_KEY_PASSWORD` — value of `OBSCURA_KEY_PASSWORD` in `signing.env`

Do **not** paste passwords in chat, code, or `signing.properties`. The workflow injects them via environment variables and writes only the store path/alias into `signing.properties`.
When secrets are absent, the workflow still builds a debug APK and skips signed release verification.
When present, `assembleDebug assembleRelease` runs, `apksigner verify --print-certs` checks the release APK, and both APKs are uploaded in artifact `obscura-apk`.

## Local release signing
Copy `android-app/signing.properties.example` to `android-app/signing.properties` (gitignored) with your keystore path, or use `scripts/android/sign-apk.sh <unsigned.apk> <signed.apk>` which reads `keystore/signing.env`.

## Task order (from PROMPT-OPENCODE.txt)
1. **TASK 1 — Phone test first**: run18 artifact (`obscura-android-arm64-stealth-render`, run `51322402063`, 96.70 MB) is already downloaded to `/sdcard/Download/obscura-android-arm64-stealth-render.zip` and Termux v0.118.3 (`com.termux`) is installed. Unzip into `~/obscura` (Termux home, NOT Downloads — noexec), run `scripts/android/phone-test.sh` or `obscura-phone-test-pack.txt`. Verify `--help`, fetch, stealth fetch, screenshot, MCP HTTP on `127.0.0.1:8080`, worker resolution.
2. **TASK 2 — APK**: run workflow `Obscura APK` with `engine_run_id: 51322402063`; install APK on ARM64 device; verify engine start, UI, MCP, screenshot.
3. **TASK 3 — Agent MCP**: connect OpenCode/other agent using `config/mcp/opencode.json` (stdio) or `http://127.0.0.1:8080/mcp` (HTTP); compare stealth ON/OFF on a real site.
4. **TASK 4 — PC releases**: `.github/workflows/release.yml` and `.github/workflows/windows-package.yml`; `config/mcp/claude-desktop.json` has stdio + HTTP examples.

## Known open risk
`obscura` looks for a sibling named `obscura-worker` (or `obscura-worker.exe`) for `scrape` and multi-worker `serve`. APK packs it as `libobscura_worker.so` in `nativeLibraryDir`; MCP mode does not need the worker, but worker-based commands may need a path override. Verify in TASK 1.

MCP HTTP binds only to loopback (`127.0.0.1`) by default and refuses non-loopback bind without `OBSCURA_MCP_TOKEN` (>=32 bytes).

Stealth impersonates Chrome-like TLS fingerprints; it is not a captcha bypass guarantee.
