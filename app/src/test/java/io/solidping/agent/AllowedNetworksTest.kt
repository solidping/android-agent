package io.solidping.agent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AllowedNetworksTest {
    private fun net(text: String) = IpNetwork.parse(text)!!

    @Test
    fun `what people type becomes what the agent accepts`() {
        val cases = mapOf(
            "192.168.1.0/24" to "192.168.1.0/24",
            " 192.168.1.5 " to "192.168.1.5/32",
            "192.168.1.5/24" to "192.168.1.0/24",
            "172.31.255.255/12" to "172.16.0.0/12",
            "10.1.2.3/0" to "0.0.0.0/0",
            "FD00:1::5/64" to "fd00:1::/64",
            "fd00::1" to "fd00::1/128",
            "::/0" to "::/0",
            "::1" to "::1/128",
            "2001:db8:0:0:1:0:0:1" to "2001:db8::1:0:0:1/128",
            "1:0:2:3:4:5:6:7" to "1:0:2:3:4:5:6:7/128",
            "1::2:3:4:5:6:7" to "1:0:2:3:4:5:6:7/128",
            "64:ff9b::192.0.2.1" to "64:ff9b::c000:201/128",
        )
        for ((typed, expected) in cases) assertEquals(typed, expected, IpNetwork.parse(typed)?.toString())
    }

    @Test
    fun `what is not an address or a network is refused`() {
        for (bad in listOf("", "/24", "acme.com", "192.168.1", "192.168.1.300", "192.168.01.1", "192.168.1.0/33",
            "192.168.1.0/", "192.168.1.0/024", "192.168.1.0/24/8", "192.168.1.0/-1", "192.168.1.*", "fd00:::1",
            "fd00::1::2", "fd00:1", "1:2:3:4:5:6:7:8:9", "1::2:3:4:5:6:7:8", "fd00::/129", "fe80::1%wlan0",
            "12345::", "1.2.3.4::", "::ffff:192.168.1.0/120", ":1:2:3:4:5:6:7", "public", "all")) {
            assertNull(bad, IpNetwork.parse(bad))
        }
    }

    @Test
    fun `a single address shows without its prefix length`() {
        assertEquals("192.168.1.5", net("192.168.1.5").label)
        assertEquals("fd00::1", net("fd00::1").label)
        assertEquals("192.168.1.0/24", net("192.168.1.0/24").label)
    }

    @Test
    fun `contains compares the network bits`() {
        assertTrue(net("192.168.0.0/16").contains(net("192.168.1.0/24")))
        assertTrue(net("192.168.1.0/24").contains(net("192.168.1.0/24")))
        assertTrue(net("172.16.0.0/12").contains(net("172.31.0.0/16")))
        assertFalse(net("172.16.0.0/12").contains(net("172.32.0.0/16")))
        assertFalse(net("192.168.1.0/24").contains(net("192.168.0.0/16")))
        assertFalse(net("0.0.0.0/0").contains(net("fd00::/64")))
    }

    @Test
    fun `the setting round-trips`() {
        for (value in listOf("all", "public", "private", "public,private", "public,192.168.1.0/24,fd00:1::/64", "10.0.2.2/32")) {
            assertEquals(value, AllowedNetworks.fromEnv(value)?.env)
        }
        for (none in listOf(null, "", " , ", "none", "public,all", "public,acme.com")) assertNull(none, AllowedNetworks.fromEnv(none))
    }

    @Test
    fun `everything wins over the rest, which comes back with it off`() {
        val allowed = AllowedNetworks(everything = true, internet = true, networks = listOf(net("192.168.1.0/24")))
        assertEquals("all", allowed.env)
        assertEquals("public,192.168.1.0/24", allowed.copy(everything = false).env)
    }

    @Test
    fun `nothing allowed is not a setting`() {
        assertTrue(AllowedNetworks().isEmpty)
        assertNull(AllowedNetworks().env)
        assertFalse(AllowedNetworks(everything = true).isEmpty)
    }

    @Test
    fun `the default follows the agent`() {
        assertEquals("public", AllowedNetworks.default(reachesEverything = false).env)
        assertEquals("all", AllowedNetworks.default(reachesEverything = true).env)
    }

    @Test
    fun `a network is added once and removed`() {
        val one = AllowedNetworks() + net("192.168.1.5/24") + net("192.168.1.0/24")
        assertEquals("192.168.1.0/24", one.env)
        assertTrue((one - net("192.168.1.0/24")).isEmpty)
    }

    @Test
    fun `the phone's network is offered only when it is not allowed yet`() {
        val wifi = net("192.168.1.0/24")
        assertFalse(AllowedNetworks(internet = true).coversLocal(wifi))
        assertTrue(AllowedNetworks(privateNetworks = true).coversLocal(wifi))
        assertTrue(AllowedNetworks(everything = true).coversLocal(wifi))
        assertTrue((AllowedNetworks() + net("192.168.0.0/16")).coversLocal(wifi))
        assertFalse((AllowedNetworks() + net("192.168.1.5")).coversLocal(wifi))
    }

    @Test
    fun `summary for the settings screen`() {
        assertEquals("Internet only", AllowedNetworks(internet = true).summary())
        assertEquals("Everything", AllowedNetworks(everything = true, internet = true).summary())
        assertEquals("All private networks", AllowedNetworks(privateNetworks = true).summary())
        assertEquals("Internet, all private networks", AllowedNetworks(internet = true, privateNetworks = true).summary())
        assertEquals("Internet, 192.168.1.5", (AllowedNetworks(internet = true) + net("192.168.1.5")).summary())
    }
}
