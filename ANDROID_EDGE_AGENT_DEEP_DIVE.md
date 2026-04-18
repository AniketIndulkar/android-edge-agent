# What It Takes to Build an AI Agent That Lives Entirely on Your Phone

## Introduction

Most AI products today are cloud products wearing a mobile UI.

You tap a button on your phone, but the real system lives somewhere else: the model, the memory, the tool execution, the orchestration, and often the business logic too. The phone is just the front end.

This project, `android-edge-agent`, is interesting because it tries to reverse that default. Instead of asking, "How do we connect Android to AI?" it asks a more demanding question:

**What would it take to make Android itself the runtime for an AI agent?**

That sounds like a subtle shift, but it changes everything.

If the phone is the runtime, then the design target is no longer "chat with a remote model." The design target becomes:

- private by default
- usable without network access
- capable of acting on local context
- responsive under device constraints
- architected for on-device reasoning, memory, and tools

That is what this project is really about.

It is not just a chatbot app. It is a blueprint for a **local-first mobile agent**.

This post explains the project from that perspective: why it exists, what problem it is solving, what constraints shape the design, how the architecture responds to those constraints, what is implemented today, what is still scaffolded, and how the same methods can be reused in other edge AI systems.

Code appears in this article, but only where it helps explain an idea. The goal here is not to narrate the repository file by file. The goal is to explain the engineering approach behind the repository.

---

## The Core Idea

The core idea behind this project is simple:

**An AI agent does not have to live in the cloud to be useful.**

If you can put four things on-device, you can build something much more interesting than a thin chat client:

1. a local model runtime
2. a local memory layer
3. a local tool system
4. a UI that can stream and react in real time

That combination turns a phone from "a terminal for AI" into "a host for AI."

This matters because there are entire categories of products where cloud-first AI is a poor fit:

- privacy-sensitive assistants
- healthcare workflows
- field operations and inspection tools
- travel and offline environments
- enterprise tools inside restricted networks
- personal productivity apps that should not upload user context

The significance of this project is that it starts from those realities rather than treating them as edge cases.

---

## What This Project Is Building

At the product level, the app currently exposes three user-visible surfaces:

- a chat interface
- a settings screen for loading a local model and managing data
- a memory viewer for inspecting stored memories

But those screens are not the real story.

The real story is the execution model behind them:

1. The user asks a question.
2. The agent looks up relevant memory.
3. The agent builds a reasoning prompt with context and available tools.
4. The model begins producing output.
5. If the model decides it needs a tool, the app executes that tool locally.
6. The result of that tool becomes new context for the agent.
7. The final answer streams back into the chat UI.
8. The interaction is saved locally for future turns.

That is not "chat UI + LLM." That is an **agent loop**.

And once you have an agent loop on-device, the product possibilities expand quickly.

---

## Why Build This on Android at All?

There are three strategic reasons to build a system like this on Android.

### 1. The phone already has the user's most valuable context

An assistant becomes useful when it can operate on real context:

- files
- contacts
- notes
- local history
- personal preferences
- device state

Android already sits next to all of that. In a cloud-first architecture, you have to copy or synchronize that context outward before the assistant can use it. In an edge architecture, the device is already where the context lives.

### 2. The offline case is not a corner case

Connectivity is unreliable. Cost is variable. Access policies are strict. Some products simply cannot assume that every user interaction can go through a remote service.

If your AI system only works when the network, the server, the key management, and the quota system are all healthy, then you have not built a resilient assistant. You have built a dependent one.

### 3. Privacy is easier to preserve when the architecture is local-first

Privacy is often discussed as a legal or policy concern. But it is also an architectural concern.

If your system is built so that data must leave the device for the assistant to function, then privacy becomes a mitigation exercise.

If your system is built so that the assistant runs on-device, privacy becomes the default operating mode.

That is a major difference.

---

## The Real Challenge: Edge AI Is Mostly a Constraints Problem

The hardest part of building an edge agent is not "getting a model to answer questions." The hardest part is designing around the constraints of the environment.

This project reflects that reality very clearly.

To understand the design, it helps to name the constraints first.

### Constraint 1: Mobile hardware is limited

