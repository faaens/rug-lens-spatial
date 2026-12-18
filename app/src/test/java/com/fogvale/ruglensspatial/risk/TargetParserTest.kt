package com.fogvale.ruglensspatial.risk

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TargetParserTest {
    private val mint = "JUPyiwrYJFskUPiHa7hkeR8VUtAeFoSYbKedZNsDvCN"
    private val other = "9xQeWvG816bUx9EPjHmaT23yvVM2ZWbrrpZb9PusVFin"

    @Test
    fun readsBareAddressesPayLinksAndExplorerLinks() {
        assertEquals(Target(mint, TargetKind.UNKNOWN), TargetParser.parse("  $mint "))
        assertEquals(Target(mint, TargetKind.MINT), TargetParser.parse("solana:$other?amount=1&spl-token=$mint"))
        assertEquals(Target(mint, TargetKind.MINT), TargetParser.parse("https://pump.fun/coin/$mint"))
        assertEquals(Target(mint, TargetKind.MINT), TargetParser.parse("https://www.geckoterminal.com/solana/tokens/$mint"))
        assertEquals(Target(mint, TargetKind.MINT), TargetParser.parse("https://jup.ag/swap/SOL-$mint"))
    }

    @Test
    fun readsNewerJupiterAndBirdeyeLinkShapes() {
        val sol = "So11111111111111111111111111111111111111112"
        assertEquals(Target(mint, TargetKind.MINT), TargetParser.parse("https://jup.ag/swap?sell=$sol&buy=$mint"))
        assertEquals(Target(mint, TargetKind.MINT), TargetParser.parse("https://jup.ag/tokens/$mint"))
        assertEquals(Target(mint, TargetKind.MINT), TargetParser.parse("https://birdeye.so/solana/token/$mint"))
        assertEquals(Target(mint, TargetKind.MINT), TargetParser.parse("https://birdeye.so/token/$mint?chain=solana"))
    }

    @Test
    fun recognisesPoolLinks() {
        assertEquals(Target(other, TargetKind.POOL), TargetParser.parse("https://dexscreener.com/solana/$other"))
        assertEquals(Target(other, TargetKind.POOL), TargetParser.parse("https://www.geckoterminal.com/solana/pools/$other"))
    }

    @Test
    fun aReferralInTheQueryNeverWinsOverThePath() {
        assertEquals(Target(mint, TargetKind.MINT), TargetParser.parse("https://pump.fun/coin/$mint?ref=$other"))
        assertEquals(Target(mint, TargetKind.UNKNOWN), TargetParser.parse("https://example.com/t/$mint?ref=$other"))
    }

    @Test
    fun rejectsTextWithoutAnAddress() {
        assertNull(TargetParser.parse("hello world"))
        assertNull(TargetParser.parse(null))
        assertNull(TargetParser.parse("https://example.com/no-address"))
        assertNull(TargetParser.parse("prefix $mint"))
    }
}
