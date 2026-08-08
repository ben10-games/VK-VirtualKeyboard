"""
key_simulator.py

Translates VK key event codes (strings like "a", "backspace", "enter")
into real Windows keystrokes using pynput, which calls Windows' SendInput
API under the hood.
"""

from pynput.keyboard import Controller, Key

keyboard = Controller()

SPECIAL_KEYS = {
    "backspace": Key.backspace,
    "enter": Key.enter,
    "space": Key.space,
    "tab": Key.tab,
}


def simulate_key(code: str, shift: bool = False) -> None:
    """
    Simulate a single key press + release on Windows.
    """
    if code in SPECIAL_KEYS:
        keyboard.press(SPECIAL_KEYS[code])
        keyboard.release(SPECIAL_KEYS[code])
        return

    if shift:
        with keyboard.pressed(Key.shift):
            keyboard.press(code)
            keyboard.release(code)
    else:
        keyboard.press(code)
        keyboard.release(code)


if __name__ == "__main__":
    import time

    print("Click into Notepad now. Typing starts in 3 seconds...")
    time.sleep(3)

    test_sequence = ["H", "e", "l", "l", "o", "space", "V", "K", "enter"]
    for code in test_sequence:
        simulate_key(code)
        time.sleep(0.05)

    print("Done. Check Notepad for: 'Hello VK' followed by a newline.")
