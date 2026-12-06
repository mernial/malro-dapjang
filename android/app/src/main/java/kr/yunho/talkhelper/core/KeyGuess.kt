package kr.yunho.talkhelper.core

/**
 * 두벌식 '다음 글자 짐작하기' (신부님 2026-12-01).
 * 두 키 경계쯤을 누르면, 앞에 친 글자를 보고 더 그럴듯한 키로 넣음. 키 한가운데를 누른 것은 바꾸지 않음.
 * 표(res/raw/ko_keys.bin)는 공개 말뭉치(NSMC, CC0)에서 '앞 두 키 → 다음 키' 확률만 셈한 숫자 (글은 들어 있지 않음).
 * 만드는 법: tools/build_keys.py. 칸 하나 = -log10(확률)/0.025 (0~255).
 * 휴대폰 안에서만 계산, 친 글을 어디에도 보내지 않음.
 */
object KeyGuess {
    const val KEYS = "ㅂㅈㄷㄱㅅㅛㅕㅑㅐㅔㅁㄴㅇㄹㅎㅗㅓㅏㅣㅋㅌㅊㅍㅠㅜㅡ"
    private const val B = '_'
    private val ALPHA = KEYS + B
    private val N = ALPHA.length
    private const val CHO = "ㄱㄲㄴㄷㄸㄹㅁㅂㅃㅅㅆㅇㅈㅉㅊㅋㅌㅍㅎ"
    private val JUNG = listOf("ㅏ","ㅐ","ㅑ","ㅐ","ㅓ","ㅔ","ㅕ","ㅔ","ㅗ","ㅗㅏ","ㅗㅐ","ㅗㅣ","ㅛ","ㅜ","ㅜㅓ","ㅜㅔ","ㅜㅣ","ㅠ","ㅡ","ㅡㅣ","ㅣ")
    private val JONG = listOf("","ㄱ","ㄱ","ㄱㅅ","ㄴ","ㄴㅈ","ㄴㅎ","ㄷ","ㄹ","ㄹㄱ","ㄹㅁ","ㄹㅂ","ㄹㅅ","ㄹㅌ","ㄹㅍ","ㄹㅎ","ㅁ","ㅂ","ㅂㅅ","ㅅ","ㅅ","ㅇ","ㅈ","ㅊ","ㅋ","ㅌ","ㅍ","ㅎ")
    private val BASE = mapOf('ㄲ' to 'ㄱ', 'ㄸ' to 'ㄷ', 'ㅃ' to 'ㅂ', 'ㅆ' to 'ㅅ', 'ㅉ' to 'ㅈ', 'ㅒ' to 'ㅐ', 'ㅖ' to 'ㅔ')

    /** 키 한가운데에서 이만큼(-log10) 넘게 더 그럴듯해야 바꿈 — 조심스럽게 (두 배) */
    const val MARGIN = 0.30

    fun base(c: Char): Char = BASE[c] ?: c

    /** 글을 두벌식 키 누름 순서로 (한글 아닌 것은 '_' 하나) */
    fun strokes(text: String): List<Char> {
        val out = ArrayList<Char>()
        for (ch in text) {
            val o = ch.code
            when {
                o in 0xAC00..0xD7A3 -> {
                    val s = o - 0xAC00
                    out.add(base(CHO[s / 588])); JUNG[(s % 588) / 28].forEach { out.add(it) }; JONG[s % 28].forEach { out.add(it) }
                }
                ch in KEYS -> out.add(ch)
                ch in BASE -> out.add(base(ch))
                else -> if (out.isEmpty() || out.last() != B) out.add(B)
            }
        }
        return out
    }

    /** 앞 글(커서 앞) 다음에 키 c 를 누를 log10 확률 */
    fun logProb(table: ByteArray, before: String, c: Char): Double {
        val s = strokes(before)
        val a = if (s.size >= 2) s[s.size - 2] else B
        val b = if (s.isNotEmpty()) s.last() else B
        val ia = ALPHA.indexOf(a); val ib = ALPHA.indexOf(b); val ic = ALPHA.indexOf(base(c))
        if (ia < 0 || ib < 0 || ic < 0 || table.size < N * N * N) return -3.0
        return -(table[(ia * N + ib) * N + ic].toInt() and 0xFF) * 0.025
    }

    /**
     * 후보 키(글자, 손가락 자리 점수 log10)들 가운데 고름. 누른 키(touched)보다 [MARGIN] 넘게 그럴듯할 때만 바꿈.
     */
    fun pick(table: ByteArray, before: String, cands: List<Pair<Char, Double>>, touched: Char): Char {
        if (cands.size < 2) return touched
        val scored = cands.map { (c, sp) -> c to sp + logProb(table, before, c) }
        val best = scored.maxByOrNull { it.second } ?: return touched
        val mine = scored.firstOrNull { it.first == touched } ?: return touched
        return if (best.first != touched && best.second - mine.second > MARGIN) best.first else touched
    }

    /** 키 가운데에서 떨어진 정도(키 폭·높이 기준)로 손가락 자리 점수 (log10) */
    fun spatial(dx: Double, dy: Double, sigma: Double = 0.3): Double = -0.5 * (dx * dx + dy * dy) / (sigma * sigma) * 0.4343
}
