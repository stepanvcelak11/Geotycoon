#!/bin/sh
# Vytvoří podpisový klíč pro Google Play (macOS, Linux). Spusť jednou: sh vytvor-klic.sh
set -e
cd "$(dirname "$0")"
if [ -f topograf.jks ]; then echo "Klíč už existuje, nic neměním."; exit 0; fi
umask 077
H=$(od -An -N24 -tx1 /dev/urandom | tr -d ' \n')
keytool -genkeypair -keystore topograf.jks -storetype PKCS12 -alias topograf -keyalg RSA -keysize 4096 -validity 10950 -storepass "$H" -keypass "$H" -dname "CN=Topograf"
printf 'storeFile=topograf.jks\nstorePassword=%s\nkeyAlias=topograf\nkeyPassword=%s\n' "$H" "$H" > klic.properties
echo "Hotovo. Soubory topograf.jks a klic.properties si zálohuj mimo počítač a nikam je nenahrávej."
