# PRIYO CODEX changelog

Every change in every PRIYO CODEX release, newest first. Prereleases are marked *alpha* or *beta*.
This file is made from the history of `version.json` by `scripts/changelog_history.py` after each release: don't
edit it by hand.

For what the app can do today, see the [README](README.md) and the [docs](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/). The whole
documentation as one text file, for AI tools: [llms-full.txt](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/llms-full.txt).

## 0.1.7 · 2027-01-01

1. Organize chats in folders on your phone. Move several chats at once, drag a chat to a folder, or undo a move
2. Choose how to group chats, customize folder icons and counts, or back up and restore your folder organization in Settings
3. Open PDFs from chat or Files. Scroll continuously or page by page, switch to Sepia or Night, and search text on Android 15 and later
4. Ask about a whole PDF page or select an area to share. Review the image before sending
5. Use the redesigned + menu: upload a copy from your phone, or reference the original file in the workspace
6. Share text, links and files from other Android apps into a new or existing chat
7. Save a model, project and instructions as a chat preset and start new drafts from it
8. Queue messages while offline and choose when they send. Find pending messages in + → Offline messages
9. Record voice notes with the screen locked. Play chat audio in the background, skip ten seconds or change speed
10. Open Quick actions from Android Quick Settings or the Jarvis orb, and add home screen widgets for Mini Apps, voice notes and presets
11. Mini Apps can propose chat drafts or ask for a one-time agent reply with your approval
12. Expand a thinking step and long-press to copy only the text or code you need
13. Set Blur strength to 0% to turn off glass effects. Control header and message box transparency separately
14. Reduced repeated microphone beeps during hands-free Jarvis conversations on Android 13 and later
15. Fixed Antigravity MCP approvals that could fail in Teams, notifications and the floating pet while the agent worked in the background

## 0.1.6 · 2026-12-30

1. New splash screen with the P. logo and the PRIYO CODEX wordmark
2. Type /btw followed by a question to ask about the current chat while the agent keeps working. Answers appear in a side panel for Antigravity, Claude Code, OpenCode and Codex chats
3. In Codex, /btw follow-ups stay in the same temporary side chat. Review approval requests in the side panel
4. Tap the up arrow beside a queued message to see what is holding it up. In Antigravity chats you can send one follow-up at the agent's next step
5. Fixed a bug that could send a queued Codex message twice when the up arrow was tapped quickly
6. Antigravity cloud chats keep saved messages and pending follow-ups visible while history loads. You can retry loading without resending
7. Jarvis tracks long Antigravity cloud tasks more reliably across restarts and recognizes final answers followed by tool or status updates
8. Markdown and HTML exports use less memory for long chats. If an export fails, no partial file is left in Downloads
9. The built-in guide explains how to recover from a missing JADX installation or a possible zip bomb warning in REA

## 0.1.5 · 2026-12-29

1. Long-press the floating pet over another app and tap Talk to start Jarvis
2. Wide chat tables scroll sideways in Grid. Tables with three or more columns can switch to Cards
3. Zoomed chat images look sharper. Tap a full-screen image to hide or show the controls
4. Set a separate startup timeout for each Codex MCP server
5. Jarvis keeps watching Antigravity cloud tasks after a no-progress alert and reports the result when it arrives
6. Improved Antigravity cloud chat recovery after a connection drops
7. Choose how long Jarvis waits for a follow-up, from 2 to 30 seconds
8. Improved Settings layouts in narrow windows and with large text
9. Fixed the Connect to PC switch ignoring taps
10. REA detects older JADX installations and checks each component before reporting success

## 0.1.4 · 2026-12-28

1. Updated the analytics notice from upstream, and the Linux bootstrap now downloads from the project mirror.

## 0.1.3 · 2026-12-28

1. Fixed a crash when opening the app, and removed the old splash wordmark.

## 0.1.0 · 2026-12-28

1. First public release of PRIYO CODEX (version 0.1).

## 3.0.0-beta.8 (beta) · 2027-01-01

