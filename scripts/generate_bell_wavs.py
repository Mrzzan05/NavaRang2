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
    nyquist_guard = SAMPLE_RATE * 0.45
    frames = bytearray()
    fade_out_start = DURATION - 0.03
    for i in range(n_samples):
        t = i / SAMPLE_RATE
        # Crisp mallet attack (3.5ms), smooth glockenspiel bell decay, and click-free tail fade
        attack = min(1.0, t / 0.0035)
        tail_fade = 1.0 if t < fade_out_start else max(0.0, (DURATION - t) / 0.03)
        # Warm fundamental + slight chorus shimmer for rich metallic resonance
        body = math.sin(2.0 * math.pi * freq * t) * math.exp(-t * 3.6)
        shimmer = 0.06 * math.sin(2.0 * math.pi * (freq * 1.0018) * t) * math.exp(-t * 4.2)
        overtone1_f = freq * 2.756
        overtone1 = (
            0.26 * math.sin(2.0 * math.pi * overtone1_f * t) * math.exp(-t * 13.5)
            if overtone1_f < nyquist_guard
            else 0.0
        )
        overtone2_f = freq * 5.404
        overtone2 = (
            0.09 * math.sin(2.0 * math.pi * overtone2_f * t) * math.exp(-t * 23.0)
            if overtone2_f < nyquist_guard
            else 0.0
        )
        # Gentle resonant mallet tap transient (very short)
        tap_f = min(freq * 4.0, nyquist_guard * 0.85)
        tap = 0.08 * math.sin(2.0 * math.pi * tap_f * t) * math.exp(-t * 95.0)
        sample = attack * tail_fade * 0.72 * (body + shimmer + overtone1 + overtone2 + tap)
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
