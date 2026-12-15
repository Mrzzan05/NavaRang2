import math
import struct
import wave
from pathlib import Path

# 15 notes of a 2-octave C-major glockenspiel (C5 to C7)
NOTES = [
    ("c5", 523.25),
    ("d5", 587.33),
    ("e5", 659.25),
    ("f5", 698.46),
    ("g5", 783.99),
    ("a5", 880.00),
    ("b5", 987.77),
    ("c6", 1046.50),
    ("d6", 1174.66),
    ("e6", 1318.51),
    ("f6", 1396.91),
    ("g6", 1567.98),
    ("a6", 1760.00),
    ("b6", 1975.53),
    ("c7", 2093.00),
]


def write_wav(filepath: Path, sample_rate: int, samples: list[float]):
    frames = bytearray()
    for s in samples:
        val = max(-32767, min(32767, int(s * 32767)))
        frames += struct.pack("<h", val)
    filepath.parent.mkdir(parents=True, exist_ok=True)
    with wave.open(str(filepath), "wb") as wf:
        wf.setnchannels(1)
        wf.setsampwidth(2)
        wf.setframerate(sample_rate)
        wf.writeframes(frames)


def generate_glockenspiel(filepath: Path, freq: float):
    sr = 44100
    dur = 1.15
    n = int(sr * dur)
    nyq = sr * 0.45
    fade_start = dur - 0.03
    out = []
    for i in range(n):
        t = i / sr
        attack = min(1.0, t / 0.0035)
        tail = 1.0 if t < fade_start else max(0.0, (dur - t) / 0.03)
        body = math.sin(2.0 * math.pi * freq * t) * math.exp(-t * 3.6)
        shimmer = 0.06 * math.sin(2.0 * math.pi * (freq * 1.0018) * t) * math.exp(-t * 4.2)
        f1 = freq * 2.756
        o1 = 0.26 * math.sin(2.0 * math.pi * f1 * t) * math.exp(-t * 13.5) if f1 < nyq else 0.0
        f2 = freq * 5.404
        o2 = 0.09 * math.sin(2.0 * math.pi * f2 * t) * math.exp(-t * 23.0) if f2 < nyq else 0.0
        tap_f = min(freq * 4.0, nyq * 0.85)
        tap = 0.08 * math.sin(2.0 * math.pi * tap_f * t) * math.exp(-t * 95.0)
        out.append(attack * tail * 0.72 * (body + shimmer + o1 + o2 + tap))
    write_wav(filepath, sr, out)


def generate_marimba(filepath: Path, freq: float):
    """Warm wooden marimba pitched in its authentic rich C4–C6 register."""
    sr = 32000
    dur = 0.72
    n = int(sr * dur)
    nyq = sr * 0.45
    f0 = freq * 0.5  # C4–C6 warm rosewood register
    fade_start = dur - 0.035
    out = []
    for i in range(n):
        t = i / sr
        attack = min(1.0, t / 0.006)
        tail = 1.0 if t < fade_start else max(0.0, (dur - t) / 0.035)
        # Rich woody fundamental + tuned 4th harmonic (classic arch-cut rosewood bar)
        body = math.sin(2.0 * math.pi * f0 * t) * math.exp(-t * 6.2)
        warm2 = 0.14 * math.sin(2.0 * math.pi * (f0 * 2.0) * t) * math.exp(-t * 16.0) if f0 * 2.0 < nyq else 0.0
        arch4 = 0.24 * math.sin(2.0 * math.pi * (f0 * 3.98) * t) * math.exp(-t * 22.0) if f0 * 3.98 < nyq else 0.0
        # Soft yarn mallet woody knock
        knock_f = min(f0 * 2.5, nyq * 0.8)
        knock = 0.12 * math.sin(2.0 * math.pi * knock_f * t) * math.exp(-t * 65.0)
        out.append(attack * tail * 0.82 * (body + warm2 + arch4 + knock))
    write_wav(filepath, sr, out)


