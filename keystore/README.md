## Android Signing Keystore

This directory contains keystores for signing Android builds.

### Debug Keystore

For local development and CI builds without production keystore configured, a debug keystore (`debug.keystore`) is used with standard Android debug credentials:
- Store Password: `android`
- Key Alias: `androiddebugkey`
- Key Password: `android`

**Note:** The release workflow automatically falls back to this debug keystore when production secrets are not configured, allowing the template to build successfully out of the box.

See https://developer.android.com/studio/publish/app-signing#debug-mode

### Release Keystore (Production)

**For production releases**, you should configure a production keystore following the setup guide in [Release Setup](RELEASE-SETUP.md).

Once configured:
- Release builds are automatically signed with your production keystore
- When a GitHub release is published, signed APK/AAB are automatically built and attached
- Releases can also be built on demand via manual trigger (`workflow_dispatch`)


### Workflows

Two GitHub Actions workflows are available for testing and building releases:

1. **[android-release.yml](https://github.com/hossain-khan/android-compose-app-template/blob/main/.github/workflows/android-release.yml)**: Builds release APK and AAB on GitHub releases and manual triggers
2. **[test-keystore-apk-signing.yml](https://github.com/hossain-khan/android-compose-app-template/blob/main/.github/workflows/test-keystore-apk-signing.yml)**: Validates keystore configuration and APK signing

See [Release Setup](RELEASE-SETUP.md) for details on how to setup the workflows with secrets.
