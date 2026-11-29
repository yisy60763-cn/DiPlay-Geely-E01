package com.shilapi.xcertplay.media

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test
import com.shilapi.xcertplay.airplay.VideoCodec
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import java.nio.ByteBuffer

class MediaCodecSupportTest {
    @Test fun avcConfigurationExtractsCompleteSpsAndPps() {
        val config = byteArrayOf(
            1, 100, 0, 31, -1, -31, 0, 2, 0x67, 0x64,
            1, 0, 2, 0x68, 0xee.toByte(),
        )
        val (sps, pps) = MediaCodecSupport.avcParameterSets(config)
        assertArrayEquals(byteArrayOf(0x67, 0x64), sps)
        assertArrayEquals(byteArrayOf(0x68, 0xee.toByte()), pps)
    }

    @Test fun avcConfigurationRejectsTruncatedSpsOrPpsInsteadOfReturningPartialSets() {
        val truncatedSps = byteArrayOf(1, 100, 0, 31, -1, -31, 0, 3, 0x67, 0x64, 1, 0, 2, 0x68, 0xee.toByte())
        val truncatedPps = byteArrayOf(1, 100, 0, 31, -1, -31, 0, 2, 0x67, 0x64, 1, 0, 3, 0x68, 0xee.toByte())
        val emptySps = MediaCodecSupport.avcParameterSets(truncatedSps)
        val emptyPps = MediaCodecSupport.avcParameterSets(truncatedPps)
        assertEquals(0, emptySps.first.size)
        assertEquals(0, emptySps.second.size)
        assertEquals(0, emptyPps.first.size)
        assertEquals(0, emptyPps.second.size)
    }

    @Test fun avcConfigurationRejectsUnsupportedVersionAndMissingParameterSets() {
        val wrongVersion = byteArrayOf(2, 100, 0, 31, -1, -31, 0, 2, 0x67, 0x64, 1, 0, 2, 0x68, 0xee.toByte())
        val noSps = byteArrayOf(1, 100, 0, 31, -1, -32, 0, 1, 0x68)
        val noPps = byteArrayOf(1, 100, 0, 31, -1, -31, 0, 2, 0x67, 0x64, 0)
        assertEquals(0, MediaCodecSupport.avcParameterSets(wrongVersion).first.size)
        assertEquals(0, MediaCodecSupport.avcParameterSets(noSps).first.size)
        assertEquals(0, MediaCodecSupport.avcParameterSets(noPps).second.size)
    }

    @Test fun aacAccessUnitRejectsTruncatedAndEmptyPayloads() {
        // AU-size occupies the upper 13 bits of the AU-header (in bits, not bytes).
        val truncated = byteArrayOf(0, 16, 0, 32, 0x11, 0x22, 0x33)
        assertEquals(0, MediaCodecSupport.aacAccessUnit(truncated).size)

        val empty = byteArrayOf(0, 16, 0, 0, 0x11, 0x22)
        assertEquals(0, MediaCodecSupport.aacAccessUnit(empty).size)
    }

    @Test fun aacAccessUnitExtractsDeclaredPayloadWithoutTrailingBytes() {
        val payload = byteArrayOf(0, 16, 0, 16, 0x11, 0x22, 0x33)
        assertArrayEquals(byteArrayOf(0x11, 0x22), MediaCodecSupport.aacAccessUnit(payload))
    }
    @Test fun truncatedAccessUnitIsRejectedInsteadOfSubmittingItsValidPrefix() {
        assertEquals(0, MediaCodecSupport.toAnnexB(byteArrayOf(0, 0, 0, 2, 0x41, 1, 0, 0, 0, 9, 0x41)).size)
        assertEquals(0, MediaCodecSupport.toAnnexB(byteArrayOf(0, 0, 0, 2, 0x41, 1, 0)).size)
    }

