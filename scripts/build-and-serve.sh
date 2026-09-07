#!/bin/bash
set -e

OUTPUT_DIR="/output"
mkdir -p "$OUTPUT_DIR" keystore

echo "========================================"
echo "  NPN MUSIC — APK Build"
echo "========================================"

# --- 1. Generate release keystore (if missing) ---
if [ ! -f keystore/ivormusic.jks ]; then
    echo ">> Generating release keystore..."
    keytool -genkeypair -v \
        -keystore keystore/ivormusic.jks \
        -alias npnmusic \
        -keyalg RSA -keysize 2048 \
        -validity 10000 \
        -storepass npnmusic \
        -keypass npnmusic \
        -dname "CN=NPN Music, OU=App, O=NPN, L=City, ST=State, C=IN"
fi

# --- 2. Create local.properties with SDK path + signing credentials ---
cat > local.properties << 'EOF'
sdk.dir=/android-sdk
keystore.storePassword=npnmusic
keystore.keyAlias=npnmusic
keystore.keyPassword=npnmusic
EOF

# --- 3. Build the release APK ---
echo ">> Building release APK (this takes several minutes)..."
chmod +x gradlew
./gradlew assembleRelease --no-daemon --stacktrace

# --- 4. Copy APKs to output directory ---
echo ">> Copying APKs to output..."
find app/build/outputs/apk -name "*.apk" -exec cp {} "$OUTPUT_DIR/" \;

# --- 5. Generate index.html with APK info ---
echo ">> Generating status page..."
APK_LIST=""
for f in "$OUTPUT_DIR"/*.apk; do
    [ -f "$f" ] || continue
    name=$(basename "$f")
    size=$(du -h "$f" | cut -f1)
    APK_LIST="$APK_LIST\n        <tr><td><a href=\"$name\">$name</a></td><td>$size</td></tr>"
done

cat > "$OUTPUT_DIR/index.html" << HTMLEOF
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>NPN MUSIC — APK Build</title>
<style>
  * { margin: 0; padding: 0; box-sizing: border-box; }
  body {
    font-family: -apple-system, system-ui, sans-serif;
    background: #110C2D;
    color: #e0e0e0;
    min-height: 100vh;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 24px;
  }
  .card {
    max-width: 520px;
    width: 100%;
    text-align: center;
  }
  .logo {
    width: 96px;
    height: 96px;
    margin: 0 auto 20px;
    background: #372DA9;
    border-radius: 24px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 40px;
  }
  h1 { font-size: 24px; margin-bottom: 8px; letter-spacing: 2px; }
  .subtitle { color: #98EB41; font-size: 14px; margin-bottom: 28px; }
  table {
    width: 100%;
    border-collapse: collapse;
    margin-bottom: 24px;
  }
  th { text-align: left; padding: 10px 12px; border-bottom: 2px solid #372DA9; color: #98EB41; font-size: 13px; text-transform: uppercase; }
  td { text-align: left; padding: 12px; border-bottom: 1px solid #2a2050; }
  td a { color: #8b8bf0; text-decoration: none; }
  td a:hover { text-decoration: underline; }
  .footer { color: #666; font-size: 12px; }
</style>
</head>
<body>
<div class="card">
  <div class="logo">🎵</div>
  <h1>NPN MUSIC</h1>
  <p class="subtitle">APK Build Complete ✓</p>
  <table>
    <thead><tr><th>APK File</th><th>Size</th></tr></thead>
    <tbody>
$(echo -e "$APK_LIST")
    </tbody>
  </table>
  <p class="footer">Tap a file to download. Use arm64-v8a for modern phones.</p>
</div>
</body>
</html>
HTMLEOF

echo ">> Done! APKs available at:"
ls -lh "$OUTPUT_DIR"/*.apk 2>/dev/null || echo "No APKs found!"

# --- 6. Serve on port 3000 so the preview can show the result ---
echo ">> Starting web server on port 3000..."
cd "$OUTPUT_DIR"
exec python3 -m http.server 3000 --bind 0.0.0.0
