package torrent

import bencode.BDict
import bencode.*
import bencode.BencodeParser
import java.io.File
import java.security.MessageDigest

fun main(args: Array<String> ) {
    val bytes = File(args[0]).readBytes()
    val parser = BencodeParser(bytes)
    val root = parser.parse() as BDict
    val info = root.entries["info"] as BDict
    println(info.entries.keys)
    println("Tracker: " + (root.entries["announce"] as? BString)?.asText())
    println("Name:    " + (info.entries["name"] as? BString)?.asText())
    val files = info.entries["files"] as? BList
    val total: Long? = files?.items?.sumOf { ((it as BDict).entries["length"] as BInt).value } ?: (info.entries["total"] as? BInt)?.value
    println("Size: $total  bytes")
    println("Pieces:  " + (info.entries["pieces"] as BString).bytes.size / 20)
    val hash = MessageDigest.getInstance("SHA-1").digest(parser.infoBytes())
    println("Info hash: " + hash.joinToString("") { "%02x".format(it) })

    val tracker = (root.entries["announce"] as BString).asText()
    println(announce(tracker, hash, total ?:0L))

    val reply = announce(tracker, hash, total ?:0L) as BDict
    val peers = parsePeers((reply.entries["peers"] as BString).bytes)
    println("Got ${peers.size} peers")
    peers.take(5).forEach { println(it) }
}