def generate_musicbox(filepath: Path, freq: float):
    """Delicate fairy-tale wind-up music box tine pluck."""
    sr = 32000
    dur = 1.05
    n = int(sr * dur)
    nyq = sr * 0.45
    fade_start = dur - 0.04
    out = []
    for i in range(n):
        t = i / sr
        attack = min(1.0, t / 0.0018)
        tail = 1.0 if t < fade_start else max(0.0, (dur - t) / 0.04)
        # Crisp tine fundamental + crystalline shimmer + tiny metallic pluck
        body = math.sin(2.0 * math.pi * freq * t) * math.exp(-t * 3.1)
        detune = 0.14 * math.sin(2.0 * math.pi * (freq * 1.0032) * t) * math.exp(-t * 3.6)
        f2 = freq * 2.0
        o2 = 0.16 * math.sin(2.0 * math.pi * f2 * t) * math.exp(-t * 7.5) if f2 < nyq else 0.0
        f3 = freq * 3.01
        o3 = 0.12 * math.sin(2.0 * math.pi * f3 * t) * math.exp(-t * 14.0) if f3 < nyq else 0.0
        pluck_f = min(freq * 6.2, nyq * 0.9)
        pluck = 0.18 * math.sin(2.0 * math.pi * pluck_f * t) * math.exp(-t * 85.0)
        out.append(attack * tail * 0.68 * (body + detune + o2 + o3 + pluck))
    write_wav(filepath, sr, out)


def generate_sfx(raw_dir: Path):
    sr = 22050

    # 1. Juicy bubble/star pop (for catching stars in Star Rain!)
    dur = 0.20
    n = int(sr * dur)
    pop = []
    phase = 0.0
    for i in range(n):
        t = i / sr
        f = 580.0 + 920.0 * (1.0 - math.exp(-t * 24.0))
        phase += 2.0 * math.pi * f / sr
        env = min(1.0, t / 0.008) * math.exp(-t * 16.0)
        sparkle = 0.3 * math.sin(2.0 * math.pi * 2093.0 * t) * math.exp(-t * 20.0)
        pop.append(0.75 * env * (math.sin(phase) + sparkle))
    write_wav(raw_dir / "sfx_star_pop.wav", sr, pop)

    # 2. Gentle playful wooden boop (for wrong tap - soft and friendly, never scary!)
    dur = 0.22
    n = int(sr * dur)
    boop = []
    phase = 0.0
    for i in range(n):
        t = i / sr
        f = 340.0 - 110.0 * (t / dur)
        phase += 2.0 * math.pi * f / sr
        env = min(1.0, t / 0.010) * math.exp(-t * 14.0)
        boop.append(0.55 * env * math.sin(phase))
    write_wav(raw_dir / "sfx_wrong_boop.wav", sr, boop)

    # 3. Sparkling cheer chime (quick bright C-E-G-C arpeggio)
    dur = 0.72
    n = int(sr * dur)
    chime = [0.0] * n
    chord = [(0.0, 1046.50), (0.085, 1318.51), (0.17, 1567.98), (0.26, 2093.00)]
    for start, freq in chord:
        s_idx = int(start * sr)
        for i in range(s_idx, n):
            t = (i - s_idx) / sr
            env = min(1.0, t / 0.004) * math.exp(-t * 6.5)
            chime[i] += 0.30 * env * (math.sin(2.0 * math.pi * freq * t) + 0.25 * math.sin(2.0 * math.pi * freq * 2.0 * t))
    write_wav(raw_dir / "sfx_cheer_chime.wav", sr, [max(-0.95, min(0.95, x)) for x in chime])

    # 4. Concert victory fanfare (joyful ascending chord sparkle)
    dur = 1.10
    n = int(sr * dur)
    fanfare = [0.0] * n
    notes = [
        (0.00, 783.99), (0.09, 1046.50), (0.18, 1318.51), (0.27, 1567.98),
        (0.38, 1318.51), (0.48, 1567.98), (0.58, 2093.00), (0.58, 1567.98), (0.58, 1318.51)
    ]
    for start, freq in notes:
        s_idx = int(start * sr)
        for i in range(s_idx, n):
            t = (i - s_idx) / sr
            env = min(1.0, t / 0.004) * math.exp(-t * 4.8)
            fanfare[i] += 0.24 * env * (math.sin(2.0 * math.pi * freq * t) + 0.2 * math.sin(2.0 * math.pi * freq * 2.0 * t))
    write_wav(raw_dir / "sfx_concert_fanfare.wav", sr, [max(-0.95, min(0.95, x)) for x in fanfare])


if __name__ == "__main__":
    raw_dir = Path(__file__).resolve().parent.parent / "app" / "src" / "main" / "res" / "raw"
    for suffix, freq in NOTES:
        generate_glockenspiel(raw_dir / f"bell_{suffix}.wav", freq)
        generate_marimba(raw_dir / f"marimba_{suffix}.wav", freq)
        generate_musicbox(raw_dir / f"musicbox_{suffix}.wav", freq)
    generate_sfx(raw_dir)
    print(f"Generated {len(NOTES) * 3} instrument WAVs + 4 SFX WAVs in {raw_dir}")
