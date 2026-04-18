package dev.novanest.edgeagent.domain

import dev.novanest.edgeagent.domain.model.ToolDefinitionMeta
import dev.novanest.edgeagent.domain.model.ToolResult
import dev.novanest.edgeagent.domain.tool.ToolDefinition
import dev.novanest.edgeagent.domain.tool.ToolRegistry
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ToolRegistryTest {

    private lateinit var registry: ToolRegistry

    @Before
    fun setUp() {
        registry = ToolRegistry()
    }

    @Test
    fun `dispatch known tool returns Success`() = runTest {
        registry.register(echoTool("echo_tool"))
        val result = registry.dispatch("echo_tool", "hello")
        assertTrue(result is ToolResult.Success)
        assertEquals("echo:hello", (result as ToolResult.Success).content)
    }

    @Test
    fun `dispatch unknown tool returns Failure`() = runTest {
        val result = registry.dispatch("does_not_exist", "{}")
        assertTrue(result is ToolResult.Failure)
        assertTrue((result as ToolResult.Failure).error.contains("Unknown tool"))
    }

    @Test
    fun `getAll returns all registered tools`() {
        registry.register(echoTool("tool_a"))
        registry.register(echoTool("tool_b"))
        val all = registry.getAll()
        assertEquals(2, all.size)
        assertTrue(all.any { it.name == "tool_a" })
        assertTrue(all.any { it.name == "tool_b" })
    }

    @Test
    fun `dispatch wraps thrown exception in Failure`() = runTest {
        val throwingTool = object : ToolDefinition {
            override val meta = ToolDefinitionMeta("boom", "blows up", emptyList())
            override suspend fun execute(input: String): ToolResult = throw RuntimeException("kaboom")
        }
        registry.register(throwingTool)
        val result = registry.dispatch("boom", "{}")
        assertTrue(result is ToolResult.Failure)
        assertTrue((result as ToolResult.Failure).error.contains("kaboom"))
    }

    @Test
    fun `unregister removes tool`() = runTest {
        registry.register(echoTool("removable"))
        registry.unregister("removable")
        val result = registry.dispatch("removable", "{}")
        assertTrue(result is ToolResult.Failure)
    }

    private fun echoTool(name: String) = object : ToolDefinition {
        override val meta = ToolDefinitionMeta(name, "echoes input", emptyList())
        override suspend fun execute(input: String) = ToolResult.Success("echo:$input")
    }
}
