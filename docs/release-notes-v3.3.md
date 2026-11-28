## 🇯🇵 Smart Keylogger v3.3 — Reliable uploads across sleep and reboot

> Adds a persisted `JobScheduler` backup trigger, app-open re-arm, live
> accessibility-binding status, and Telegram `message_id`/error-body logging.
> Uploads now survive alarm misfires, standby, and cold reboot. Capture keeps
> running even when the OEM blocks `BOOT_COMPLETED`.

### What changed
- **Persisted backup job** (`UploadJobScheduler` / `UploadJobService`): a
  `PERSISTED` periodic `JobScheduler` job survives reboot without waking the
  app's `BOOT_COMPLETED` receiver, so uploads keep running on OEMs that block
  boot broadcasts.
- **App-open re-arm + flush** (`MainActivity.recoverUploads`): opening the app
  re-arms both triggers and flushes any queued logs — an immediate recovery
  point after a reboot or update.
- **Accessibility repair** (`AccessibilityRepair`): rewrites
  `enabled_accessibility_services` to include our service component, with a
  toggle that forces the system to re-evaluate binding after a reboot. Granted
  via `WRITE_SECURE_SETTINGS` (`adb shell pm grant` to this debuggable build).
- **Live bind truth** (`StatusRepository`): the Home screen shows whether the
  accessibility service is currently bound, so you can see capture state at a
  glance.
- **Telegram `message_id`/error-body logging** (`UploadPipeline`): every upload
  logs `sendDocument ok http=200 message_id=...` on success and the HTTP error
  body on failure, so upload failures are diagnosable from logcat.
- **Job dedupe** (`UploadJobScheduler`): re-scheduling only logs
  "upload job already every ...ms" instead of duplicating the job.

### Verified (on-device, TCL Smart TV, Android 14)
- `assembleDebug` + `testDebugUnitTest` green (12 tests, 0 failures); `lintDebug` 0 errors.
- Alarm fires while the TV is asleep; upload queues when the network is down,
  retries on wake (`message_id=7`, `message_id=8`).
- Cold reboot: with `AUTO_START allow` re-applied once per boot (OEM resets it
  to `ignore`), the persisted job cold-starts the app, `AccessibilityRepair`
  rebinds the service, and upload completes (`message_id=12`, 1428 bytes).
- Real capture from the Play Store TV search field uploaded with `message_id`
  proof (`message_id=5` app-open, `message_id=6` alarm-only).
- Install over v3.2/v3.3 kept consent, `AUTO_START allow`, and data.

### Known limitation
After a cold reboot on this TCL firmware, `AUTO_START` resets to `ignore` and
TCL blocks all app process starts (including the persisted job) until
`AUTO_START` is re-allowed once per boot via `adb shell cmd appops set ...`.
`MANAGE_APP_OPS_MODES` is not grantable to a debuggable app, so the app cannot
set it itself. Once allowed, the job + repair fully restore capture and uploads.

### Install
- [smart-keylogger-3.3.apk](https://github.com/Praveensenpai/Smart-Keylogger/releases/latest)
- Upgrade installs over v3.2/v3.3 keep consent and data.
