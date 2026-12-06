package kr.yunho.talkhelper.core

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class KeyGuessTest {
    private val table: ByteArray = listOf("src/main/res/raw/ko_keys.bin", "app/src/main/res/raw/ko_keys.bin", "android/app/src/main/res/raw/ko_keys.bin")
        .map { File(it) }.first { it.exists() }.readBytes()

    @Test fun strokes() {
        assertEquals("ㅇㅏㄴㄴㅕㅇ".toList(), KeyGuess.strokes("안녕"))
        assertEquals("ㄱㅗㅏ_ㅋㅋ".toList(), KeyGuess.strokes("과 ㅋㅋ"))
    }

    // 'ㅇ'과 'ㄹ' 경계를 누름 (손가락 자리 점수가 같음) → '안녀' 다음은 ㅇ
    @Test fun boundaryPicksLikely() {
        val sp = KeyGuess.spatial(0.55, 0.0)
        assertEquals('ㅇ', KeyGuess.pick(table, "안녀", listOf('ㄹ' to sp, 'ㅇ' to sp), 'ㄹ'))
    }

    // 키 안쪽(가운데에서 0.3)을 누르면 덜 그럴듯해도 누른 키 그대로
    @Test fun insideKeepsTouched() {
        val mine = KeyGuess.spatial(0.3, 0.0); val other = KeyGuess.spatial(0.77, 0.0)
        assertEquals('ㄹ', KeyGuess.pick(table, "안녀", listOf('ㄹ' to mine, 'ㅇ' to other), 'ㄹ'))
    }

    @Test fun noCandidates() { assertEquals('ㄱ', KeyGuess.pick(table, "", listOf('ㄱ' to 0.0), 'ㄱ')) }
}
