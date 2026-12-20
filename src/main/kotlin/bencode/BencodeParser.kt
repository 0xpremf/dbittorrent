package bencode

class BencodeParser(private val input: String) {
    private var pos = 0

    fun parse(): Bencode {
        val value = parseValue()
        require(pos == input.length) { "Trailing data at position $pos" }
        return value
    }

    private fun peek(): Char {
        require(pos < input.length) { "Unexpected end of input at position $pos" }
        return input[pos]
    }

    private fun parseValue(): Bencode = when (peek()) {
        'i' -> BInt(parseInt())
        'l' -> parseList()
        'd' -> parseDict()
        in '0'..'9' -> BString(parseString())
        else -> throw IllegalArgumentException("Unexpected '${input[pos]}' at position $pos")
    }

    private fun parseInt(): Long {
        pos++                                       // skip 'i'
        val end = input.indexOf('e', pos)
        require(end != -1) { "Unterminated integer at position $pos" }
        val value = input.substring(pos, end).toLong()
        pos = end + 1
        return value
    }

    private fun parseString(): String {
        val colon = input.indexOf(':', pos)
        require(colon != -1) { "Missing ':' in string at position $pos" }
        val length = input.substring(pos, colon).toInt()
        val start = colon + 1
        require(start + length <= input.length) { "String runs past end of input" }
        pos = start + length
        return input.substring(start, pos)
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
            val key = parseString()
            entries[key] = parseValue()
        }
        pos++                                       // skip 'e'
        return BDict(entries)
    }
}