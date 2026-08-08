"""
vk_companion.py

The main VK Windows Companion app. This is what you actually run.
Shows this PC's local IP + port, live connection status, and a
disconnect button.

Run with:  python vk_companion.py
"""

import tkinter as tk
from tkinter import font as tkfont

from network_server import VKServer, get_local_ip, VK_PORT


class VKCompanionApp:
    def __init__(self, root: tk.Tk):
        self.root = root
        self.root.title("VK Companion")
        self.root.geometry("420x320")
        self.root.configure(bg="#121216")
        self.root.resizable(False, False)

        self.server = VKServer(on_status_change=self._on_status_change)

        self._build_ui()
        self.server.start()

        self.root.protocol("WM_DELETE_WINDOW", self._on_close)

    def _build_ui(self):
        title_font = tkfont.Font(family="Segoe UI", size=20, weight="bold")
        label_font = tkfont.Font(family="Segoe UI", size=11)
        status_font = tkfont.Font(family="Segoe UI", size=14, weight="bold")
        mono_font = tkfont.Font(family="Consolas", size=13)

        tk.Label(
            self.root, text="VK Companion", font=title_font,
            fg="#E8E8EC", bg="#121216"
        ).pack(pady=(24, 4))

        tk.Label(
            self.root, text="Type on your phone, see it here on PC",
            font=label_font, fg="#A0A0A8", bg="#121216"
        ).pack(pady=(0, 24))

        info_frame = tk.Frame(self.root, bg="#1E1E24")
        info_frame.pack(fill="x", padx=24, pady=(0, 16))

        tk.Label(
            info_frame, text="Connect your phone to:",
            font=label_font, fg="#A0A0A8", bg="#1E1E24"
        ).pack(anchor="w", padx=16, pady=(12, 0))

        ip_text = f"{get_local_ip()}:{VK_PORT}"
        tk.Label(
            info_frame, text=ip_text, font=mono_font,
            fg="#6C63FF", bg="#1E1E24"
        ).pack(anchor="w", padx=16, pady=(0, 12))

        self.status_label = tk.Label(
            self.root, text="Starting...", font=status_font,
            fg="#F44336", bg="#121216"
        )
        self.status_label.pack(pady=(8, 4))

        self.detail_label = tk.Label(
            self.root, text="", font=label_font,
            fg="#A0A0A8", bg="#121216"
        )
        self.detail_label.pack(pady=(0, 24))

        self.disconnect_btn = tk.Button(
            self.root, text="Disconnect", font=label_font,
            bg="#2D2D34", fg="#E8E8EC", activebackground="#3D3D46",
            activeforeground="#E8E8EC", relief="flat", padx=20, pady=8,
            command=self._on_disconnect_clicked
        )
        self.disconnect_btn.pack()

    def _on_status_change(self, status: str, detail: str | None = None):
        self.root.after(0, self._update_ui, status, detail)

    def _update_ui(self, status: str, detail: str | None):
        if status == "listening":
            self.status_label.config(text="Waiting for connection...", fg="#F44336")
            self.detail_label.config(text="Open VK on your phone and tap Connect")
        elif status == "connected":
            self.status_label.config(text="Connected", fg="#4CAF50")
            self.detail_label.config(text=f"Phone: {detail}")
        elif status == "disconnected":
            self.status_label.config(text="Waiting for connection...", fg="#F44336")
            self.detail_label.config(text="Open VK on your phone and tap Connect")

    def _on_disconnect_clicked(self):
        self.server.stop()
        self.server.start()

    def _on_close(self):
        self.server.stop()
        self.root.destroy()


if __name__ == "__main__":
    root = tk.Tk()
    app = VKCompanionApp(root)
    root.mainloop()