On-device AI is not happening inside a roomy server process with elastic memory and abundant compute. It is happening on a phone with:

- limited RAM
- limited storage
- thermal limits
- battery constraints
- ABI constraints
- device-to-device variability

That is why this project isolates inference concerns into a dedicated `:llm-engine` module and explicitly configures `arm64-v8a` support in the engine module. The architecture is saying: model execution is special, hardware-aware, and worth isolating.

### Constraint 2: The UI cannot freeze just because the model is thinking

A model can be slow. A mobile UI cannot feel slow.

That means the app has to treat:

- streaming
- partial progress
- tool execution
- persistence
- memory lookup

as background work that feeds state into a responsive UI, not as synchronous work that owns the UI thread.

This is why the app uses coroutine flows, progressive `AgentState` updates, and a view model boundary between the orchestrator and Compose.

### Constraint 3: Android permissions are real product constraints

On the web, "tool use" often means calling an API. On Android, "tool use" often means crossing a permission boundary.

If an agent is allowed to read contacts, search files, or query local state, that is no longer just an implementation detail. It is part of the product contract with the user.

This project acknowledges that by making local capabilities explicit tools rather than magical hidden behavior.

### Constraint 4: Memory has to be layered

A mobile assistant needs at least two kinds of memory:

- precise structured history
- semantic retrieval memory

This project already draws that line:

- Room stores conversation history
- the RAG abstraction is reserved for semantic memory

Even though the vector layer is still stubbed, the architecture is already correct. That matters more than it may seem, because mixing chat history and semantic memory into one fuzzy storage layer is how many early assistants become difficult to reason about.

### Constraint 5: The model runtime will probably change

In fast-moving AI stacks, the runtime you start with is rarely the runtime you end with.

This project protects itself against that reality by treating inference as an implementation detail behind repository and engine abstractions. That is one of the best design choices in the entire codebase.

---

## The Design Principles Behind the Project

Once you see the constraints, the architecture makes more sense.

This project follows a handful of very strong design principles.

## 1. Keep the agent brain pure

The most important logic in the app lives in the `:domain` module, which is intentionally a pure Kotlin JVM module.

That means the orchestrator, models, repository interfaces, use cases, and tool registry do not depend on Android framework APIs.

Why is that important?

Because the reasoning loop should be portable.

If the core agent logic depends on Activities, Context, Room APIs, or UI classes, then the assistant is trapped in one environment. If it depends only on domain contracts, then the assistant can be tested in isolation and reused elsewhere.

This is not just clean architecture ceremony. In an AI system, it has real value:

- the agent can be unit tested without Android
- runtime implementations can evolve independently
- the orchestration logic stays understandable

That is exactly what you want in a system whose complexity will increase over time.

## 2. Treat tools as capabilities, not helper functions

The project does not hide local features behind ad hoc service calls. It exposes them as tools with metadata.

That is a deeper idea than it might first appear.

When a capability becomes a tool, four things happen:

1. The model can discover it.
2. The system can reason about it explicitly.
3. Developers can add or remove capabilities cleanly.
4. Safety boundaries become easier to define.

This is the right way to let agents interact with the device.

Instead of writing "if the user says contacts, call this helper," the system says:

- here are the capabilities
- here are their names
- here is what they do
- here is how they accept input

That is closer to how serious agent systems should be built.

## 3. Separate orchestration from implementation

The orchestrator decides what should happen next.
The repositories and tools decide how it actually happens.

That split is everywhere in this codebase:

- the orchestrator asks for memory, not ObjectBox directly
- the orchestrator asks for generation, not MediaPipe directly
- the orchestrator dispatches tools, not ContactsContract directly

This matters because the higher-level logic stays stable even while low-level integrations are still being built out.

## 4. Design for streaming from the beginning

A lot of AI apps start by waiting for a full answer string and then painting it on screen. That is a poor fit for mobile agent UX.

This project assumes that model output is a stream and that the UI must stay informed throughout execution:

- thinking
- calling a tool
- receiving a tool result
- responding
- complete

That progression is encoded in `AgentState`, which is one of the most conceptually important types in the project.

The agent is not a black box. It is a state machine that the UI can react to.

## 5. Be honest about incomplete layers

