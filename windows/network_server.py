"""
network_server.py

Listens for a connection from the VK Android app over the local Wi-Fi
network. When the phone connects and sends key events, this translates
them into real Windows keystrokes using key_simulator.

Protocol: newline-delimited JSON, one key event per line, e.g.
    {"type": "key", "code": "a", "shift": false}\n
"""

import json
import socket
import threading

from key_simulator import simulate_key

VK_PORT = 65432


def get_local_ip() -> str:
    """Find this PC's local network IP address (e.g. 192.168.1.42)."""
    s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
    try:
        s.connect(("8.8.8.8", 80))
        ip = s.getsockname()[0]
    except Exception:
        ip = "127.0.0.1"
    finally:
        s.close()
    return ip


class VKServer:
    def __init__(self, on_status_change=None):
        self.on_status_change = on_status_change or (lambda *a: None)
        self._server_socket: socket.socket | None = None
        self._client_socket: socket.socket | None = None
        self._thread: threading.Thread | None = None
        self._running = False

    def start(self):
        self._running = True
        self._thread = threading.Thread(target=self._run, daemon=True)
        self._thread.start()

    def stop(self):
        self._running = False
        if self._client_socket:
            try:
                self._client_socket.close()
            except OSError:
                pass
        if self._server_socket:
            try:
                self._server_socket.close()
            except OSError:
                pass
        self.on_status_change("disconnected")

    def _run(self):
        self._server_socket = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
        self._server_socket.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
        self._server_socket.bind(("0.0.0.0", VK_PORT))
        self._server_socket.listen(1)

        self.on_status_change("listening")

        while self._running:
            try:
                self._server_socket.settimeout(1.0)
                try:
                    client, addr = self._server_socket.accept()
                except socket.timeout:
                    continue

                self._client_socket = client
                self.on_status_change("connected", addr[0])
                self._handle_client(client)

            except OSError:
                break

        self.on_status_change("disconnected")

    def _handle_client(self, client: socket.socket):
        buffer = ""
        client.settimeout(1.0)

        while self._running:
            try:
                data = client.recv(1024)
                if not data:
                    break
                buffer += data.decode("utf-8")

                while "\n" in buffer:
                    line, buffer = buffer.split("\n", 1)
                    line = line.strip()
                    if not line:
                        continue
                    self._process_event(line)

            except socket.timeout:
                continue
            except (OSError, UnicodeDecodeError):
                break

        client.close()
        self.on_status_change("disconnected")

    def _process_event(self, line: str):
        try:
            event = json.loads(line)
        except json.JSONDecodeError:
            return

        if event.get("type") == "key":
            code = event.get("code")
            shift = event.get("shift", False)
            if code:
                simulate_key(code, shift)


if __name__ == "__main__":
    def status_callback(status, detail=None):
        if detail:
            print(f"Status: {status} ({detail})")
        else:
            print(f"Status: {status}")

    print(f"Your PC's local IP is: {get_local_ip()}")
    print(f"VK will listen on port {VK_PORT}")
    print("Waiting for a connection... (Ctrl+C to stop)")

    server = VKServer(on_status_change=status_callback)
    server.start()

    try:
        while True:
            pass
    except KeyboardInterrupt:
        server.stop()
        print("Stopped.")
