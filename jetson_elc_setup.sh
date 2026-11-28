#!/bin/bash
# ELC Jetson setup — run this ON the Jetson after: ssh nvidia@192.168.55.1
# Password for sudo: nvidia

set -e
echo "=== 1) Internet check ==="
if ! ping -c 2 8.8.8.8; then
  echo "ERROR: No internet on Jetson. Connect Wi-Fi or Ethernet first."
  echo "Wi-Fi example:"
  echo '  sudo nmcli device wifi connect "SSID" password "PASSWORD"'
  exit 1
fi

echo "=== 2) Docker images ==="
echo nvidia | sudo -S docker images

echo "=== 3) Pull image (JetPack 4.6 / r32.7.1) ==="
echo nvidia | sudo -S docker pull nvcr.io/nvidia/l4t-pytorch:r32.7.1-pth1.9-py3

echo "=== 4) Shared folder ==="
mkdir -p /home/nvidia/Desktop/ELC/test
ls -la /home/nvidia/Desktop/ELC/ || true

echo "=== 5) Starting container (interactive) ==="
echo "Inside container, your files are at /home/test"
echo nvidia | sudo -S docker run -it --rm --network host \
  --volume /home/nvidia/Desktop/ELC/test:/home/test \
  --device /dev/video0 \
  --runtime runc \
  nvcr.io/nvidia/l4t-pytorch:r32.7.1-pth1.9-py3
