package io.solidping.agent

// What the agent's checks may reach (SP_AGENT_ALLOWED_NETWORKS, solidping PR 1884), kept free of
// Android classes so that JVM unit tests cover it (app/src/test). The agent refuses to start on an
// invalid entry, so nothing invalid may come out of here.

/** An IPv4 or IPv6 network. [address] has no bit set after [bits]: the agent refuses host bits. */
class IpNetwork private constructor(private val address: List<Int>, val bits: Int) {
    val isIpv4: Boolean get() = address.size == IPV4_BYTES

    /** One address rather than a network. */
    val isSingleAddress: Boolean get() = bits == address.size * 8

    fun contains(other: IpNetwork): Boolean =
        address.size == other.address.size && bits <= other.bits && masked(other.address, bits) == address

    /** The CIDR form the agent reads: 192.168.1.0/24, fd00:1::/64. */
    override fun toString(): String = "${if (isIpv4) address.joinToString(".") else ipv6Text(address)}/$bits"

    /** What the screen shows: a single address goes without its /32 or /128. */
    val label: String get() = if (isSingleAddress) toString().substringBefore('/') else toString()

    override fun equals(other: Any?) = other is IpNetwork && other.address == address && other.bits == bits

    override fun hashCode() = 31 * address.hashCode() + bits

    companion object {
        private const val IPV4_BYTES = 4
        private const val IPV6_BYTES = 16

        /** A decimal number without a leading zero, which the agent refuses. */
        private val NUMBER = Regex("0|[1-9][0-9]{0,2}")
        private val HEX_GROUP = Regex("[0-9a-f]{1,4}")

        /** What "private" means for the agent (egress.PrivateNetworks in solidping). */
        val PRIVATE_NETWORKS: List<IpNetwork> =
            listOf("10.0.0.0/8", "172.16.0.0/12", "192.168.0.0/16", "100.64.0.0/10", "fc00::/7").map { parse(it)!! }

        /**
         * An address or a network as people type it, or null. A lone address becomes a network of
         * one address and host bits are cleared (192.168.1.5/24 is 192.168.1.0/24): the agent
         * would refuse both. Never a DNS lookup, so it is safe on the main thread.
         */
        fun parse(typed: String): IpNetwork? {
            val text = typed.trim().lowercase()
            val address = text.substringBefore('/')
            val bytes = (if (':' in address) ipv6(address) else ipv4(address)) ?: return null
            // The agent wants the IPv4 network itself, not ::ffff:192.168.1.0/120.
            if (bytes.size == IPV6_BYTES && bytes.take(10).all { it == 0 } && bytes[10] == 0xff && bytes[11] == 0xff) return null
            val bits = if ('/' in text) {
                text.substringAfter('/').takeIf { NUMBER.matches(it) }?.toInt() ?: return null
            } else {
                bytes.size * 8
            }
            return of(bytes, bits)
        }

        fun of(address: ByteArray, bits: Int): IpNetwork? = of(address.map { it.toInt() and 0xff }, bits)

        private fun of(address: List<Int>, bits: Int): IpNetwork? =
            if (bits in 0..address.size * 8) IpNetwork(masked(address, bits), bits) else null

        private fun masked(address: List<Int>, bits: Int): List<Int> = address.mapIndexed { i, byte ->
            byte and (0xff shl (8 - (bits - i * 8).coerceIn(0, 8)) and 0xff)
        }

        private fun ipv4(text: String): List<Int>? {
            val parts = text.split('.')
            if (parts.size != IPV4_BYTES || parts.any { !NUMBER.matches(it) || it.toInt() > 255 }) return null
            return parts.map { it.toInt() }
        }

        private fun ipv6(text: String): List<Int>? {
            val halves = text.split("::")
            if (halves.size > 2) return null
            val head = groups(halves[0], last = halves.size == 1) ?: return null
            if (halves.size == 1) return head.takeIf { it.size == IPV6_BYTES }
            val tail = groups(halves[1], last = true) ?: return null
            val missing = IPV6_BYTES - head.size - tail.size
            // "::" stands for at least one group.
            return if (missing >= 2) head + List(missing) { 0 } + tail else null
        }

        /** The bytes of "fd00:1:2", whose [last] group may be a dotted IPv4 address. */
        private fun groups(text: String, last: Boolean): List<Int>? {
            if (text.isEmpty()) return emptyList()
            val parts = text.split(':')
            return parts.flatMapIndexed { i, part ->
                when {
                    HEX_GROUP.matches(part) -> part.toInt(16).let { listOf(it shr 8, it and 0xff) }
                    last && i == parts.lastIndex -> ipv4(part) ?: return null
                    else -> return null
                }
            }
        }

        /** The usual short form: the longest run of two or more zero groups becomes "::". */
        private fun ipv6Text(address: List<Int>): String {
            val groups = address.chunked(2) { (high, low) -> high shl 8 or low }
            var start = 0
            var length = 0
            for (i in groups.indices) {
                val run = groups.drop(i).takeWhile { it == 0 }.size
                if (run > length) {
                    start = i
                    length = run
                }
            }
            fun hex(part: List<Int>) = part.joinToString(":") { it.toString(16) }
            return if (length < 2) hex(groups) else hex(groups.take(start)) + "::" + hex(groups.drop(start + length))
        }
    }
}

