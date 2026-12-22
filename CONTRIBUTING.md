# Contributing to Orbitsync

Thank you for helping make **Orbitsync** better!

## Ways to Contribute

| Contribution | How to Start |
| :--- | :--- |
| **Report a Bug** | Open a structured [Bug Report](.github/ISSUE_TEMPLATE/bug_report.yml) with your Android version, device model, and clear steps to reproduce. |
| **Suggest a Feature** | Open a [Feature Request](.github/ISSUE_TEMPLATE/feature_request.yml) explaining the use case and expected behavior. |
| **Submit Code** | Fork the repository, implement your change, and open a Pull Request. |

## Development Guidelines

1. **Design Consistency:** Keep all UI changes faithful to Orbitsync's monochrome **Material 3 Expressive** design language, smooth animations, and responsive phone and tablet layouts.
2. **Android 8.0+ Compatibility:** Ensure new APIs, drawables, and permissions work cleanly down to **Android 8.0 (API 26)**.
3. **FOSS & F-Droid Compliance:** Do not introduce proprietary SDKs, analytics trackers, ads, or non free binary blobs.
4. **Zero Secrets in Git:** Never commit `.jks`, `.keystore`, `keystore.properties`, `local.properties`, API keys, personal cookies or tokens, or compiled `.apk` and `.aab` artifacts.

## Pull Request Workflow

1. Fork the repo and create a focused branch (for example `fix/player-gesture` or `feat/tablet-layout`).
2. Verify your build locally:
   ```bash
   ./gradlew :app:assembleDebug
   ```
3. Open a Pull Request using the PR template and attach screenshots or screen recordings for visual changes.
