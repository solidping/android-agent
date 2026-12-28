package io.solidping.agent

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import io.solidping.agent.databinding.ActivitySettingsBinding

/** Server, agent name, allowed networks, log level and max idle delay: the agent's environment, behind the menu. */
class SettingsActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySettingsBinding
    private lateinit var config: AgentConfig
    private var level = LogLevel.DEFAULT
    private var idle = MaxIdle.DEFAULT

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.toolbar.setNavigationOnClickListener { finish() }
        config = AgentConfig(this)

        level = config.logLevel
        idle = config.maxIdle
        if (savedInstanceState == null) {
            binding.serverUrl.setText(config.pendingServerUrl ?: config.serverUrl)
            binding.agentName.setText(config.customAgentName.orEmpty())
            binding.allowedNetworks.setText(config.allowedNetworks.orEmpty())
        }
        val device = AgentConfig.defaultName()
        binding.agentNameLayout.placeholderText = device
        binding.agentNameLayout.helperText = getString(R.string.agent_name_hint, device)

        binding.logLevel.setSimpleItems(LogLevel.entries.map { it.label }.toTypedArray())
        binding.logLevel.setText(level.label, false)
        binding.logLevel.setOnItemClickListener { _, _, position, _ -> level = LogLevel.entries[position] }

        binding.maxIdle.setSimpleItems(MaxIdle.entries.map { it.label }.toTypedArray())
        binding.maxIdle.setText(idle.label, false)
        binding.maxIdle.setOnItemClickListener { _, _, position, _ ->
            idle = MaxIdle.entries[position]
            renderIdleHelp()
        }
        renderIdleHelp()

        val pending = config.pendingServerUrl
        binding.enrolledNote.text = when {
            !config.enrolled -> ""
            pending != null -> getString(R.string.enrolled_note, config.serverUrl) + " " +
                getString(R.string.pending_server_note, pending)
            else -> getString(R.string.enrolled_note, config.serverUrl)
        }
        binding.allowedNetworks.setOnClickListener {
            startActivity(Intent(this, AllowedNetworksActivity::class.java))
        }
        binding.save.setOnClickListener { save() }
    }

    override fun onResume() {
        super.onResume()
        // Chosen and saved on its own screen.
        binding.allowedNetworksSummary.text = config.effectiveNetworks.summary()
    }

    private fun renderIdleHelp() {
        val what = when (idle) {
            MaxIdle.DEFAULT -> getString(R.string.max_idle_default_hint)
            else -> getString(
                R.string.max_idle_fixed_hint,
                AgentSettings.formatSeconds(AgentSettings.offlineAfterSeconds(idle)),
            )
        }
        binding.maxIdleLayout.helperText = what + " " + getString(R.string.max_idle_suffix)
    }

    private fun save() {
        val typedNetworks = binding.allowedNetworks.text.toString()
        val invalid = AllowedNetworks.invalidEntry(typedNetworks)
        binding.allowedNetworksLayout.error = invalid?.let { getString(R.string.allowed_networks_invalid, it) }
        if (invalid != null) {
            binding.allowedNetworks.requestFocus()
            return
        }
        val networks = AllowedNetworks.normalize(typedNetworks)
        val change = AgentSettings.change(
            enrolled = config.enrolled,
            savedServer = config.serverUrl,
            savedName = config.customAgentName,
            savedLevel = config.logLevel,
            savedIdle = config.maxIdle,
            savedNetworks = config.allowedNetworks,
            server = AgentSettings.serverUrl(binding.serverUrl.text.toString()),
            name = AgentSettings.agentName(binding.agentName.text.toString()),
            level = level,
            idle = idle,
            networks = networks,
        )
        config.serverUrl = change.serverUrl
        config.pendingServerUrl = change.pendingServerUrl
        config.customAgentName = AgentSettings.agentName(binding.agentName.text.toString())
        config.logLevel = level
        config.maxIdle = idle
        config.allowedNetworks = networks

        val running = AgentState.phase != AgentState.Phase.STOPPED
        val message = when {
            change.pendingServerUrl != null -> R.string.settings_saved_pending
            change.restart && running -> R.string.settings_saved_restart
            else -> R.string.settings_saved
        }
        if (change.restart) AgentService.restart(this)
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        finish()
    }
}