    @Test fun findsRandomAccessAfterParameterSetsButNeverOnInterframes() {
        val sps = byteArrayOf(0, 0, 0, 1, 0x67, 10)
        assertTrue(MediaCodecSupport.isRandomAccess(sps + byteArrayOf(0, 0, 1, 0x65, 20), VideoCodec.H264))
        assertFalse(MediaCodecSupport.isRandomAccess(sps + byteArrayOf(0, 0, 1, 0x41, 20), VideoCodec.H264))
        for (type in 16..21) assertTrue(MediaCodecSupport.isRandomAccess(byteArrayOf(0, 0, 0, 1, (type shl 1).toByte(), 1, 20), VideoCodec.H265))
        assertFalse(MediaCodecSupport.isRandomAccess(byteArrayOf(0, 0, 0, 1, 2, 1, 20), VideoCodec.H265))
    }

    @Test
    fun lengthPrefixedNalUnitsBecomeOneAnnexBBuffer() {
        val first = byteArrayOf(0x40, 0x01)
        val second = byteArrayOf(0x42, 0x01, 0x02)
        val lengthPrefixed =
            byteArrayOf(0, 0, 0, first.size.toByte()) + first +
                byteArrayOf(0, 0, 0, second.size.toByte()) + second

        assertArrayEquals(
            byteArrayOf(0, 0, 0, 1) + first +
                byteArrayOf(0, 0, 0, 1) + second,
            MediaCodecSupport.toAnnexB(lengthPrefixed),
        )
    }

    @Test
    fun hevcCodecSpecificDataBuildsAnnexBParameterSets() {
        val vps = byteArrayOf(0x40, 0x01)
        val sps = byteArrayOf(0x42, 0x01, 0x02)
        val pps = byteArrayOf(0x44, 0x01)
        val record = hevcRecord(
            vps,
            sps,
            pps,
        )

        assertArrayEquals(
            byteArrayOf(0, 0, 0, 1) + vps +
                byteArrayOf(0, 0, 0, 1) + sps +
                byteArrayOf(0, 0, 0, 1) + pps,
            MediaCodecSupport.hevcCodecSpecificData(record),
        )
    }

    @Test
    fun malformedHevcCodecSpecificDataIsRejected() {
        val truncated = hevcRecord(byteArrayOf(0x40, 0x01), byteArrayOf())
            .copyOfRange(0, 25)

        assertEquals(0, MediaCodecSupport.hevcCodecSpecificData(truncated).size)
    }

    @Test
    fun hevcConfigurationRejectsZeroLengthParameterSets() {
        val record = hevcRecord(
            byteArrayOf(),
            byteArrayOf(0x42, 0x01, 0x02),
            byteArrayOf(0x44, 0x01),
        )
        assertEquals(0, MediaCodecSupport.hevcCodecSpecificData(record).size)
    }

    @Test
    fun hevcConfigurationRequiresVpsSpsAndPps() {
        val complete = hevcRecord(
            byteArrayOf(0x40, 0x01),
            byteArrayOf(0x42, 0x01, 0x02),
            byteArrayOf(0x44, 0x01),
        )
        // Remove the first (VPS) array while preserving the fixed hvcC header.
        val withoutVps = ByteArray(complete.size - 7)
        complete.copyInto(withoutVps, 0, 0, 23)
        complete.copyInto(withoutVps, 23, 30, complete.size)
        withoutVps[22] = 2
        assertEquals(0, MediaCodecSupport.hevcCodecSpecificData(withoutVps).size)
    }

    @Test
    fun hevcConfigurationRejectsArrayTypeMismatchAndTrailingBytes() {
        val record = hevcRecord(
            byteArrayOf(0x40, 0x01),
            byteArrayOf(0x42, 0x01, 0x02),
            byteArrayOf(0x44, 0x01),
        )
        val mismatched = record.copyOf()
        mismatched[23] = 33 // Array declares SPS, but its NAL header is VPS.
        assertEquals(0, MediaCodecSupport.hevcCodecSpecificData(mismatched).size)
        assertEquals(0, MediaCodecSupport.hevcCodecSpecificData(record + byteArrayOf(0x55)).size)
    }

    private fun hevcRecord(vararg parameterSets: ByteArray): ByteArray {
        var size = 23
        parameterSets.forEach { size += 5 + it.size }
        val record = ByteArray(size)
        record[0] = 1
        record[21] = 3
        record[22] = parameterSets.size.toByte()
        var cursor = 23
        parameterSets.forEachIndexed { index, parameterSet ->
            record[cursor++] = (32 + index).toByte()
            record[cursor++] = 0
            record[cursor++] = 1
            record[cursor++] = (parameterSet.size ushr 8).toByte()
            record[cursor++] = parameterSet.size.toByte()
            parameterSet.copyInto(record, cursor)
            cursor += parameterSet.size
        }
        return record
    }

