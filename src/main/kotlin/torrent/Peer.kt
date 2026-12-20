package torrent

data class Peer(val ip: String, val port: Int)

fun parsePeers(compact: ByteArray): List<Peer> {
    require(compact.size % 6==0){"Peer list length ${compact.size} is not a multiple of 6."}
    return compact.toList().chunked(6).map { c ->
        val ip = c.take(4).joinToString("."){(it.toInt() and 0xFF).toString()}
        val port = ((c[4].toInt() and 0xFF) shl 8) or (c[5].toInt() and 0xFF)
        Peer(ip, port)
    }
}