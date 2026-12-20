package torrent

import bencode.Bencode
import bencode.BencodeParser
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL

fun percentEncode(bytes: ByteArray): String =
    bytes.joinToString("") { "%%%02X".format(it) }

fun announce(trackerURL: String, infoHash: ByteArray, left: Long): Bencode {
    val peerId = "-KT0001-"+(1..12).joinToString("") {(0..9).random().toString() }
    val url = trackerURL +
            "?info_hash="+ percentEncode(infoHash)+
            "&peer_id=$peerId"+
                    "&port=6881&uploaded=0&downloaded=0"+
                    "&left=$left"+
                    "&compact=1&event=started"

    val conn = URI(url).toURL().openConnection() as HttpURLConnection
    conn.connectTimeout = 10_000
    conn.readTimeout = 10_000
    val code = conn.responseCode
    val stream = if (code in 200..299) conn.inputStream else conn.errorStream
    val body = stream.use { it.readBytes() }
    println("HTTP $code")
    return BencodeParser(body).parse()

}