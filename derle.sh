#!/data/data/com.termux/files/usr/bin/bash
cd ~/kavra
echo "Derleme bekleniyor (5-10 dk)..."
sleep 12
ID=$(gh run list -L1 --json databaseId -q '.[0].databaseId')
if gh run watch "$ID" --exit-status; then
  rm -rf ~/kavra-apk
  gh run download "$ID" -n kavra-apk -D ~/kavra-apk
  D=$(find ~/kavra-apk -name '*debug*.apk' | head -1)
  R=$(find ~/kavra-apk -name '*release*.apk' | head -1)
  cp "$D" ~/storage/downloads/kavra.apk
  [ -n "$R" ] && cp "$R" ~/storage/downloads/kavra-kucuk.apk
  echo "HAZIR: Downloads/kavra.apk"
  termux-open ~/storage/downloads/kavra.apk
else
  echo "=== HATA: son 60 satir ==="
  gh run view "$ID" --log-failed | tail -60
fi
