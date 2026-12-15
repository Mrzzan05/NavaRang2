# Adding a song

1. Create `app/src/main/assets/songs/my_song.json` (copy `twinkle_star.json` as a template).
2. Add `"my_song"` to `app/src/main/assets/songs/index.json`.
3. Push. `SongJsonValidationTest` checks the file and tells you exactly which note is wrong.

```json
{
  "id": "my_song",            // must equal the file name
  "title": "اسم آهنگ",
  "subtitle": "یک جمله‌ی کوتاه برای کودک",
  "category": "کودکانه",
  "difficulty": "easy",       // easy | medium | hard
  "defaultBpm": 100,
  "emoji": "🎵",
  "steps": [                  // split the song into short phrases (ids 1,2,3,...)
    {
      "id": 1,
      "title": "اولین جمله",
      "hint": "دو تا آبی، دو تا زرد",
      "notes": [
        { "pitch": "C", "octave": 1, "beats": 1.0 },
        { "pitch": "G", "octave": 2, "beats": 2.0 }
      ]
    }
  ]
}
```
- `pitch`: C D E F G A B (the bellz has no sharps/flats, so pick songs/keys that fit).
- `octave`: `1` = first (big) row, `2` = second (small) row, `3` is only valid for the last high C.
- `beats`: length of the note (1.0 = one beat). Tip: 2–6 notes per phrase is easiest for beginners.
- Keep phrases short and write the `hint` in colors, not note names.
