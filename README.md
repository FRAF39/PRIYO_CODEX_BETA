<div align="center">

<img src="docs/readme/icon.svg" alt="PRIYO CODEX app icon" width="112">

# PRIYO CODEX

*A gem that defies gravity. A full coding environment, light enough to carry in your pocket.*

**An AI coding workspace for Android: Antigravity, Claude Code, OpenCode, Codex and DeepSeek Harness agents, a real Linux terminal, a code editor and a browser the agent can control, all in one app.**

[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Go](https://img.shields.io/badge/Bridge-Go-00ADD8?style=flat-square&logo=go&logoColor=white)](https://go.dev)
[![License](https://img.shields.io/badge/License-GPLv3-blue?style=flat-square)](LICENSE)
[![Releases](https://img.shields.io/github/v/release/FRAF39/PRIYO_CODEX_BETA?style=flat-square&label=Download)](https://github.com/FRAF39/PRIYO_CODEX_BETA/releases)
[![Total GitHub release downloads](https://img.shields.io/github/downloads/FRAF39/PRIYO_CODEX_BETA/total?style=flat-square&label=Downloads&color=blue)](#github-downloads)

[Download](https://github.com/FRAF39/PRIYO_CODEX_BETA/releases) · [App guide](app-guide/README.md) · [Website](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/) · [Docs & guides](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/) · [Changelog](CHANGELOG.md) · [Public statistics](https://example.invalid) · [PRIYO CODEX for PC](https://github.com/FRAF39/PRIYO_CODEX_BETA_for_pc) · [Plugin SDK](extension_docs/README.md) · [Telegram](https://t.me/PRIYO_CODEX) · [Telegram community](https://t.me/PRIYO_CODEX) · [Donate](https://github.com/FRAF39/PRIYO_CODEX_BETA)

<br>

[![Join the PRIYO CODEX Telegram](https://img.shields.io/badge/Join%20the%20PRIYO%20CODEX%20Telegram-5865F2?style=for-the-badge&logo=telegram&logoColor=white)](https://t.me/PRIYO_CODEX)

**Get help, share what you build and hear about new releases first.**

<br>

<img src="docs/readme/hero.webp" alt="PRIYO CODEX on a phone: code editor, live browser preview, Claude Code chat, Linux terminal and model picker" width="100%">

</div>

---

> **A small confession about the UI**
>
> Every night I look at PRIYO CODEX and think, “I finally nailed the design.” Every morning I open it and think, “Who made this button so ugly?” I checked `git blame`. It’s me. Again.
>
> Starting with the next release, I’m taking my design cues from [Eta](https://github.com/Mangi-11/Eta). [Mangi-11](https://github.com/Mangi-11) has a much better eye for the little things, right down to how a menu opens. I’m using Eta as the reference for the whole UI, starting with [chat and the sidebar](docs/eta_ui_guide/README.md). Thanks for making such a lovely app and sharing how it works.

AI contributors working on the redesign should update the [progress tracker](docs/eta_ui_guide/PROGRESS.md) after each phase and follow the [phone testing workflow](docs/eta_ui_guide/README.md#ai-workflow-and-phone-testing) before moving on.

## See it in action

<div align="center">

A full tour on a real phone: launch, chats, settings and themes, then Claude Code builds an animated solar system from one prompt, and it runs in the app's own terminal and browser. Real recording, sped up.

<video src="https://github.com/user-attachments/assets/821731b9-9713-4988-b358-09dc62aef006" width="360" controls autoplay loop muted playsinline></video>

</div>

---

## Screenshots

<table>
  <tr>
    <td colspan="4" align="center"><b>🤖 Agents that actually code</b></td>
  </tr>
  <tr>
    <td align="center" width="25%"><img src="docs/readme/screens/agent_picker.webp" alt="Pick Antigravity, Claude Code, OpenCode or Codex" width="200"><br><sub>Pick your agent</sub></td>
    <td align="center" width="25%"><img src="docs/readme/screens/chat_agent_working.webp" alt="Claude Code working: thinking, to-do list and file edits" width="200"><br><sub>Thinking, to-dos and live edits</sub></td>
    <td align="center" width="25%"><img src="docs/readme/screens/chat_agent_summary.webp" alt="Claude Code summary with token stats" width="200"><br><sub>Tool cards and token stats</sub></td>
    <td align="center" width="25%"><img src="docs/readme/screens/model_picker_usage.webp" alt="Model picker with 5-hour and weekly plan usage" width="200"><br><sub>Models and plan usage</sub></td>
  </tr>
  <tr>
    <td colspan="4" align="center"><b>🛠️ Build, run and preview on the phone</b></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/readme/screens/code_editor.webp" alt="Code editor with tabs and syntax highlighting" width="200"><br><sub>Code editor</sub></td>
    <td align="center"><img src="docs/readme/screens/terminal_fastfetch.webp" alt="Linux terminal running fastfetch and a web server" width="200"><br><sub>Real Linux terminal</sub></td>
    <td align="center"><img src="docs/readme/screens/browser_live_preview.webp" alt="Built-in browser previewing the app the agent built" width="200"><br><sub>Live preview in the browser</sub></td>
    <td align="center"><img src="docs/readme/screens/solar_system.webp" alt="Animated solar system the agent built from one prompt" width="200"><br><sub>Built from one prompt</sub></td>
  </tr>
  <tr>
    <td colspan="4" align="center"><b>⚙️ Make it yours</b></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/readme/screens/themes_light.webp" alt="Theme gallery with light and dark themes" width="200"><br><sub>Light and dark themes</sub></td>
    <td align="center"><img src="docs/readme/screens/settings.webp" alt="Settings" width="200"><br><sub>Settings</sub></td>
    <td align="center"><img src="docs/readme/screens/mcp_presets.webp" alt="One-tap MCP server presets" width="200"><br><sub>One-tap MCP servers</sub></td>
    <td align="center"><img src="docs/readme/screens/jarvis_settings.webp" alt="Jarvis voice assistant settings" width="200"><br><sub>Jarvis voice assistant</sub></td>
  </tr>
</table>

---

## What you get

**Looking for a setting or trying to do something in PRIYO CODEX?** Open the [built-in app guide](app-guide/README.md) or ask `/pskcodx` in chat. The repository includes the same Markdown the app uses for exact Settings paths, shortcuts and troubleshooting. Choose the guide for your release channel.

Each title below opens a longer guide on the [website](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/). AI assistants can also read the website documentation in [llms-full.txt](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/llms-full.txt) or browse its [index](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/llms.txt).

### Five coding agents

Each one is the real CLI of its maker, running in the app's Linux environment. The app reads their structured output, so replies, approvals, questions, subagents and diffs show up as a proper chat, not terminal text. Turn on any of them in **Settings → Agents**.

| Agent | In short |
| :--- | :--- |
| [**Antigravity**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/agents/antigravity/) | Google's `agy` CLI on your Google plan: live quota, security presets and cloud agents. |
| [**Claude Code**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/agents/claude-code/) | Anthropic's `claude` CLI: your Claude plan or Console account, or OpenRouter, Kimi, DeepSeek and GLM with your own key. |
| [**OpenCode**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/agents/opencode/) | The open-source agent: 200+ providers, local models with Ollama or LM Studio, and free models with no account. |
| [**Codex**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/agents/codex/) | OpenAI's `codex` CLI with your ChatGPT account: plan mode, `/review` and queued messages. |
| [**DeepSeek Harness**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/agents/deepseek-harness/) | DeepSeek's `dsh`: 24 built-in providers or your own OpenAI, Anthropic or Gemini endpoint. In the normal (arm64) app for now. |

- [**Bring your own models**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/agents/bring-your-own-models/): use other providers, local models and free models with your own keys.
- [**On-device models**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/power-features/on-device-models/): chat offline with a model that runs on the phone's GPU.

### Chat and voice

- [**Chat**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/using-the-app/chat/): streaming replies, tool cards with diffs, approvals, plan mode, subagents, images, costs and slash commands.
- [**Jarvis**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/power-features/jarvis/): use the whole app by voice and hand over long tasks, even with the screen off.
- [**Teams**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/power-features/teams/): AI members you work with like colleagues, each with a role, a memory and their own agent.
- [**Global context**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/tools-and-extensions/global-context/) and [**agent memory**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/tools-and-extensions/agent-memory/): standing instructions and memory shared by every agent.

### Build on the phone

- [**Linux terminal**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/using-the-app/terminal/): Termux packages with `pkg`, Python, Node, Git and Go. No root and no proot.
- [**Code editor and Git**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/using-the-app/editor-and-git/): a touch-friendly editor, diffs, commit, pull and push, plus [GitHub](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/power-features/github/) sign-in.
- [**Browser**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/using-the-app/browser/): preview your site, let the agent click around, or drive it with Playwright and Puppeteer.
- [**Build Android apps**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/power-features/android-development/): Kotlin / Compose, Flutter and React Native, built on the phone.
- [**Ubuntu chroot**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/power-features/ubuntu-chroot/): on rooted phones, a real Ubuntu with `apt`, `glibc` and `sudo` at full speed.
- [**Linux desktop**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/power-features/x11-desktop/): XFCE or LXQt and Linux GUI apps through Termux:X11.
- [**Checkpoints**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/power-features/project-checkpoints/): a hidden copy of the project before every message, to undo what an agent did.

### Tools for your agents

- [**Built-in MCP servers**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/tools-and-extensions/built-in-mcp-servers/): one tap gives every agent the browser, the terminal, your phone, your notes, themes, pets and more.
- [**Plugins**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/tools-and-extensions/custom-plugins/) and [**skills**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/tools-and-extensions/skills/): add tools and know-how to the agents, from a ZIP or a GitHub repository ([Plugin SDK](extension_docs/README.md)).
- [**Mini apps**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/power-features/mini-apps/): small apps that run like real Android apps, from the store or built by an agent.
- [**Reverse engineering**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/power-features/reverse-engineering/): REA lets agents unpack APKs and dig into Flutter, React Native and native code.
- [**Android automation**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/power-features/android-automation/): agents tap, type and read the phone, or use apps on a hidden virtual screen (beta).
- [**Network Interceptor**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/power-features/network-interceptor/): see, edit and replay what the apps on your phone send, and let agents read the traffic.

### Your phone, your way

- [**Themes**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/settings/themes/): light, dark and custom themes, with drawn wallpapers or your own picture.
- [**Pets**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/power-features/pets/): Gemmy and friends show which chats need you, even over other apps, with more in the Pet Store.
- [**Floating chat**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/using-the-app/floating-chat-and-gemmy/): chat and keep notes on top of any other app.
- [**Home screen**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/power-features/home-screen/): widgets for chats and scripts, any chat as an icon, and your files in other apps.
- [**Private Space**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/power-features/private-space/): passwords, API keys and 2FA codes, encrypted and out of reach of the agents.
- [**Your language**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/settings/language/): languages made by the community, or let an agent translate the app.
- [**Notes and files**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/using-the-app/files-and-notes/): notes, to-dos and a file manager, also open to the agents.
- [**Backups**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/power-features/backups/) and [**data protection**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/power-features/data-protection/): back up the environment, projects and chats, and guard against an accidental uninstall.

### Run the agents elsewhere

- [**Connect to PC**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/power-features/connect-to-pc/): use the agents on your PC from the phone, with [PRIYO CODEX for PC](https://github.com/FRAF39/PRIYO_CODEX_BETA_for_pc) (a VS Code extension, or in your browser without VS Code). Same chats on both.
- [**Server mode**](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/power-features/server-mode/): run the agents on your own VPS, so they keep working while the phone sleeps. Full guide: [docs/remote-server.md](docs/remote-server.md).
- **Cloud agents**: run [Antigravity](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/agents/antigravity/) chats on a Google cloud machine.

> [!CAUTION]
> A server on the internet is a target. Before you put the bridge on one, read the security part of the [server guide](docs/remote-server.md) and test your protections yourself.

---

## Download

Get the latest APK from [Releases](https://github.com/FRAF39/PRIYO_CODEX_BETA/releases). [Which APK to pick](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/getting-started/downloads/), and [how to install it](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/getting-started/installation/). Coming from the old `com.termux` build? See [Moving from the old app](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/getting-started/moving-from-the-old-app/).

**Termux inside, not a Termux fork.** The app is written from scratch and uses Termux's terminal libraries, bootstrap and packages. It installs as `ai.pskcodx` next to the Termux app, and rewrites each package for its own path instead of using proot, so everything runs at full speed. The common `termux-*` commands are built in; for the rest, install PRIYO CODEX's [Termux:API](https://github.com/termux/termux-api/releases) and [Termux:X11](https://github.com/termux/termux-x11/releases/latest) companions ([details](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/other-apps/termux-companions/)).

---

## How it works

The app talks to a local Go server, the bridge, which starts the agents and relays their work. More on the website: [How it works](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/getting-started/how-it-works/).

```
┌──────────────────────────────────────────────────────────────────────────┐
│                           PRIYO CODEX Android app                            │
│         Compose UI · terminal · editor · browser · MCPs · Jarvis         │
└───────────────────────┬─────────────────────────────────┬────────────────┘
                        │ HTTP / WebSocket                │ HTTP / WS
                        │ localhost:1234                  │ localhost:1235
┌───────────────────────┴────────────────────────┐   ┌────┴────────────────┐
│              agy_ide_bridge (Go)               │   │   Antigravity hub   │
│      Git · files · plugins · agent relays      ├──►│      agy --hub      │
│       starts and supervises every agent        ├─┐ │  (Google's agy CLI) │
└───────┬──────────────────┬──────────────────┬──┘ │ └─────────────────────┘
        │ stream-json      │ HTTP + SSE       │    └─ JSON-RPC (stdio) ─┐
        │                  │                  │ JSON-RPC (stdio)        │
┌───────┴────────┐ ┌───────┴────────┐ ┌───────┴────────┐ ┌──────────────┴─┐
│  Claude Code   │ │    OpenCode    │ │     Codex      │ │DeepSeek Harness│
│  one process   │ │   one shared   │ │   one shared   │ │   one shared   │
│    per chat    │ │ opencode serve │ │codex app-server│ │   dsh process  │
└────────────────┘ └────────────────┘ └────────────────┘ └────────────────┘
```

---

## Building from source

**Requirements:** JDK 21, the Android SDK (API 37), Android NDK 27.1.12297006 for the Termux terminal library and Go 1.26.5 or newer for the bridge.

```bash
git clone https://github.com/FRAF39/PRIYO_CODEX_BETA.git
cd pskcodx
git submodule update --init --depth 1 termux-am termux-terminal-emulator

# Build the debug APK, or build and install it on a connected phone
./gradlew assembleDebug
./gradlew installDebug

# x86_64 instead of arm64
./gradlew assembleDebug -Pabi=x86_64
```

The APK is written to `app/build/outputs/apk/debug/`. The arm64 debug build is its own app, **PRIYO CODEX Dev** (`ai.antidev`), so it installs next to the release one. Debug builds include the Ubuntu chroot's bridge; a release build adds it with `-Pchroot=true`. `./scripts/build_all_apks.sh` builds and copies the APK to `output/` (`--release`, `--x86_64` and `--chroot` choose the build). The project layout and more: [Build from source](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/developers/build-from-source/).

### Custom package ID and app name

To install a separate debug app called **My Coder**, run either command from the project root. No source edits are needed.

```bash
./gradlew :app:assembleDebug -PappId=io.mycoder -PappName="My Coder"
# Or copy the APK to output/ with the build script
./scripts/build_all_apks.sh --app-id io.mycoder --app-name "My Coder"
```

Both flags are optional. Choose a unique package ID of **exactly 10 ASCII characters**, including dots, so PRIYO CODEX can rewrite Termux paths in place. The display name can contain spaces. See the [custom build guide](docs/change-package-name-and-icon.md) for defaults, GitHub Actions, icons and signing.


---

## Related projects

PRIYO CODEX comes in parts that link to each other:

| Project | What it is | Repository |
|---|---|---|
| **PRIYO CODEX** (Android app) | The coding agents, a Linux terminal, an editor and a browser on your phone. With **Connect to PC** it also uses the agents of a PC that runs PRIYO CODEX for VS Code. | [FRAF39/PRIYO_CODEX_BETA](https://github.com/FRAF39/PRIYO_CODEX_BETA) |
| **PRIYO CODEX for PC** | The same agents and chat on your computer: a VS Code extension, or lightweight in your browser without VS Code. Its **Connect phone** lets the app on your phone use them. | [FRAF39/PRIYO_CODEX_BETA_for_pc](https://github.com/FRAF39/PRIYO_CODEX_BETA_for_pc) · install: [VS Code Marketplace](https://marketplace.visualstudio.com/items?itemName=FRAF39.PRIYO-CODEX-vscode-extension), [Open VSX](https://open-vsx.org/extension/FRAF39/PRIYO-CODEX-vscode-extension) |
| **PRIYO CODEX Browser Bridge** (Chrome extension) | Lets agents in PRIYO CODEX for VS Code use your real Chrome. Not needed by the Android app, which has its own browser. | [FRAF39/PRIYO_CODEX_BETA-browser-extension](https://github.com/FRAF39/PRIYO_CODEX_BETA-browser-extension) · not in the Chrome Web Store yet: installed with *Load unpacked* from PRIYO CODEX for VS Code |
| **PRIYO CODEX Languages** | The app's translations, made by the people who use it and downloaded from **Settings → Language → Get more languages** (the app ships only English). Also the step-by-step guide to adding or improving a language, the file format and the check every translation passes. | [FRAF39/PRIYO_CODEX_BETA_languages](https://github.com/FRAF39/PRIYO_CODEX_BETA_languages) |
| **PRIYO CODEX mini apps** | The official mini apps (Habits, Pocket Notes, Sky, Gallery, Focus, Dev Toolbox, Explorer, Showcase), installed from **Mini Apps → Get apps**. Also the guide to building and publishing your own: real app sources using every SDK feature, signed `.agapp` packages, the catalog format and the `agapp.mjs publish` tool. | [FRAF39/PRIYO_CODEX_BETA_mini_apps](https://github.com/FRAF39/PRIYO_CODEX_BETA_mini_apps) |

---

## Contributing

While [feature requests are paused](ISSUE_GUIDE.md#feature-requests-are-paused), please open issues only for bugs or very small changes to existing features. Include the exact PRIYO CODEX version in every issue. Before you write code, read [CONTRIBUTING.md](CONTRIBUTING.md). Every PR must target `main`, link one open issue and include your own real-device app test. **Translations** go to [PRIYO CODEX Languages](https://github.com/FRAF39/PRIYO_CODEX_BETA_languages): its README shows how to add or update a language, with or without git. For help, join the [Discord server](https://t.me/PRIYO_CODEX) or the [Telegram community](https://t.me/PRIYO_CODEX?s=cl&p=a&mlu=4&ilr=4).

**Docs and guides:** the user guide lives on the [website](https://github.com/FRAF39/PRIYO_CODEX_BETA/blob/main/docs/): how to install and set up PRIYO CODEX, every screen and setting, the agents, MCP, plugins, mini apps, how-to guides and troubleshooting. Its source is a separate repository, [FRAF39/PRIYO_CODEX_BETA_website](https://github.com/FRAF39/PRIYO_CODEX_BETA_website). The docs are new and need improvement: if you figured something out, found a page that's wrong or unclear, or want to add a guide or screenshots, please contribute there (every docs page has an **Edit this page on GitHub** link).

## Privacy

TelemetryDeck was removed in **2.0.8-beta.2**. Upcoming official Android beta and stable releases include [optional usage statistics](docs/telemetry/README.md). Debug builds offer a local preview. Alpha and differently signed releases omit the feature. Activity sharing starts off. Both choices give you the full app.

- **I agree** allows one successful check-in per active UTC day with a private, linkable device ID, app version and platform. Cloudflare processes the connection IP and estimates the country. Analytics excludes chats, code, files, commands and accounts.
- **No thanks** attempts one empty request for a monthly decline count without a device ID or app details. Cloudflare still handles the connection. Only closed months with 20 or more responses contribute to the [public totals](https://example.invalid).
- Open **Settings → Privacy & analytics** to stop sharing or delete the device record before uninstalling. Published aggregates and statistical summaries remain. Android 8+ may recognize the same device after a reinstall, but consent is requested again.

## Support PRIYO CODEX

PRIYO CODEX is free, open-source and ad-free. It runs on tea, late nights, help from kind [contributors](https://github.com/FRAF39/PRIYO_CODEX_BETA/graphs/contributors), and an alarming amount of electricity. Agents don't run on air — they run on electricity, and electricity (and momos) run on money.

If PRIYO CODEX has saved you some time, rescued you from a laptop-less emergency, or just made coding on your phone feel unfairly cool, you can help restore the maintainer's momo budget:

[![Buy Me a Momo](https://img.shields.io/badge/Buy%20Me%20a%20Momo-%F0%9F%A5%9F%20github.com/FRAF39/PRIYO_CODEX_BETA%2Fpskcodx-FF6B8A?style=for-the-badge)](https://github.com/FRAF39/PRIYO_CODEX_BETA)

**Broke too?** Totally fair. Starring the repo, telling a friend about PRIYO CODEX, or reporting a bug helps just as much — no momos were harmed in this decision.

### GitHub star history

<a href="https://www.star-history.com/#FRAF39/PRIYO_CODEX_BETA&amp;Date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=FRAF39/PRIYO_CODEX_BETA&amp;type=Date&amp;theme=dark">
    <img src="https://api.star-history.com/svg?repos=FRAF39/PRIYO_CODEX_BETA&amp;type=Date" alt="PRIYO CODEX’s GitHub stars over time" width="100%">
  </picture>
</a>

### GitHub downloads

[![Total GitHub release downloads over time and APK downloads for recent stable and preview releases](https://raw.githubusercontent.com/FRAF39/PRIYO_CODEX_BETA/download-stats/downloads.svg)](https://github.com/FRAF39/PRIYO_CODEX_BETA/releases)

The total includes all release files. The bars show the five newest stable releases and the five newest previews (alpha and beta), newest first. Each section has its own scale. APK counts include all builds, updates and repeat downloads.

## Disclaimer

PRIYO CODEX is an independent project. It is not affiliated with, endorsed by or sponsored by Google, Anthropic, OpenAI, OpenCode, DeepSeek or any other AI provider. Antigravity, Claude, Claude Code, Codex, DeepSeek and other product names are trademarks of their owners and are used here only to say which tools the app works with.

PRIYO CODEX does not include these tools. You install each one from its official source and sign in with that tool's own login, and the app gives you an interface on top of it. Your use of each tool and account is covered by that provider's own terms, the same as when you use the tool from a terminal.

PRIYO CODEX is free software, provided as is, without warranty, as described in the [license](LICENSE).

## License

Copyright (C) 2026 Santosh Kurmi. Licensed under the [GNU General Public License v3.0](LICENSE) or any later version.