1. Expand a Codex chat in the sidebar to see its subagents. Open a subagent’s chat directly from the tool that started it
2. Check Context and Prompt cache above the message box or beside the model. See how much context is in use, cache reads and writes, and estimated time remaining when available
3. Outgoing messages and Stop now appear while PRIYO CODEX prepares a request. Cancelling before submission restores your draft and attachments
4. Codex shows when it’s compacting a conversation. Expand a file tool to see images Codex inspected
5. Choose a Termux package mirror during setup, before retrying a failed download or in Settings → Terminal → Change package mirror. Test speeds, pick a server or let Termux rotate mirrors within a region
6. Chat alerts now play a short chime by default. Turn off Notification sound in Settings → Notifications & alerts without changing vibration
7. Added optional daily usage statistics. Activity sharing starts off. Choosing No thanks sends one empty request for a monthly decline count. Open Settings → Privacy & analytics to change your choice, delete your device record or view public statistics
8. Improved Antigravity chat recovery after connection problems. Open Browser in the chat controls to get a single-use sign-in link valid for two minutes
9. Antigravity Turbo now lets you keep existing permissions or explicitly allow all current and future MCP tools across projects on the selected host
10. Fixed disabled Antigravity MCP commands starting unexpectedly and reopening sign-in prompts
11. Fixed repeated dictation retries and background microphone use. With Hands-free mode and Headset button enabled, double-tap your earbuds to wake an idle Jarvis
12. TalkBack now announces Linux update status. Choose Read terminal output to review the latest output as selectable text
13. Fixed virtual screen startup and wake lock handling on devices where Android restricts separate display groups

## 3.0.0-alpha.2 (alpha) · 2027-01-01

1. Added more options to Settings. The update is still in progress.

## 0.1.2 · 2026-12-27

1. PRIYO CODEX BETA VERSION 0.1: initial fork. Build and runtime verification pending.

## 2.0.9 · 2026-12-27

