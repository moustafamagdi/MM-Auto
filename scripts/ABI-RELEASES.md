# Architecture-aware updates — 0.2.38

MM Auto now selects the first available official APK matching Android's ordered
SUPPORTED_ABIS list. ARM64 phones prefer arm64-v8a; 32-bit ARM uses armeabi-v7a;
x86/x86_64 are supported. If no matching variant exists, MM-IPTV.apk remains the
universal fallback. ABI names are fixed and not treated as version suffixes.

The chosen asset retains its exact URL, length and SHA-256 through the release
cache. Package, pinned signer, version and checksum verification remain mandatory
as before. ABI assets additionally require their ZIP native library directory to
match the selected device-compatible ABI; duplicate architecture assets fail closed.
The download, repair and manual-import ceiling is bounded at 256 MiB to accommodate
the universal AVI player. Legacy single-APK and versioned-filename releases work.

IPTV variants are standalone APKs, not split-install APK sets. All variants for a
release must share versionCode/versionName/signer. Existing accounts and downloads
are retained by normal Android upgrades. Publish this MM Auto version before IPTV
0.1.67 and instruct users on older clients to update MM Auto first.
