package bencode

sealed interface Bencode

data class BInt(val value: Long) : Bencode
data class BString(val bytes: ByteArray) : Bencode{
    constructor(text: String) : this(text.toByteArray(Charsets.UTF_8))

    fun asText() : String = String(bytes, Charsets.UTF_8)

    override fun equals(other: Any?): Boolean =
        other is BString && bytes.contentEquals(other.bytes)

    override fun hashCode(): Int = bytes.contentHashCode()

    override fun toString(): String = "BString(value=${asText()})"
}

data class BList(val items: List<Bencode>) : Bencode
data class BDict(val entries: Map<String, Bencode>) : Bencode