1. This is the final update for PRIYO CODEX v2: development is now shifting to PRIYO CODEX v3 (alpha testing starting soon), and the next update will go straight to v3
2. Queue follow-up messages while any agent is replying. Edit, reorder or remove messages, pause the queue, or send each one manually
3. In Settings → Agents → Message queue, choose how long to wait before sending the next message and whether to keep queued messages and attachments after a restart. Restored queues start paused for review
4. Use Read aloud on a chat reply or selected text. Pause, resume, stop, or change the playback speed from 0.5× to 2×
5. The full-screen reader highlights the current sentence and word as it reads. Tap a sentence to jump to it, skip to the previous or next sentence, or turn auto-scroll off
6. Redesigned group and team chats. They now appear alongside other conversations in the sidebar, and the sidebar and New Chat offer shortcuts to start a group, message a member, or open Teams Hub
7. Teams members can now look up older decisions and exact messages in chats they have access to, including earlier DMs after a fresh start. They can also check their own work history and read the messages around a match
8. One-to-one Teams chats now use the agent and model you choose in New Chat. Group chats and tasks keep each member's configured agent and model, and changing a member's model or provider takes effect on their next reply in an existing chat
9. Your first message and a working indicator now appear while a Teams DM opens, group chats have more space around the text you type, picking an @mention places the cursor after the name and a space, and Teams overflow menus open next to their buttons
10. Built-in browser now supports file uploads with the system file picker (single and multiple files, accept-type filtering, and camera capture). Toggle it anytime under File uploads in the browser menu; the menu button now uses a three-line menu icon
11. Plain web links in chat are now tappable. Choose PRIYO CODEX's built-in browser or your phone's default browser and optionally remember your choice. Change it in Settings → Appearance → Open chat links in
12. Added a draggable button that opens the live Virtual screen preview while the display is running. Minimize the preview to return to the button
13. Preview and choose a custom font in Settings → Terminal. The terminal also reads ~/.termux/font.ttf and uses ~/.termux/colors.properties when Use app theme is off
14. Fixed accidental Page Up and Page Down presses when swiping across the terminal's extra keys to the text input page. The sessions drawer now has one Settings button, and you can hide the left-edge marker in Settings → Terminal → Show drawer swipe hint
15. Uninstall the CLI for Antigravity, Claude Code, Codex, OpenCode, or DeepSeek Harness from that agent's settings to free up storage. PRIYO CODEX keeps your chats, settings, and saved logins unless you choose to delete them too
16. Agent logos now appear in New Chat, Settings, onboarding, and the Sessions drawer (with icon filters), and Jarvis is available in the New Chat agent picker
17. Unsent New Chat drafts are now preserved when switching conversations, and the chat input card is slightly translucent when a theme wallpaper is active
18. Added a 0+ option for tool call grouping (previously 1+), and refreshed the token usage pill with a borderless look, softer colors, and exact cache counts for input, output, cache hits, cost, and model name
19. Jump-to-bottom button (↓) in chats now sits on the bottom-right by default with a translucent look, gently fades after 1s while you read, brightens as you scroll, and stays at full contrast with TalkBack on. Customize its position, edge distance, height above the input box, background/idle opacity, and fade delay with a live preview in Settings → Appearance → Jump to Bottom Button
20. Floating switcher and page overview settings are now in Settings → Appearance → Navigation pills. The switcher has a sparkles icon by default, an optional resizable right-edge handle you can drag up or down, and long-press to lock or unlock its position (with adjustable hold duration and panel lock button)
21. Added a configurable Response timeout setting under Providers for OpenCode, Claude Code, Codex, and DeepSeek Harness (with quick presets, custom duration, and per-provider overrides)
22. Fixed model thinking and reasoning effort controls across Codex, Claude Code, DeepSeek Harness, and OpenCode, including custom provider reasoning effort levels in OpenCode
23. OpenCode now loads its models automatically even when you use another agent by default, applies model and provider switches before the next message (including after a rate-limit error), and lets you name or rename connected provider accounts under Custom providers
24. Codex and Claude Code now show when a custom API is configured. If your selected model requires sign-in, New Chat offers configured API models and keeps your draft. Codex also shows when you're using an OpenAI API key and offers Switch to ChatGPT in Account & CLI
25. You can open the model picker and check usage during a reply, then switch models once the reply finishes or you stop it. Fixed idle chats showing a reply in progress after switching conversations in OpenCode, Codex, or DeepSeek Harness
26. Antigravity now refreshes its model list and quotas on account switch, clears stale quotas on sign-out, lets you retry sign-in cleanly after canceling the browser prompt, and adds an optional Disable AGY telemetry uploads setting for metered connections
27. If you skipped Linux setup during onboarding, Antigravity chat now offers to install the bootstrap. On devices without local setup support, it offers a shortcut to Connect to PC
28. The floating pet now comes back after Android closes PRIYO CODEX or you swipe the app out of Recents, and opens the floating chat properly. With Always enabled, it also returns after a reboot; choosing Exit hides it until you reopen PRIYO CODEX
29. Fixed a startup crash and an issue that prevented agents from starting when you opened PRIYO CODEX through a floating chat
30. Fixed crashes that could happen when PRIYO CODEX ran out of memory while loading long Antigravity chats, displaying large images or using the browser
31. Chats now load smaller image previews in the background so scrolling stays responsive. Antigravity shows previews of long notices and task results and frees memory when a reply finishes
32. Agent Memory now skips unchanged history and saves only new exchanges. Fixed duplicate saves and cases where an older copy could overwrite newer messages
33. Fixed missing prompts in OpenCode and brief flashes of the previous conversation when starting a new chat
34. MCP servers using an outdated device ID now show a warning, and editing and saving the server updates it to this phone's current device ID
35. Menus and dialogs now follow the layout direction of your chosen app language even when your phone uses a different direction. Fixed crashes in cloud previews and mini apps in some languages
36. Fixed Android foreground service startup crashes affecting the terminal, ADB, Jarvis, Network Interceptor, and voice calls, as well as startup crashes on some Android WebView versions, during beta update initialization, and when the Teams database fails to open (with a new Retry button on the Teams page)
37. Added file picker fallbacks for chat attachments, browser uploads, and imports (with a message if no picker can open), and fixed crashes when installing or updating PRIYO CODEX plugins from ZIP files on devices without a file picker
38. Fixed an error when the connection to the agent bridge closed while a request was finishing
39. Security hardening: prevented git argument injection and diff path traversal in the bridge, added size limits and staged extraction for archive installs and conversation restores, and updated the bridge and netcap Go toolchain to 1.26.12