The codebase does something that many AI repos fail to do: it clearly distinguishes implemented features from scaffolded ones.

The semantic memory path is present, but the actual ObjectBox HNSW integration is not yet wired.
The embedding engine has the correct abstraction, but returns placeholder vectors.
The inference engine wrapper is real in shape, but still depends on model setup and future runtime maturity.

That honesty is good engineering. It preserves clarity.

---

## How the System Actually Works

Now that the design principles are clear, we can look at the runtime flow.

The easiest way to understand the project is to follow a single user message through the system.

### Step 1: The user sends a prompt

The chat screen is intentionally thin. Its job is to collect input and hand it off to the view model.

That is the correct division of responsibility. In a system like this, the UI should not own orchestration.

### Step 2: The view model starts an agent run

The view model converts user intent into UI state and domain calls.

Its responsibilities are not "do AI." Its responsibilities are:

- append user-visible chat events
- track thinking and streaming state
- translate domain states into UI states

This is a subtle but important design choice. It means the view model is an adapter between the reactive UI and the agent state machine, not the place where reasoning logic gets embedded.

### Step 3: The orchestrator enters the ReAct loop

This is the heart of the system.

The orchestrator:

- embeds the user query
- asks the memory layer for relevant matches
- loads conversation history
- builds a prompt that contains available tools
- asks the model to reason
- decides whether the model is trying to answer directly or request a tool
- loops if tools are needed
- persists the final turn

This matters because it elevates the system from "Q&A with history" to "tool-using agent."

### Step 4: The model may call a tool

The agent prompt instructs the model to emit a tool request in a specific text format. If the model does that, the orchestrator parses the tool name and input and uses the tool registry to dispatch the request.

This turns Android-specific capabilities into reusable agent primitives.

In this project, the agent can already reason over local capabilities such as:

- reading a file
- querying the local conversation database
- looking up contacts
- searching semantic memory
- summarizing text with the model

Even in this early state, that is more powerful than a basic local chat app because the assistant can potentially act on device context rather than only talk about it.

### Step 5: Results return to the loop

If a tool is called, its result becomes new context for the next iteration of reasoning.

This is a defining feature of agent systems. A model alone predicts text. An agent system:

- takes action
- observes outcomes
- updates the reasoning context

That pattern is the same one you would use in a desktop assistant, enterprise workflow agent, or robotics control system. The difference here is that it is happening inside an Android app.

### Step 6: The final answer streams to the UI

Once the orchestrator has enough confidence that the model is producing a final answer rather than a tool request, it emits `Responding` states and the UI streams the answer in real time.

That is the right UX posture. On-device models can be slower than cloud ones. Streaming buys back perceived responsiveness.

### Step 7: Conversation and memory are persisted

The final answer is stored in the local conversation database, and the system is designed to push the assistant output into semantic memory as well.

This is the beginning of continuity.

Without local persistence, an on-device agent resets every turn.
With persistence, it starts to become an assistant.

---

## Why the Architecture Is Split into Modules

A lot of Android projects split modules simply because "clean architecture" sounds good. This project's module boundaries make sense for a more concrete reason: each module responds to a different class of change.

### `:app` changes when the product experience changes

If you redesign the chat, add screens, or change navigation, this module changes.

### `:domain` changes when the agent behavior changes

If you change the reasoning loop, tool selection logic, memory strategy, or use cases, this module changes.

### `:data` changes when the app integrates with new local data sources

If you add notes search, calendar access, offline document retrieval, or a new persistence strategy, this module changes.

### `:llm-engine` changes when the inference stack changes

If you move from one runtime to another, change quantization strategy, or swap embedding implementations, this module changes.

### `:benchmark` changes when you start optimizing latency and startup

That is where performance work belongs, not mixed into the app module.

This is a strong sign of mature thinking. The module boundaries are aligned with likely future change.

---

## Requirements and Practical Realities

One of the user's best critiques of the first draft was that it did not focus enough on requirements. That is exactly right, because this project only makes sense when you understand the non-negotiables.

### Runtime requirements

The repository and build files make several runtime expectations clear:

- Android app target
- minimum SDK 28
- Java 11 compatibility
- JDK 17 for builds
- NDK 27 and CMake 3.22.1 for native-related setup
- ARM64 support for the model engine path

