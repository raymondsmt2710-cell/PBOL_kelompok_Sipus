#!/usr/bin/env sh
# Kompilasi dan jalankan SIPUS (Linux/macOS) - layout Maven, tanpa Maven CLI
set -e
cd "$(dirname "$0")"
[ -f db.properties ] || { echo "db.properties belum ada. Salin dari db.properties.example lalu sesuaikan."; exit 1; }
mkdir -p out
find src/main/java -name "*.java" > sources.txt
javac -encoding UTF-8 -cp "lib/*" -d out @sources.txt
java -cp "out:lib/*" app.Main
