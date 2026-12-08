package com.vocabmaster.core.speech

import org.junit.Assert.assertEquals
import org.junit.Test

class EdgeTtsDrmTest {

    @Test
    fun tokenKhopVoiEdgeTtsPython() {
        // Gia tri lay tu edge_tts.drm.generate_sec_ms_gec_v2 (Python, v7.3.1)
        assertEquals(
            "52BC7A17B50DFEC9-28C4394775C8751CD2F6859C030C06DB1489ACAB3B3A7651831FC26895177ED6",
            EdgeTtsDrm.generateSecMsGec(0.0)
        )
        assertEquals(
            "48811C5FAE272B19-D47EF460E9312014CC9FBD24B8C6C8ACBF2BF0E492BBB4706EAC5C602A6F2305",
            EdgeTtsDrm.generateSecMsGec(1763500000.0)
        )
        // Lam tron xuong moc 5 phut nen 2 thoi diem nay phai ra cung token
        assertEquals(
            EdgeTtsDrm.generateSecMsGec(1763500000.0),
            EdgeTtsDrm.generateSecMsGec(1763500123.456)
        )
        assertEquals(
            "7442B6E630CDF0DE-CE82EC1509335DC856270C1EEB0F7F2575909AC26840D2C15B28A41EBB7E9CCF",
            EdgeTtsDrm.generateSecMsGec(1893456000.0)
        )
    }
}