Those are not incidental details. They tell you that this is not targeting "every Android device ever." It is targeting devices modern enough to realistically host local AI workloads.

### Model requirements

The project assumes the use of a MediaPipe-compatible Gemma `.bin` model file.

That introduces a practical requirement many AI blog posts skip over: model distribution is part of the product problem.

It is not enough to write inference code. You also need a story for:

- how the model gets onto the device
- where it is stored
- how the app discovers it
- what happens when the file is invalid
- how versioning and upgrades will work

The current project solves this in a pragmatic developer-friendly way: let the user supply the path through Settings.

That is not necessarily the final product UX, but it is a sane engineering move at this stage.

### Permission requirements

Because the agent can use local tools, permissions become part of the feature surface.

This project currently declares permissions for:

- reading external storage on older Android versions
- reading contacts

That is exactly how edge AI becomes real: not by adding more model tokens, but by negotiating real system boundaries.

### Performance requirements

For a local agent to feel good, it needs more than correctness:

- fast time to first visible feedback
- smooth UI under streaming load
- bounded local I/O
- graceful failure when a model is not loaded
- stable startup behavior

The presence of a benchmark module and `profileinstaller` suggests that performance is already being treated as a first-class concern, which is the right instinct.

---

## What Is Already Working, and Why That Matters

The project is not finished, but that does not make it merely aspirational.

Several foundational layers are already real and important:

- the app launches and presents a coherent multi-screen UX
- the dependency graph is properly wired with Hilt
- the orchestrator is real and testable
- the tool system is real and extensible
- conversation persistence is real
- the local model integration path is real in structure
- CI, release, and benchmark scaffolding exist

This matters because the hard part of complex systems is often not the final integration step. The hard part is choosing the right abstractions early enough that the final integration does not require a rewrite.

This project already has those abstractions.

That is why it is worth taking seriously even with stubbed layers still present.

---

## What Is Not Finished Yet

A good technical blog post should not oversell.

Here is the honest state of the project:

### Semantic memory is architected but not complete

The project has:

- a `RagRepository` abstraction
- a memory model
- a search tool
- a memory viewer

But the actual vector retrieval backend is still a placeholder.

### Embeddings are not yet real embeddings

The embedding engine currently returns a zero vector. The abstraction is correct; the implementation is intentionally incomplete.

### Inference is still in a bring-your-own-model phase

The model engine wrapper exists, but the app still depends on the user loading a compatible model file and on the runtime being fully exercised on supported hardware.

### Benchmarking is prepared, not yet comprehensive

The benchmark module can measure startup patterns, but the most interesting local-AI metrics still need to be added:

- time to first token
- tokens per second
- memory pressure
- thermal behavior
- UI jank under streaming

None of those gaps invalidate the architecture. They just define the next phase of work.

---

## What This Project Signifies

To me, the most interesting thing about this repository is not a single class or screen. It is what the project says about the direction of AI software.

It says:

- assistants do not have to be cloud-native
- tool use on mobile is viable
- local persistence and local reasoning belong together
- Android is not just a client for AI systems; it can be the host

That is a meaningful shift.

In the first wave of AI apps, software wrapped remote models.
In the next wave, some of the most valuable products will likely be systems that decide very carefully what stays local, what goes remote, and what should never leave the device at all.

This project lives in that transition.

---

## How the Same Approach Can Be Reused Elsewhere

The strongest software projects usually teach a method, not just an implementation.

This repository teaches several methods worth borrowing.

### Pattern 1: Pure orchestration core, platform-specific edges

If you are building:

- a desktop assistant
- an enterprise copilots app
- an offline-first note assistant
- a wearable companion

keep the reasoning core free from platform dependencies and push platform details to the edges.

### Pattern 2: Capabilities as explicit tools

If an assistant can do something meaningful in the environment, do not bury it inside app logic. Promote it to a declared capability with:

- a name
- a description
- an input contract
- bounded execution behavior

That makes the system easier to reason about and extend.

### Pattern 3: Split precise history from semantic memory

Do not confuse:

- what exactly happened
- what is semantically relevant now

