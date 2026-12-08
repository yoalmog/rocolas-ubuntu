#!/usr/bin/env bash
set -euo pipefail

echo "=== Installing Rockola Ubuntu dependencies (Java 25 LTS, Maven, FFmpeg, GStreamer, GTK) ==="
sudo apt-get update
sudo apt-get install -y \
  openjdk-25-jdk \
  maven \
  ffmpeg \
  libgtk-3-0 \
  libgl1 \
  libxtst6 \
  gstreamer1.0-libav \
  gstreamer1.0-plugins-base \
  gstreamer1.0-plugins-good \
  gstreamer1.0-plugins-bad \
  gstreamer1.0-plugins-ugly

echo "=== Building Rockola Ubuntu ==="
mvn -B clean compile

echo ""
echo "=== Done! ==="
echo "Run the app with: ./run-ubuntu.sh"
