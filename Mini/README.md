> **Connectivity warning** — A user reported losing internet access with Mini enabled. Leave it off. [NEXUS Core](../Core) removes the VPN service and DNS routing.

# NEXUS Mini 1.0

[Download the Android test APK](https://github.com/spiros12-dev/nexus-defender/raw/refs/heads/main/Mini/NEXUS-Mini.apk)

Android 8.1 or newer. Open the app, optionally enter extra domains, and tap **Start filter**. Approving replaces any active VPN. Tap **Stop filter** to disconnect.

This Android app uses a local VPN interface for DNS filtering only. Six built-in advertising domains and their subdomains are blocked. Allowed IPv4 UDP DNS queries go to Cloudflare at 1.1.1.1 in plaintext. Other traffic is not tunneled. Private DNS and apps with their own resolvers may bypass filtering. No remote server is included. Signature verified, untested on a phone.

SHA-256  `4fbb82793595dfac58090509a2c32f0814d7168718db4b137a03cb44636efe27`

Build with JDK 17, Gradle 8.9 and Android SDK 35 from this directory using `gradle assembleDebug`. Local builds use a different signing key.
