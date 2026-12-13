import math
import os
import struct
import wave
from pathlib import Path

# 15 notes of a 2-octave C-major glockenspiel (C5 to C7)
NOTES = [
    ("bell_c5", 523.25),
    ("bell_d5", 587.33),
    ("bell_e5", 659.25),
    ("bell_f5", 698.46),
    ("bell_g5", 783.99),
    ("bell_a5", 880.00),
    ("bell_b5", 987.77),
    ("bell_c6", 1046.50),
    ("bell_d6", 1174.66),
    ("bell_e6", 1318.51),
    ("bell_f6", 1396.91),
    ("bell_g6", 1567.98),
    ("bell_a6", 1760.00),
    ("bell_b6", 1975.53),
    ("bell_c7", 2093.00),
]

SAMPLE_RATE = 44100
DURATION = 1.15  # seconds


def generate_glockenspiel_wav(filepath: Path, freq: float):
    n_samples = int(SAMPLE_RATE * DURATION)
    frames = bytearray()
    for i in range(n_samples):
        t = i / SAMPLE_RATE
        # Fast attack (4ms), smooth exponential bell decay
        attack = min(1.0, t / 0.004)
        body = math.sin(2.0 * math.pi * freq * t) * math.exp(-t * 3.8)
        overtone1 = 0.28 * math.sin(2.0 * math.pi * (freq * 2.756) * t) * math.exp(-t * 14.0)
        overtone2 = 0.10 * math.sin(2.0 * math.pi * (freq * 5.404) * t) * math.exp(-t * 24.0)
        sample = attack * 0.72 * (body + overtone1 + overtone2)
        val = max(-32767, min(32767, int(sample * 32767)))
        frames += struct.pack("<h", val)

    filepath.parent.mkdir(parents=True, exist_ok=True)
    with wave.open(str(filepath), "wb") as wf:
        wf.setnchannels(1)
        wf.setsampwidth(2)
        wf.setframerate(SAMPLE_RATE)
        wf.writeframes(frames)


if __name__ == "__main__":
    raw_dir = Path(__file__).resolve().parent.parent / "app" / "src" / "main" / "res" / "raw"
    for name, freq in NOTES:
        generate_glockenspiel_wav(raw_dir / f"{name}.wav", freq)
    print(f"Generated {len(NOTES)} glockenspiel WAV files in {raw_dir}")
