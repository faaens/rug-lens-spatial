package com.fogvale.ruglensspatial.content

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fogvale.ruglensspatial.risk.Target
import com.fogvale.ruglensspatial.risk.TargetKind
import com.fogvale.ruglensspatial.risk.TargetParser
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.TextField

// Sample inputs so the check can be tried in the emulator without typing a 44-character address.
private val samples = listOf(
    "Jupiter link" to "https://jup.ag/swap/SOL-JUPyiwrYJFskUPiHa7hkeR8VUtAeFoSYbKedZNsDvCN",
    "GeckoTerminal link" to "https://www.geckoterminal.com/solana/tokens/JUPyiwrYJFskUPiHa7hkeR8VUtAeFoSYbKedZNsDvCN",
    "Bare address" to "EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v",
    "Not an address" to "hello world",
)

/** Paste a token link or address, check it, and see what Rug Lens would analyse. */
@Composable
fun HomePage() {
    var input by remember { mutableStateOf("") }
    var checked by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<Target?>(null) }

    fun check(raw: String) {
        input = raw
        result = TargetParser.parse(raw)
        checked = true
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Rug Lens", style = PicoTheme.typography.titleLarge)
        Text(
            "Paste a Solana token link or address to see what will be checked.",
            style = PicoTheme.typography.bodyMedium,
            color = PicoTheme.colorScheme.labelSecondary,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TextField(
                value = input,
                onValueChange = { input = it; checked = false },
                modifier = Modifier.weight(1f),
                placeholder = { Text("pump.fun, DEX Screener, Birdeye link or address") },
            )
            Button(onClick = { check(input) }, size = ButtonDefaults.Regular) { Text("Check") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Try:", color = PicoTheme.colorScheme.labelSecondary)
            samples.forEach { (label, link) ->
                Button(onClick = { check(link) }, size = ButtonDefaults.Small) { Text(label) }
            }
        }
        if (checked) ResultCard(result)
    }
}

@Composable
private fun ResultCard(target: Target?) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (target == null) {
            Text("No Solana address found in that text.", style = PicoTheme.typography.titleMedium)
            return@Column
        }
        Text(kindLabel(target.kind), style = PicoTheme.typography.titleMedium)
        Text(target.address, style = PicoTheme.typography.bodyMedium)
        Text(
            "Explorer: https://solscan.io/" + (if (target.kind == TargetKind.POOL) "account/" else "token/") + target.address,
            style = PicoTheme.typography.bodyMedium,
            color = PicoTheme.colorScheme.labelSecondary,
        )
    }
}

private fun kindLabel(kind: TargetKind) = when (kind) {
    TargetKind.MINT -> "Token mint"
    TargetKind.POOL -> "Liquidity pool (token resolved on check)"
    TargetKind.UNKNOWN -> "Address (type resolved on check)"
}
