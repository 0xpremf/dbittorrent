package bencode

sealed interface Bencode

data class BInt(val value: Long) : Bencode
data class BString(val value: String) : Bencode
data class BList(val items: List<Bencode>) : Bencode
data class BDict(val entries: Map<String, Bencode>) : Bencode