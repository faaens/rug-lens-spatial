package com.fogvale.ruglensspatial.risk

/** What a pasted address points at. Pool addresses are resolved to a token mint later. */
enum class TargetKind { MINT, POOL, UNKNOWN }

data class Target(val address: String, val kind: TargetKind)

/**
 * Pulls a Solana address out of whatever the user pastes: a bare address, a `solana:` pay link,
 * or a link to pump.fun, GeckoTerminal, DEX Screener, Birdeye, Jupiter or Solscan.
 * Ported from Rug Lens `lib/risk.ts` (`extractTarget`). Pure: no network.
 */
object TargetParser {
    private const val B58 = "[1-9A-HJ-NP-Za-km-z]{32,44}"

    // Known link shapes. Referral and query parameters are ignored.
    private val links: List<Pair<Regex, TargetKind>> = listOf(
        Regex("pump\\.fun/(?:coin/)?($B58)") to TargetKind.MINT,
        Regex("geckoterminal\\.com/solana/tokens/($B58)") to TargetKind.MINT,
        Regex("geckoterminal\\.com/solana/pools/($B58)") to TargetKind.POOL,
        Regex("dexscreener\\.com/solana/($B58)") to TargetKind.POOL,
        Regex("birdeye\\.so/(?:solana/)?token/($B58)") to TargetKind.MINT,
        Regex("solscan\\.io/token/($B58)") to TargetKind.MINT,
        Regex("jup\\.ag/(?:swap/)?[A-Za-z0-9]+-($B58)") to TargetKind.MINT,
        Regex("jup\\.ag/tokens/($B58)") to TargetKind.MINT,
        // Swap links that name the tokens in the query: the token being bought is the one to check.
        Regex("jup\\.ag/[^#]*[?&]buy=($B58)") to TargetKind.MINT,
        Regex("[?&]spl-token=($B58)") to TargetKind.MINT,
    )
    private val address = Regex(B58)
    private val bare = Regex("^$B58$")
    private val linkStart = Regex("^(https?://|solana:)", RegexOption.IGNORE_CASE)

    fun parse(raw: String?): Target? {
        val s = raw.orEmpty().trim()
        for ((re, kind) in links) {
            re.find(s)?.let { return Target(it.groupValues[1], kind) }
        }
        if (linkStart.containsMatchIn(s)) {
            // Unknown link or a pay link without spl-token: take the last address in the path, never a query parameter.
            val path = s.split('?', '#').first()
            return address.findAll(path).lastOrNull()?.let { Target(it.value, TargetKind.UNKNOWN) }
        }
        return if (bare.matches(s)) Target(s, TargetKind.UNKNOWN) else null
    }
}
