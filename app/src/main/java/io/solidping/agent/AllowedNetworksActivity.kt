package io.solidping.agent

import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.button.MaterialButton
import io.solidping.agent.databinding.ActivityAllowedNetworksBinding
import io.solidping.agent.databinding.ItemNetworkBinding

/** What the checks may reach (SP_AGENT_ALLOWED_NETWORKS), behind the settings. */
class AllowedNetworksActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAllowedNetworksBinding
    private lateinit var config: AgentConfig
    private lateinit var allowed: AllowedNetworks

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAllowedNetworksBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.toolbar.setNavigationOnClickListener { finish() }
        config = AgentConfig(this)
        allowed = savedInstanceState?.let(::restore) ?: config.effectiveNetworks

        // The rows show the state, they do not hold it: a click changes `allowed`, then renders.
        binding.everything.setOnClickListener { update(allowed.copy(everything = binding.everything.isChecked)) }
        binding.internet.setOnClickListener { update(allowed.copy(internet = binding.internet.isChecked)) }
        binding.privateNetworks.setOnClickListener {
            update(allowed.copy(privateNetworks = binding.privateNetworks.isChecked))
        }
        binding.add.setOnClickListener { addTyped() }
        binding.network.setOnEditorActionListener { _, action, _ ->
            // Not handled once added: the keyboard then closes, which uncovers Save.
            action == EditorInfo.IME_ACTION_DONE && !addTyped()
        }
        binding.network.doAfterTextChanged { binding.networkLayout.error = null }
        binding.legacyNote.isVisible = config.allowedNetworks == null && config.reachesEverythingByDefault
        binding.save.setOnClickListener { save() }
    }

    override fun onResume() {
        super.onResume()
        render() // The phone may have joined another network meanwhile.
    }

    // Not the views' own state: they are rendered from `allowed`.
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(STATE_EVERYTHING, allowed.everything)
        outState.putString(STATE_LIST, allowed.copy(everything = false).env)
    }

    private fun restore(state: Bundle): AllowedNetworks =
        (AllowedNetworks.fromEnv(state.getString(STATE_LIST)) ?: AllowedNetworks())
            .copy(everything = state.getBoolean(STATE_EVERYTHING))

    private fun update(next: AllowedNetworks) {
        allowed = next
        render()
    }

    private fun render() {
        binding.everything.isChecked = allowed.everything
        binding.internet.isChecked = allowed.internet
        binding.privateNetworks.isChecked = allowed.privateNetworks
        binding.choices.isVisible = !allowed.everything
        binding.internetOffNote.isVisible = !allowed.internet

        binding.networks.removeAllViews()
        for (network in allowed.networks) {
            val row = ItemNetworkBinding.inflate(layoutInflater, binding.networks, true)
            row.name.text = network.label
            row.remove.contentDescription = getString(R.string.networks_remove, network.label)
            row.remove.setOnClickListener { update(allowed - network) }
        }

        binding.suggestions.removeAllViews()
        for ((network, label) in connectedNetworks()) {
            if (allowed.coversLocal(network)) continue
            val button = layoutInflater.inflate(R.layout.item_network_suggestion, binding.suggestions, false) as MaterialButton
            button.text = getString(label, network.label)
            button.setOnClickListener { update(allowed + network) }
            binding.suggestions.addView(button)
        }

        binding.error.visibility = View.GONE
        binding.value.text = allowed.env?.let { getString(R.string.networks_value, it) }.orEmpty()
    }

    /** The private networks this phone is on, over Wi-Fi or Ethernet. */
    @Suppress("DEPRECATION") // allNetworks: a snapshot is all this screen needs.
    private fun connectedNetworks(): Map<IpNetwork, Int> {
        val manager = getSystemService(ConnectivityManager::class.java) ?: return emptyMap()
        val found = linkedMapOf<IpNetwork, Int>()
        for (network in manager.allNetworks) {
            val capabilities = manager.getNetworkCapabilities(network) ?: continue
            // A VPN also reports the transport it runs over.
            if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) continue
            val label = when {
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> R.string.networks_add_wifi
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> R.string.networks_add_ethernet
                else -> continue
            }
            for (link in manager.getLinkProperties(network)?.linkAddresses.orEmpty()) {
                val local = IpNetwork.of(link.address.address, link.prefixLength) ?: continue
                if (IpNetwork.PRIVATE_NETWORKS.any { it.contains(local) }) found[local] = label
            }
        }
        return found
    }

    /** Adds what is typed. False when it is not an address or a network. */
    private fun addTyped(): Boolean {
        val typed = binding.network.text.toString().trim()
        if (typed.isEmpty()) return true
        val network = IpNetwork.parse(typed)
        if (network == null) {
            binding.networkLayout.error = getString(R.string.networks_invalid, typed)
            binding.network.requestFocus()
            return false
        }
        binding.network.text = null
        update(allowed + network)
        return true
    }

    private fun save() {
        // Typed but not added: the user means it.
        if (!allowed.everything && !addTyped()) return
        val value = allowed.env
        if (value == null) {
            binding.error.visibility = View.VISIBLE
            return
        }
        val changed = value != config.allowedNetworks
        config.allowedNetworks = value
        val running = AgentState.phase != AgentState.Phase.STOPPED
        if (changed) AgentService.restart(this)
        val message = if (changed && running) R.string.settings_saved_restart else R.string.settings_saved
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        finish()
    }

    private companion object {
        const val STATE_EVERYTHING = "everything"
        const val STATE_LIST = "list"
    }
}
