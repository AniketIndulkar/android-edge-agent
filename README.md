# Android Edge Agent

![CI](https://github.com/your-org/android-edge-agent/actions/workflows/ci.yml/badge.svg)
![Kotlin](https://img.shields.io/badge/Kotlin-2.1.x-purple)
![Min SDK](https://img.shields.io/badge/Min%20SDK-28-green)
![License](https://img.shields.io/badge/license-MIT-blue)

A fully **offline** Android AI agent. Speak to an on-device LLM that can reason, call tools, and maintain semantic memory — zero cloud calls, zero API keys.

---

## Architecture

```
┌─────────────────────────────────────────────────────────┐
│  :app  (Compose UI · Hilt entry point · NavHost)        │
│  ┌──────────────┐  ┌───────────────┐  ┌──────────────┐ │
│  │  ChatScreen  │  │ MemoryViewer  │  │   Settings   │ │
│  └──────┬───────┘  └───────┬───────┘  └──────┬───────┘ │
│         └──────────────────┼──────────────────┘         │
│                    AgentViewModel                        │
└───────────────────────┬─────────────────────────────────┘
                        │
┌───────────────────────▼─────────────────────────────────┐
│  :domain  (pure Kotlin JVM — no Android imports)        │
│  AgentOrchestrator (ReAct loop)                         │
│  ToolRegistry · LlmRepository · RagRepository           │
│  SendMessageUseCase · SearchMemoryUseCase               │
└──────┬───────────────────────────────────────────────────┘
       │                              │
┌──────▼──────────────┐   ┌──────────▼──────────────────┐
│  :data              │   │  :llm-engine                 │
│  Room (conversation)│   │  GemmaInferenceEngine (stub) │
│  ObjectBox (vectors)│   │  EmbeddingEngine (stub)      │
│  5 tool impls       │   │  JNI bridge (stub)           │
└─────────────────────┘   └─────────────────────────────┘
```

### Module dependency rules
- `:app` → `:domain` + `:data` + `:llm-engine`
- `:data` → `:domain` + `:llm-engine`
- `:llm-engine` → (nothing in this project)
- `:domain` → zero Android imports (enforced by `kotlin("jvm")`)
- `:benchmark` → `:app` (macrobenchmark target)

---

## Tech stack

| Layer | Technology |
|---|---|
| UI | Jetpack Compose + Material 3 |
| DI | Hilt (KSP) |
| Navigation | Navigation Compose |
| LLM inference | LiteRT-LM (stub → Gemma) |
| Embeddings | MediaPipe TextEmbedder (stub) |
| Vector store | ObjectBox HNSW (stub) |
| Relational DB | Room 2.7 |
| Agent loop | ReAct (Reasoning + Acting) |
| Testing | JUnit 4 + MockK + Turbine |
| Benchmarking | Macrobenchmark |

---

## Setup

### Prerequisites
- Android Studio Ladybug or newer
- NDK 27 (installed via SDK Manager)
- CMake 3.22.1
- JDK 17

### Build

```bash
git clone https://github.com/your-org/android-edge-agent
cd android-edge-agent
./gradlew assembleDebug
```

The app compiles and runs with a **stub LLM** out of the box — no model file needed.

### Load a real Gemma model

1. Download a Gemma `.bin` model file compatible with LiteRT-LM.
2. Push it to the device: `adb push gemma2-2b.bin /sdcard/Download/`
3. Open the app → ⋮ → Settings → paste the path → **Load model**.

> See `GemmaInferenceEngine.kt` for the full integration checklist.

---

## Running tests

```bash
./gradlew test                # Unit tests (all modules)
./gradlew lint                # Android Lint
./gradlew detekt              # Static analysis
./gradlew assembleDebug       # Full debug build
```

---

## Adding a custom tool

See [CONTRIBUTING.md](CONTRIBUTING.md) — the full four-step guide with code examples.

---

## Project structure

```
android-edge-agent/
├── app/              # Compose UI, Hilt modules, NavGraph
├── domain/           # Pure Kotlin: models, repos, orchestrator, use cases
├── data/             # Room, ObjectBox stub, tool implementations
├── llm-engine/       # Gemma inference stub + JNI bridge
├── benchmark/        # Macrobenchmark (requires physical device)
└── .github/workflows/  # CI, release, benchmark pipelines
```

---

## Roadmap

- [ ] Wire LiteRT-LM for real Gemma inference
- [ ] Wire MediaPipe TextEmbedder for real embeddings
- [ ] Wire ObjectBox HNSW for persistent vector memory
- [ ] Add CalendarTool (read device calendar events)
- [ ] Add WebBrowserTool (offline local HTML parsing)
- [ ] Baseline Profile for startup optimisation
- [ ] Quantisation benchmark (INT4 vs INT8 vs FP16)
