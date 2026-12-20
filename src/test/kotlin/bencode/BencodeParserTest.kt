package bencode

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class BencodeParserTest {

    @Test
    fun parseInt(){
        assertEquals(BInt(42), BencodeParser("i42e").parse())
    }

    @Test
    fun parsesString() {
        assertEquals(BString("spam"), BencodeParser("4:spam").parse())
    }

    @Test
    fun parsesNestedList() {
        val expected = BList(listOf(BList(listOf(BInt(1)))))
        assertEquals(expected, BencodeParser("lli1eee").parse())
    }

    @Test
    fun parsesDict() {
        assertEquals(BDict(mapOf("age" to BInt(20))), BencodeParser("d3:agei20ee").parse())
    }

    @Test
    fun rejectsTruncatedInput() {
        assertFailsWith<IllegalArgumentException> { BencodeParser("li42e").parse() }
    }

    @Test
    fun parsesBinaryString() {
        val raw = byteArrayOf(0, -1, 10, 127)
        val input = "4:".toByteArray() + raw
        assertEquals(BString(raw), BencodeParser(input).parse())
    }
}