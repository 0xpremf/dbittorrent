package bencode

class BencodeParser(private val input: ByteArray) {
    constructor(text: String) : this(text.toByteArray(Charsets.UTF_8))

    private var pos = 0

    fun parse(): Bencode {
        val value = parseValue()
        require(pos == input.size) { "Trailing data at position $pos" }
        return value
    }

    private fun peek(): Char {
        require(pos < input.size) { "Unexpected end of input at position $pos" }
        return input[pos].toInt().toChar()
    }

    private fun indexOf(c: Char, from: Int): Int {
        for (i in from until input.size){
            if(input[i].toInt().toChar() == c) return i
        }
        return -1
    }

    private fun asciiText(from: Int, to: Int): String =
        String(input, from, to - from, Charsets.UTF_8)

    private fun parseValue(): Bencode = when (peek()) {
        'i' -> BInt(parseInt())
        'l' -> parseList()
        'd' -> parseDict()
        in '0'..'9' -> BString(parseBytes())
        else -> throw IllegalArgumentException("Unexpected '${peek()}' at position $pos")
    }

    private fun parseInt(): Long {
        pos++                                       // skip 'i'
        val end = indexOf('e', pos)
        require(end != -1) { "Unterminated integer at position $pos" }
        val value = asciiText(pos, end).toLong()
        pos = end + 1
        return value
    }

    private fun parseBytes(): ByteArray {
        val colon = indexOf(':', pos)
        require(colon != -1) { "Missing ':' in string at position $pos" }
        val length = asciiText(pos, colon).toInt()
        val start = colon + 1
        require(start + length <= input.size) { "String runs past end of input" }
        pos = start + length
        return input.copyOfRange(start, pos)
    }

    private fun parseList(): BList {
        pos++                                       // skip 'l'
        val items = mutableListOf<Bencode>()
        while (peek() != 'e') {
            items.add(parseValue())
        }
        pos++                                       // skip 'e'
        return BList(items)
    }

    private fun parseDict(): BDict {
        pos++                                       // skip 'd'
        val entries = linkedMapOf<String, Bencode>()
        while (peek() != 'e') {
            val key = String(parseBytes(), Charsets.UTF_8)
            entries[key] = parseValue()
        }
        pos++                                       // skip 'e'
        return BDict(entries)
    }
}