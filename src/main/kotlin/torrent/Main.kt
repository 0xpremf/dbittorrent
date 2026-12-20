package torrent

import bencode.BencodeParser


//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
fun main() {
    val sample = "d8:announce22:http://tracker.example4:infod6:lengthi1000e4:name5:a.txtee"
    println(BencodeParser(sample).parse())
}