/** What the user allows. With [everything], the rest is kept for the screen but not applied. */
data class AllowedNetworks(
    val everything: Boolean = false,
    val internet: Boolean = false,
    val privateNetworks: Boolean = false,
    val networks: List<IpNetwork> = emptyList(),
) {
    /** Nothing allowed: the agent has no such setting, it would read it as "not set". */
    val isEmpty: Boolean get() = !everything && !internet && !privateNetworks && networks.isEmpty()

    /** The value of SP_AGENT_ALLOWED_NETWORKS, or null when nothing is allowed. */
    val env: String?
        get() = when {
            everything -> ALL
            isEmpty -> null
            else -> parts(PUBLIC, PRIVATE) { it.toString() }.joinToString(",")
        }

    /** Adds [network] unless it is already in the list. */
    operator fun plus(network: IpNetwork): AllowedNetworks =
        if (network in networks) this else copy(networks = networks + network)

    operator fun minus(network: IpNetwork): AllowedNetworks = copy(networks = networks - network)

    /** Whether a local network is allowed already, so there is no point in offering it. */
    fun coversLocal(network: IpNetwork): Boolean = everything || networks.any { it.contains(network) } ||
        (privateNetworks && IpNetwork.PRIVATE_NETWORKS.any { it.contains(network) })

    /** One line for the settings screen: "Internet, 192.168.1.0/24". */
    fun summary(): String = when {
        everything -> "Everything"
        isEmpty -> "Nothing"
        internet && !privateNetworks && networks.isEmpty() -> "Internet only"
        else -> parts("Internet", "all private networks") { it.label }.joinToString(", ")
            .replaceFirstChar { it.uppercase() }
    }

    private fun parts(public: String, private: String, network: (IpNetwork) -> String): List<String> = buildList {
        if (internet) add(public)
        if (privateNetworks) add(private)
        networks.mapTo(this, network)
    }

    companion object {
        private const val ALL = "all"
        private const val PUBLIC = "public"
        private const val PRIVATE = "private"

        /** Reads a stored value back, or null when there is none or it is not valid. */
        fun fromEnv(value: String?): AllowedNetworks? {
            val entries = value.orEmpty().split(',').map { it.trim() }.filter { it.isNotEmpty() }
            if (entries.isEmpty()) return null
            if (entries == listOf(ALL)) return default(reachesEverything = true)
            return entries.fold(AllowedNetworks()) { allowed, entry ->
                when (entry) {
                    PUBLIC -> allowed.copy(internet = true)
                    PRIVATE -> allowed.copy(privateNetworks = true)
                    else -> allowed + (IpNetwork.parse(entry) ?: return null)
                }
            }
        }

        /**
         * What the agent does while nobody chose: the internet only, or everything (until
         * July 1, 2027) when it enrolled before SolidPing 0.79.
         */
        fun default(reachesEverything: Boolean) = AllowedNetworks(everything = reachesEverything, internet = true)
    }
}
