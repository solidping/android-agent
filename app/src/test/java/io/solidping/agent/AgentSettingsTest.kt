package io.solidping.agent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentSettingsTest {
    @Test
    fun `title carries both versions`() {
        assertEquals("SolidPing Agent v0.67.0 / Android v0.4.0", AgentSettings.title("0.67.0", "0.4.0"))
    }

    @Test
    fun `empty fields mean the defaults`() {
        assertEquals("https://solidping.io", AgentSettings.serverUrl("  "))
        assertEquals("https://acme.example", AgentSettings.serverUrl(" https://acme.example/ "))
        assertNull(AgentSettings.agentName(""))
        assertEquals("Office phone", AgentSettings.agentName(" Office phone "))
    }

    @Test
    fun `env values round-trip and unknown ones fall back`() {
        for (level in LogLevel.entries) assertEquals(level, LogLevel.fromEnv(level.env))
        assertEquals(LogLevel.INFO, LogLevel.fromEnv(null))
        assertEquals(LogLevel.INFO, LogLevel.fromEnv("verbose"))
        for (idle in MaxIdle.entries) assertEquals(idle, MaxIdle.fromEnv(idle.env))
        assertEquals(MaxIdle.DEFAULT, MaxIdle.fromEnv("7m"))
    }

    @Test
    fun `offline delay is five windows, at least five minutes`() {
        assertEquals(300, AgentSettings.offlineAfterSeconds(MaxIdle.DEFAULT))
        assertEquals(300, AgentSettings.offlineAfterSeconds(MaxIdle.ONE_MINUTE))
        assertEquals(1200, AgentSettings.offlineAfterSeconds(MaxIdle.FOUR_MINUTES))
        assertEquals(9000, AgentSettings.offlineAfterSeconds(MaxIdle.THIRTY_MINUTES))
        assertEquals("20 min", AgentSettings.formatSeconds(1200))
        assertEquals("2.5 min", AgentSettings.formatSeconds(150))
        assertEquals("45 s", AgentSettings.formatSeconds(45))
    }

    private fun change(
        enrolled: Boolean,
        server: String = S,
        name: String? = null,
        level: LogLevel = LogLevel.INFO,
        idle: MaxIdle = MaxIdle.DEFAULT,
        networks: String? = null,
    ) = AgentSettings.change(enrolled, S, null, LogLevel.INFO, MaxIdle.DEFAULT, null, server, name, level, idle, networks)

    @Test
    fun `nothing changed, nothing to restart`() {
        assertEquals(AgentSettings.Change(S, null, false), change(enrolled = true))
    }

    @Test
    fun `an enrolled agent keeps its server until reset`() {
        val c = change(enrolled = true, server = "https://acme.example")
        assertEquals(S, c.serverUrl)
        assertEquals("https://acme.example", c.pendingServerUrl)
        assertFalse(c.restart)
    }

    @Test
    fun `before enrollment the server applies at once`() {
        val c = change(enrolled = false, server = "https://acme.example")
        assertEquals("https://acme.example", c.serverUrl)
        assertNull(c.pendingServerUrl)
    }

    @Test
    fun `name, level, idle and network changes restart the agent`() {
        assertTrue(change(enrolled = true, name = "Office phone").restart)
        assertTrue(change(enrolled = true, level = LogLevel.DEBUG).restart)
        assertTrue(change(enrolled = true, idle = MaxIdle.FOUR_MINUTES).restart)
        assertTrue(change(enrolled = true, networks = "all").restart)
    }

    @Test
    fun `allowed networks are normalized for the agent`() {
        assertNull(AllowedNetworks.normalize(" , "))
        assertEquals("public,192.168.1.0/24", AllowedNetworks.normalize(" Public, 192.168.1.0/24 ,"))
    }

    @Test
    fun `allowed networks the agent accepts`() {
        for (ok in listOf("", "all", "public", "private", "public,private", "10.0.2.2/32", "0.0.0.0/0",
            "192.168.1.0/24 fd00:1::/64", "::/0", "fe80::1/128")) {
            assertNull(ok, AllowedNetworks.invalidEntry(ok))
        }
    }

    @Test
    fun `allowed networks the agent would refuse to start on`() {
        for (bad in listOf("none", "192.168.1.10", "192.168.1.10/24", "192.168.1.0/33", "192.168.1.0/",
            "192.168.01.0/24", "192.168.1.0/024", "256.0.0.0/8", "10.0.0/8", "fd00:1::1/64", "fd00::/129",
            "::ffff:10.0.0.0/104", "fd00:::/64", "acme.example/24")) {
            assertEquals(bad, AllowedNetworks.invalidEntry("public,$bad"))
        }
        assertEquals("all", AllowedNetworks.invalidEntry("public,all"))
    }

    private companion object {
        const val S = "https://solidping.io"
    }
}
