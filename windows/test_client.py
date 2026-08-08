"""
test_client.py

Simulates what the Android phone does: connects to VK Companion over
the network and sends a few key events. Run this WHILE vk_companion.py
is running, in a separate terminal, to test the PC side in isolation
(no phone needed).

    python test_client.py
"""

import json
import socket
import time

from network_server import VK_PORT, get_local_ip

HOST = get_local_ip()

sock = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
sock.connect((HOST, VK_PORT))
print(f"Connected to {HOST}:{VK_PORT}")

print("Click into Notepad now. Typing starts in 3 seconds...")
time.sleep(3)

events = [
    {"type": "key", "code": "H"},
    {"type": "key", "code": "e"},
    {"type": "key", "code": "l"},
    {"type": "key", "code": "l"},
    {"type": "key", "code": "o"},
    {"type": "key", "code": "space"},
    {"type": "key", "code": "V"},
    {"type": "key", "code": "K"},
    {"type": "key", "code": "2"},
    {"type": "key", "code": "enter"},
]

for event in events:
    sock.send((json.dumps(event) + "\n").encode("utf-8"))
    time.sleep(0.05)

print("Done. Check Notepad for: 'Hello VK2' followed by a newline.")

sock.close()