Those are different retrieval problems and should usually be backed by different storage models.

### Pattern 4: Stream state, not just text

The UI should not only know the final answer. It should know where the system is in the process:

- thinking
- calling a tool
- receiving a result
- responding
- complete

That is especially important in constrained environments where latency cannot simply be hidden.

### Pattern 5: Scaffold the future cleanly

If a subsystem is not ready yet, do not fake it by entangling it into the wrong layer. Add the interface now, wire a stub, document the path forward, and protect the rest of the system from churn.

This project does that well.

---

## A Few Small Supporting Code Examples

The ideas above are the main story. The code is supporting evidence.

Here are three small examples that best capture the approach.

### 1. The agent loop is a flow of states, not a blocking call

```kotlin
sealed class AgentState {
    data object Idle : AgentState()
    data class Thinking(val step: String) : AgentState()
    data class CallingTool(val toolName: String, val input: String) : AgentState()
    data class ToolResultReceived(val toolName: String, val result: String, val isSuccess: Boolean) : AgentState()
    data class Responding(val token: String) : AgentState()
    data object Complete : AgentState()
    data class Error(val message: String) : AgentState()
}
```

This is a better mobile design than `suspend fun ask(prompt): String` because it models the process, not just the result.

### 2. Tools are explicit contracts

```kotlin
interface ToolDefinition {
    val meta: ToolDefinitionMeta
    suspend fun execute(input: String): ToolResult
}
```

This is what makes the assistant extensible.

### 3. Inference is hidden behind an engine boundary

```kotlin
fun init(modelPath: String, maxTokens: Int = 1024) {
    val options = LlmInferenceOptions.builder()
        .setModelPath(modelPath)
        .setMaxTokens(maxTokens)
        .build()

    llmInference = LlmInference.createFromOptions(context, options)
}
```

This is what makes the runtime swappable and keeps the rest of the app from depending on vendor-specific inference code.

---

## If You Want to Inspect the Implementation, Start Here

For readers who want to connect the concepts in this article back to the repository, these are the best starting points:

- `domain/src/main/kotlin/dev/novanest/edgeagent/domain/orchestrator/AgentOrchestrator.kt`
- `domain/src/main/kotlin/dev/novanest/edgeagent/domain/model/AgentState.kt`
- `domain/src/main/kotlin/dev/novanest/edgeagent/domain/tool/ToolDefinition.kt`
- `domain/src/main/kotlin/dev/novanest/edgeagent/domain/tool/ToolRegistry.kt`
- `app/src/main/kotlin/dev/novanest/android_edge_agent/viewmodel/AgentViewModel.kt`
- `app/src/main/kotlin/dev/novanest/android_edge_agent/di/DomainModule.kt`
- `data/src/main/kotlin/dev/novanest/edgeagent/data/repository/ConversationRepositoryImpl.kt`
- `data/src/main/kotlin/dev/novanest/edgeagent/data/repository/RagRepositoryImpl.kt`
- `data/src/main/kotlin/dev/novanest/edgeagent/data/tool/ReadFileTool.kt`
- `data/src/main/kotlin/dev/novanest/edgeagent/data/tool/QueryDatabaseTool.kt`
- `llm-engine/src/main/kotlin/dev/novanest/edgeagent/llmengine/GemmaInferenceEngine.kt`
- `gradle/libs.versions.toml`
- `app/build.gradle.kts`

Those files best represent the ideas behind the system.

---

## Conclusion

`android-edge-agent` matters because it is not asking how to stick AI into an Android app. It is asking how to make Android a legitimate home for agentic software.

That changes the design priorities:

- privacy over dependency
- locality over indirection
- capabilities over pure conversation
- orchestration over one-shot prompting
- architecture over demo code

The project is not fully complete yet. But it does not need to be fully complete to be valuable.

Its value is that it gets the big ideas right:

- the agent loop is isolated
- the tool system is explicit
- the runtime boundary is clean
- persistence is local
- future semantic memory has a real home

That is a strong foundation for anyone who wants to build the next generation of local-first AI applications.

And if there is one sentence that captures the project best, it is this:

**This repository is a blueprint for what happens when you stop treating the phone as a client of AI and start treating it as the place where AI runs.**
