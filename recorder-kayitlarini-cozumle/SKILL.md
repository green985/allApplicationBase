---
name: recorder-kayitlarini-cozumle
description: Activate when the user asks "Recorder kayıtlarını çözümle", "Recorder kayıtlarını dinle" or otherwise asks to listen to their Google Recorder library in local Chrome and return dated transcripts in Dot chat. Do not use Google's existing transcripts.
---

# Recorder kayıtlarını çözümle

The user's goal is a reviewable Turkish-first transcript of their own Google Recorder recordings.
This is read-only and on-demand.

1. Find the user's online, authorized local Mac. Use Computer Use with Google Chrome, not an
   unrelated browser or project chat. Open or focus the existing https://recorder.google.com tab, or
   open a new Chrome tab when necessary, then refresh it. Verify the signed-in Recorder session and
   wait for the recordings list. If the device or session is unavailable, state the blocker; do not
   silently substitute the cloud browser.
2. Enumerate all visible recordings, including additional list pages or scroll as needed. Record
   each displayed recording date, clock time, and duration. Preserve these source values and
   chronological ordering.
3. For each recording, select it, start playback at its beginning, and listen through the entire
   recording using supported audio input. Never read or rely on Recorder's existing auto-generated
   transcripts. If system audio capture is unsupported, use an authorized audio-input route that
   actually receives the played recording (e.g. live voice when audibly captured); do not infer
   speech just from playback controls, title, waveform or duration. If no supported listening route
   exists, report that recording's status and continue with the rest when possible. Do not transmit
   recordings to external services without the user's specific authorization.
4. Transcribe the actual spoken language verbatim as closely as possible. Mark every unclear passage
   `[anlaşılamadı]`, including approximate audio timestamps if available. Do not guess missing
   content or treat a speaking test as an activity record.
5. Produce one consolidated message in the user's Dot chat: one entry per recording (date, time,
   duration, transcript or error). Include total recordings found and number successfully
   transcribed. No changes or deletions in Recorder, no database writes or Life Analytics entries
   unless separately requested and authorized.

Example output format:

**2026-12-24 · 20:43 · 00:03**
“[spoken content]”

**2026-12-24 · 21:45 · 00:09**
“[anlaşılamadı, 00:03–00:05]”

The example timestamps are illustrative, not content for future runs. Report only newly observed
recordings and actual audio evidence.
