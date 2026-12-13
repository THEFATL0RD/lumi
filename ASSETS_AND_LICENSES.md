# Asset Register & Provenance

All visual and audio assets in LUMI v1.0.0 are 100% original and authored directly in project source code, with no third-party copyrighted artwork, anime frames, vocals, or music samples.

| Asset | Location | Origin & License | Notes |
| --- | --- | --- | --- |
| Original mascot **Nima** | `app/src/main/java/.../feature/home/components/NimaCharacter.kt` | Original Compose `Canvas` artwork authored for LUMI | Distinct seafoam-mint bob + single asymmetrical side tuft, lilac/gold eyes, graphite/coral hoodie, floating star sprite. |
| Falling bulb & pop burst | `app/src/main/java/.../feature/home/components/FallingBulbControl.kt` | Original Compose `Canvas` artwork authored for LUMI | Warm soft-gold bulb and non-flashing sparkle burst. |
| Bounded ambient particles | `app/src/main/java/.../feature/home/components/AmbientParticles.kt` | Original Compose `Canvas` particles authored for LUMI | Fixed max budget of 14 seeded particles. |
| Adaptive launcher icon | `app/src/main/res/drawable/ic_launcher_foreground.xml` | Original Android VectorDrawable authored for LUMI | Bulb-and-star motif on Midnight Ink background. |
| UI chime & pop sound effects | `app/src/main/java/.../core/audio/SoundEffectPlayer.kt` | Original in-memory PCM sine-envelope synthesis via `AudioTrack` | Off by default on first launch; no external audio files. |
| UI & navigation icons | `androidx.compose.material:material-icons-extended` | Apache License 2.0 (AndroidX Material Icons) | Standard 24dp vector icons. |
