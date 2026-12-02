package com.nospoilz.data.db

import com.nospoilz.model.Sensitivity
import com.nospoilz.model.WatchItemState
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

/**
 * Round-trip and edge-case tests for the Room TypeConverters that own the
 * JSON serialization boundary for list/enum columns.
 */
class ConvertersTest : FunSpec({

    val converters = Converters()

    test("empty list round-trips to empty list") {
        val encoded = converters.toStringList(emptyList())
        encoded shouldBe "[]"
        converters.fromStringList(encoded) shouldBe emptyList()
    }

    test("single element round-trips") {
        val list = listOf("Dune")
        converters.fromStringList(converters.toStringList(list)) shouldContainExactly list
    }

    test("multiple elements preserve order") {
        val list = listOf("Dune", "Breaking Bad", "The Last of Us")
        converters.fromStringList(converters.toStringList(list)) shouldContainExactly list
    }

    test("commas inside values survive the round trip") {
        // This is the exact class of corruption the old joinToString(",") caused.
        val list = listOf("Dune: Part Two", "Se7en, Director's Cut", "a,b,c")
        converters.fromStringList(converters.toStringList(list)) shouldContainExactly list
    }

    test("quotes and escaped characters survive the round trip") {
        val list = listOf("He said \"run\"", "back\\slash", "tab\tsep", "new\nline")
        converters.fromStringList(converters.toStringList(list)) shouldContainExactly list
    }

    test("unicode and non-latin scripts survive the round trip") {
        val list = listOf("अंतिम दृश्य", "ముగింపు", "終わり", "emojis 🎬🍿", "Ñoño")
        converters.fromStringList(converters.toStringList(list)) shouldContainExactly list
    }

    test("overlapping duplicates are preserved") {
        val list = listOf("ending", "ending explained", "ending", "the ending")
        converters.fromStringList(converters.toStringList(list)) shouldContainExactly list
    }

    test("null column decodes to empty list, not crash") {
        converters.fromStringList(null) shouldBe emptyList()
    }

    test("blank column decodes to empty list, not crash") {
        converters.fromStringList("") shouldBe emptyList()
        converters.fromStringList("   ") shouldBe emptyList()
    }

    test("legacy malformed (comma-joined) data degrades to empty list instead of crashing") {
        // Old rows written by the broken joinToString(",") encoder.
        converters.fromStringList("Dune,Breaking Bad") shouldBe emptyList()
    }

    test("sensitivity enum round-trips") {
        Sensitivity.entries.forEach { s ->
            converters.fromSensitivity(converters.toSensitivity(s)) shouldBe s
        }
    }

    test("sensitivity null/unknown falls back to Balanced") {
        converters.fromSensitivity(null) shouldBe Sensitivity.Balanced
        converters.fromSensitivity("NotARealValue") shouldBe Sensitivity.Balanced
    }

    test("watch item state enum round-trips") {
        WatchItemState.entries.forEach { s ->
            converters.fromWatchItemState(converters.toWatchItemState(s)) shouldBe s
        }
    }

    test("watch item state null/unknown falls back to Protecting") {
        converters.fromWatchItemState(null) shouldBe WatchItemState.Protecting
        converters.fromWatchItemState("NotARealValue") shouldBe WatchItemState.Protecting
    }
})