    @Test
    fun acceptsThreeByteAnnexBStartCodesWithoutTreatingThemAsLengths() {
        val annexB = byteArrayOf(0, 0, 1, 0x65, 0x11, 0, 0, 1, 0x41, 0x22)
        assertArrayEquals(annexB, MediaCodecSupport.toAnnexB(annexB))

        val target = ByteBuffer.allocateDirect(annexB.size)
        assertEquals(annexB.size, MediaCodecSupport.writeAnnexB(annexB, target))
        target.flip()
        val actual = ByteArray(target.remaining())
        target.get(actual)
        assertArrayEquals(annexB, actual)
    }

    @Test
    fun detectsRandomAccessInThreeByteAnnexBInput() {
        val idr = byteArrayOf(0, 0, 1, 0x65, 0x01)
        val inter = byteArrayOf(0, 0, 1, 0x41, 0x01)
        assertTrue(MediaCodecSupport.isRandomAccessLengthPrefixed(idr, VideoCodec.H264))
        assertFalse(MediaCodecSupport.isRandomAccessLengthPrefixed(inter, VideoCodec.H264))
    }

    @Test fun writeAnnexBDirectlyPopulatesByteBufferWithoutIntermediateArray() {
        val first = byteArrayOf(0x65, 0x01)
        val second = byteArrayOf(0x41, 0x02, 0x03)
        val avcc = byteArrayOf(0, 0, 0, first.size.toByte()) + first +
                byteArrayOf(0, 0, 0, second.size.toByte()) + second
        val buffer = ByteBuffer.allocateDirect(1024)
        val written = MediaCodecSupport.writeAnnexB(avcc, buffer)
        assertEquals(4 + first.size + 4 + second.size, written)
        buffer.flip()
        val expected = byteArrayOf(0, 0, 0, 1) + first + byteArrayOf(0, 0, 0, 1) + second
        val actual = ByteArray(written)
        buffer.get(actual)
        assertArrayEquals(expected, actual)
    }

    @Test fun writeAnnexBRejectsInsufficientCapacityWithoutPartiallyWriting() {
        val avcc = byteArrayOf(0, 0, 0, 4, 0x65, 1, 2, 3)
        val tooSmall = ByteBuffer.allocateDirect(7)
        tooSmall.put(0x55)
        val initialPosition = tooSmall.position()

        assertEquals(-1, MediaCodecSupport.writeAnnexB(avcc, tooSmall))
        assertEquals(initialPosition, tooSmall.position())
        assertEquals(0x55.toByte(), tooSmall.get(0))

        val malformedTail = avcc + byteArrayOf(0, 0, 0, 8, 0x41)
        val target = ByteBuffer.allocateDirect(64)
        assertEquals(-1, MediaCodecSupport.writeAnnexB(malformedTail, target))
        assertEquals(0, target.position())
    }

    @Test fun isRandomAccessDetectsIdrDirectlyOnLengthPrefixedBytes() {
        val idrAvcc = byteArrayOf(0, 0, 0, 2, 0x65, 1)
        val nonIdrAvcc = byteArrayOf(0, 0, 0, 2, 0x41, 1)
        assertTrue(MediaCodecSupport.isRandomAccessLengthPrefixed(idrAvcc, VideoCodec.H264))
        assertFalse(MediaCodecSupport.isRandomAccessLengthPrefixed(nonIdrAvcc, VideoCodec.H264))

        for (type in 16..21) {
            val irapHevc = byteArrayOf(0, 0, 0, 3, (type shl 1).toByte(), 1, 20)
            assertTrue(MediaCodecSupport.isRandomAccessLengthPrefixed(irapHevc, VideoCodec.H265))
        }
        val nonIrapHevc = byteArrayOf(0, 0, 0, 3, 2, 1, 20)
        assertFalse(MediaCodecSupport.isRandomAccessLengthPrefixed(nonIrapHevc, VideoCodec.H265))
    }
}

