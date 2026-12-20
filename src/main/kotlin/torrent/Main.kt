package torrent

import bencode.BDict
import bencode.*
import bencode.BencodeParser
import java.io.File

fun main(args: Array<String> ) {
    val bytes = File(args[0]).readBytes()
    val root = BencodeParser(bytes).parse() as BDict
    val info = root.entries["info"] as BDict

    println(info.entries.keys)

    println("Tracker: " + (root.entries["announce"] as? BString)?.asText())
    println("Name:    " + (info.entries["name"] as? BString)?.asText())
    val files = info.entries["files"] as? BList
    val total: Long? = files?.items?.sumOf { ((it as BDict).entries["length"] as BInt).value } ?: (info.entries["total"] as? BInt)?.value
    println("Size: $total  bytes")
    println("Pieces:  " + (info.entries["pieces"] as BString).bytes.size / 20)
}
