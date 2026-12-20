package torrent

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PeerTest {
    private fun bytes(vararg v : Int) = ByteArray(v.size){
        v[it].toByte()
    }

    @Test
    fun parsesSinglePeer(){
        val data = bytes(0xC0, 0xA8, 0x01, 0x05, 0x1A, 0xE1)
        assertEquals(listOf(Peer("192.168.1.5",6881)),parsePeers(data))
    }

    @Test
    fun parseMultiplePeers(){
        val data = bytes(
            0xC0, 0xA8, 0x01, 0x05, 0x1A, 0xE1,
            0x0A, 0x00, 0x00, 0x02, 0xC8, 0xD5
        )

        val expected = listOf(Peer("192.168.1.5",6881),
            Peer("10.0.0.2",51413)
        )
        assertEquals(expected, parsePeers(data))
    }

    @Test
    fun emptyInputGivesNoPeers() {
        assertEquals(emptyList(), parsePeers(ByteArray(0)))
    }

    @Test
    fun rejectsLengthNotMultipleOfSix() {
        assertFailsWith<IllegalArgumentException> { parsePeers(ByteArray(7)) }
    }

}