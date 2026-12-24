#!/data/data/com.termux/files/usr/bin/bash
# Extract SHA-1 from release keystore for Firebase OAuth setup
echo "═══ Release keystore SHA-1 ═══"
keytool -list -v -keystore autostop-release.keystore -alias autostop -storepass autostop123 2>/dev/null \
  | grep -E "SHA1:|SHA-1:" | head -1
echo ""
echo "এই SHA-1 Firebase Console → Project Settings → Your Android app → Add fingerprint-এ যোগ করুন"
echo "তারপর google-services.json আবার download করে app/-এ রাখুন।"
