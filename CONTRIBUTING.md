# Contributing to Android Edge Agent

## How to add a new tool

Tools let the agent interact with the device or process data. Adding one takes four steps:

### 1. Create the tool class in `:data`

```kotlin
// data/src/main/kotlin/dev/novanest/edgeagent/data/tool/MyTool.kt
class MyTool @Inject constructor(/* dependencies */) : ToolDefinition {
    override val meta = ToolDefinitionMeta(
        name = "my_tool",
        description = "What this tool does and when to call it.",
        parameters = listOf(
            ToolParameter(name = "query", description = "...", type = "string"),
        ),
    )

    override suspend fun execute(input: String): ToolResult {
        // Parse input, do work, return ToolResult.Success(...) or ToolResult.Failure(...)
    }
}
```

Rules:
- Input is always a JSON string — parse it with regex or a JSON library.
- Do IO on `Dispatchers.IO` via `withContext(Dispatchers.IO) { ... }`.
- Catch all exceptions and return `ToolResult.Failure(...)` — never let exceptions bubble up.
- Limit result size to avoid overflowing the LLM context window (~8 KB).

### 2. Register the tool in `DomainModule`

```kotlin
// app/.../di/DomainModule.kt
@Provides
@Singleton
fun provideToolRegistry(
    // add your tool to the constructor parameter list
    myTool: MyTool,
    ...
): ToolRegistry = ToolRegistry().apply {
    register(myTool)
    ...
}
```

### 3. Write a unit test

```kotlin
class MyToolTest {
    @Test
    fun `execute returns Success for valid input`() = runTest {
        val tool = MyTool(/* fake dependencies */)
        val result = tool.execute("""{"query": "test"}""")
        assertTrue(result is ToolResult.Success)
    }
}
```

### 4. Update the tool description if needed

The agent selects tools based on the `description` field in `ToolDefinitionMeta`.
Write it in imperative form: "Search contacts by name and return phone numbers."
Be specific — a vague description leads to incorrect tool selection.

---

## Coding standards

- **Kotlin only** — no Java files.
- **No GlobalScope** — all coroutines must be launched from a `CoroutineScope` tied to a lifecycle (ViewModel, Hilt singleton, etc.).
- **Hilt for all DI** — no manual singleton construction.
- **`:domain` must stay pure JVM** — no Android imports. Run `./gradlew :domain:dependencies` to verify.
- **Strings in `strings.xml`** — no hardcoded user-visible strings.
- **Material 3** — use `MaterialTheme.colorScheme` for all colours. No hardcoded colour values.
- **Detekt** — `./gradlew detekt` must pass before merging.
- **Tests** — every tool must have at least one unit test covering the happy path.

## Module dependency rules

```
:app  →  :domain  +  :data  +  :llm-engine
:data  →  :domain  +  :llm-engine
:llm-engine  →  (nothing in this project)
:domain  →  (no Android imports)
:benchmark  →  :app (test target)
```

Never introduce a cycle. Use `./gradlew dependencies` to inspect the graph.
