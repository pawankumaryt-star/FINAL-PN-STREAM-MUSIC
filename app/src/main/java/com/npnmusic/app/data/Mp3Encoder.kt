package com.npnmusic.app.data

import com.npnmusic.app.util.KLog

import android.media.AudioFormat
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import de.sciss.jump3r.mp3.BitStream
import de.sciss.jump3r.mp3.GainAnalysis
import de.sciss.jump3r.mp3.ID3Tag
import de.sciss.jump3r.mp3.Lame
import de.sciss.jump3r.mp3.LameGlobalFlags
import de.sciss.jump3r.mp3.MPEGMode
import de.sciss.jump3r.mp3.Presets
import de.sciss.jump3r.mp3.Quantize
import de.sciss.jump3r.mp3.QuantizePVT
import de.sciss.jump3r.mp3.Reservoir
import de.sciss.jump3r.mp3.Takehiro
import de.sciss.jump3r.mp3.VBRTag
import de.sciss.jump3r.mp3.VbrMode
import de.sciss.jump3r.mp3.Version
import de.sciss.jump3r.mpg.Common
import de.sciss.jump3r.mpg.Interface
import de.sciss.jump3r.mpg.MPGLib
import java.io.BufferedOutputStream
import java.io.File
import java.io.IOException
import java.io.OutputStream
import java.nio.ByteBuffer

/**
 * Turns a downloaded AAC/M4A file into a real MP3 file.
 *
 * This is a genuine transcode, not a rename: YouTube serves music as AAC in an
 * MP4 container, Android can decode that through [MediaCodec] but has no MP3
 * encoder at all, so the decoded PCM is re-encoded with the pure-Java LAME port
 * (jump3r). The point of doing it is that an `.mp3` in someone's Music folder
 * is a file every car stereo, DJ tool and portable player understands, whereas
 * `.m4a` is not.
 *
 * The source sample rate and channel count are taken from the container rather
 * than assumed: LAME only has frame headers for the rates in
 * [SUPPORTED_SAMPLE_RATES], so an unsupported one fails loudly instead of
 * writing a file that plays at the wrong speed. Nothing is resampled - the
 * encoder runs at the source rate - and the output is constant bitrate so the
 * file size is predictable.
 *
 * Tags are deliberately not written here. jaudiotagger adds title, artist,
 * album, lyrics and artwork to the finished MP3 afterwards
 * ([DownloadedAudioMetadata]), which keeps this class to one job.
 *
 * Blocking: decoding plus encoding a song takes seconds, so callers run it on
 * [kotlinx.coroutines.Dispatchers.IO] and delete [outputFile] themselves if it
 * throws part-way through.
 */
internal object Mp3Encoder {
    private const val TAG = "Mp3Encoder"

    /**
     * The rates an MP3 frame header can carry. LAME would silently resample
     * anything else, which changes the length and pitch of the track without
     * saying so, so an unexpected rate is an error rather than a guess.
     */
    private val SUPPORTED_SAMPLE_RATES = setOf(
        8000, 11025, 12000, 16000, 22050, 24000, 32000, 44100, 48000
    )

    /**
     * 192 kbps is transparent for music at MPEG-1 rates. Below 32 kHz the
     * stream is MPEG-2 or MPEG-2.5, whose frames cannot carry 192 kbps at all,
     * so those sources get the highest rate those frames do allow.
     */
    private const val BITRATE_MPEG1_KBPS = 192
    private const val BITRATE_LOW_RATE_KBPS = 128

    /** LAME's own working chunk size, and a whole number of frames either way. */
    private const val PCM_CHUNK_BYTES = 32 * 1024

    /** Comfortably more than one CBR chunk of [PCM_CHUNK_BYTES] can produce. */
    private const val MP3_BUFFER_BYTES = 32 * 1024

    /** Widest interleaved frame this accepts: two 16-bit channels. */
    private const val MAX_BYTES_PER_FRAME = 4

    private const val CODEC_TIMEOUT_US = 10_000L

    /** Decode [inputFile] and write it to [outputFile] as constant-bitrate MP3. */
    fun transcode(inputFile: File, outputFile: File) {
        if (!inputFile.isFile || inputFile.length() == 0L) {
            throw IOException("Nothing to transcode: ${inputFile.name}")
        }

        val extractor = MediaExtractor()
        var decoder: MediaCodec? = null
        var session: LameSession? = null
        try {
            extractor.setDataSource(inputFile.absolutePath)
            val trackIndex = (0 until extractor.trackCount).firstOrNull { index ->
                extractor.getTrackFormat(index)
                    .getString(MediaFormat.KEY_MIME)
                    ?.startsWith("audio/") == true
            } ?: throw IOException("No audio track in ${inputFile.name}")
            extractor.selectTrack(trackIndex)

            val format = extractor.getTrackFormat(trackIndex)
            val mime = format.getString(MediaFormat.KEY_MIME)
                ?: throw IOException("Audio track in ${inputFile.name} has no MIME type")
            val sampleRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            val channelCount = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
            requireSupported(sampleRate, channelCount)

            // Plain 16-bit PCM is what the encoder below consumes. Asking for
            // it explicitly stops a decoder that would rather hand back float
            // samples from producing a file of noise.
            format.setInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_16BIT)

            // Assigned before configure() so the finally block can release a
            // codec that failed to start, which still holds a codec slot.
            val codec = MediaCodec.createDecoderByType(mime)
            decoder = codec
            codec.configure(format, null, null, 0)
            codec.start()

            val lame = LameSession(sampleRate, channelCount, bitrateFor(sampleRate))
            session = lame

            BufferedOutputStream(outputFile.outputStream(), PCM_CHUNK_BYTES).use { sink ->
                val feeder = PcmFeeder(lame, sink, channelCount * 2)
                drainDecoder(codec, extractor, feeder, sampleRate, channelCount)
                feeder.finish()
            }

            if (outputFile.length() == 0L) {
                throw IOException("Encoded no audio for ${inputFile.name}")
            }
            KLog.i(
                TAG,
                "Transcoded ${inputFile.name} to MP3: " +
                    "$sampleRate Hz, $channelCount ch, ${lame.bitrateKbps} kbps"
            )
        } finally {
            // A half-written encoder is worse than none: LAME keeps a large
            // amount of state and the decoder holds a hardware codec slot.
            session?.close()
            decoder?.let { codec ->
                runCatching { codec.stop() }
                runCatching { codec.release() }
            }
            runCatching { extractor.release() }
        }
    }

    /**
     * Pump the decoder until it reports end of stream, handing every PCM chunk
     * it produces to [feeder]. The extractor is the input side, the codec the
     * output side, and both run until the end-of-stream flag has travelled
     * through.
     */
    private fun drainDecoder(
        decoder: MediaCodec,
        extractor: MediaExtractor,
        feeder: PcmFeeder,
        sampleRate: Int,
        channelCount: Int
    ) {
        val bufferInfo = MediaCodec.BufferInfo()
        var inputDone = false
        var outputDone = false

        while (!outputDone) {
            // A download the user cancelled should stop here rather than spend
            // another minute encoding audio nobody is waiting for.
            if (Thread.currentThread().isInterrupted) {
                throw InterruptedException("MP3 transcode interrupted")
            }

            if (!inputDone) {
                val inputIndex = decoder.dequeueInputBuffer(CODEC_TIMEOUT_US)
                if (inputIndex >= 0) {
                    val inputBuffer = decoder.getInputBuffer(inputIndex)
                    if (inputBuffer == null) {
                        decoder.queueInputBuffer(
                            inputIndex,
                            0,
                            0,
                            0,
                            MediaCodec.BUFFER_FLAG_END_OF_STREAM
                        )
                        inputDone = true
                    } else {
                        val size = extractor.readSampleData(inputBuffer, 0)
                        if (size < 0) {
                            decoder.queueInputBuffer(
                                inputIndex,
                                0,
                                0,
                                0,
                                MediaCodec.BUFFER_FLAG_END_OF_STREAM
                            )
                            inputDone = true
                        } else {
                            decoder.queueInputBuffer(
                                inputIndex,
                                0,
                                size,
                                extractor.sampleTime,
                                0
                            )
                            extractor.advance()
                        }
                    }
                }
            }

            when (val outputIndex = decoder.dequeueOutputBuffer(bufferInfo, CODEC_TIMEOUT_US)) {
                MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    // The container is the authority on rate and channels, and
                    // LAME has already been configured from it. A decoder that
                    // disagrees would produce audio at the wrong pitch, so stop
                    // rather than write it.
                    val actual = decoder.outputFormat
                    val actualRate = actual.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                    val actualChannels = actual.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                    if (actualRate != sampleRate || actualChannels != channelCount) {
                        throw IOException(
                            "Decoder changed to $actualRate Hz / $actualChannels ch " +
                                "from $sampleRate Hz / $channelCount ch"
                        )
                    }
                }

                MediaCodec.INFO_TRY_AGAIN_LATER -> Unit

                else -> if (outputIndex >= 0) {
                    if (bufferInfo.size > 0) {
                        decoder.getOutputBuffer(outputIndex)?.let { buffer ->
                            feeder.feed(buffer, bufferInfo.offset, bufferInfo.size)
                        }
                    }
                    decoder.releaseOutputBuffer(outputIndex, false)
                    if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) {
                        outputDone = true
                    }
                }
            }
        }
    }

    private fun requireSupported(sampleRate: Int, channelCount: Int) {
        if (sampleRate !in SUPPORTED_SAMPLE_RATES) {
            throw IOException("MP3 cannot carry $sampleRate Hz")
        }
        if (channelCount !in 1..2) {
            throw IOException("MP3 encoding supports mono or stereo, not $channelCount channels")
        }
    }

    private fun bitrateFor(sampleRate: Int): Int =
        if (sampleRate >= 32000) BITRATE_MPEG1_KBPS else BITRATE_LOW_RATE_KBPS

    /**
     * Re-frames decoder output into whole sample frames and hands them to LAME.
     *
     * A codec buffer may end mid-frame, so the tail is carried into the next
     * one: LAME counts samples, not bytes, and a stray half-frame shifts every
     * sample after it.
     */
    private class PcmFeeder(
        private val session: LameSession,
        private val sink: OutputStream,
        private val bytesPerFrame: Int
    ) {
        private val carry = ByteArray(MAX_BYTES_PER_FRAME)
        private var carryLength = 0
        private var scratch = ByteArray(PCM_CHUNK_BYTES + MAX_BYTES_PER_FRAME)
        private val mp3 = ByteArray(MP3_BUFFER_BYTES)

        fun feed(buffer: ByteBuffer, offset: Int, size: Int) {
            if (size <= 0) return
            val source = buffer.duplicate()
            // The framework already positions the buffer at the valid data;
            // clamping the range means a decoder that reports it differently
            // cannot read past the end of its own buffer.
            val start = offset.coerceIn(0, source.capacity())
            source.position(start)
            source.limit((offset + size).coerceIn(start, source.capacity()))
            val length = source.remaining()
            if (length <= 0) return

            val total = carryLength + length
            if (scratch.size < total) scratch = ByteArray(total)
            if (carryLength > 0) System.arraycopy(carry, 0, scratch, 0, carryLength)
            source.get(scratch, carryLength, length)

            val wholeFrames = total / bytesPerFrame
            val usable = wholeFrames * bytesPerFrame
            val framesPerChunk = PCM_CHUNK_BYTES / bytesPerFrame
            var consumed = 0
            while (consumed < usable) {
                val frames = minOf((usable - consumed) / bytesPerFrame, framesPerChunk)
                val written = session.encode(scratch, consumed, frames, mp3)
                if (written > 0) sink.write(mp3, 0, written)
                consumed += frames * bytesPerFrame
            }

            carryLength = total - usable
            if (carryLength > 0) System.arraycopy(scratch, usable, carry, 0, carryLength)
        }

        /** Flush LAME's internal frame buffer. Without this the tail is lost. */
        fun finish() {
            val written = session.finish(mp3)
            if (written > 0) sink.write(mp3, 0, written)
        }
    }

    /**
     * jump3r's own `LameEncoder` facade is built on `javax.sound.sampled`,
     * which Android does not ship, so the LAME engine is wired by hand exactly
     * as that facade wires it: every module instance registered with the
     * modules that call into it, then the global flags filled in and passed
     * through `lame_init_params`.
     */
    private class LameSession(
        private val sampleRate: Int,
        private val channels: Int,
        val bitrateKbps: Int
    ) {
        private val lame = Lame()
        private val gainAnalysis = GainAnalysis()
        private val bitStream = BitStream()
        private val presets = Presets()
        private val quantizePvt = QuantizePVT()
        private val quantize = Quantize()
        private val vbrTag = VBRTag()
        private val version = Version()
        private val id3Tag = ID3Tag()
        private val mpgLib = MPGLib()
        private val mpgInterface = Interface()
        private val common = Common()
        private val reservoir = Reservoir()
        private val takehiro = Takehiro()

        private val flags: LameGlobalFlags
        // One entry per frame in a chunk: half the bytes for mono, a quarter
        // for stereo, so this is the mono bound.
        private val left = IntArray(PCM_CHUNK_BYTES / 2)
        private val right = IntArray(PCM_CHUNK_BYTES / 2)

        init {
            lame.setModules(
                gainAnalysis,
                bitStream,
                presets,
                quantizePvt,
                quantize,
                vbrTag,
                version,
                id3Tag,
                mpgLib
            )
            bitStream.setModules(gainAnalysis, mpgLib, version, vbrTag)
            id3Tag.setModules(bitStream, version)
            presets.setModules(lame)
            quantize.setModules(bitStream, reservoir, quantizePvt, takehiro)
            quantizePvt.setModules(takehiro, reservoir, lame.enc.psy)
            reservoir.setModules(bitStream)
            takehiro.setModules(quantizePvt)
            vbrTag.setModules(lame, bitStream, version)
            mpgLib.setModules(mpgInterface, common)
            mpgInterface.setModules(vbrTag, common)

            flags = lame.lame_init()
            flags.num_channels = channels
            flags.in_samplerate = sampleRate
            flags.out_samplerate = sampleRate
            flags.mode = if (channels == 1) MPEGMode.MONO else MPEGMode.JOINT_STEREO
            flags.VBR = VbrMode.vbr_off
            flags.brate = bitrateKbps
            // LAME's own default psychoacoustic quality, which is what the
            // facade used when the caller did not ask for one.
            flags.quality = 5
            id3Tag.id3tag_init(flags)
            // jaudiotagger writes the real ID3 tag afterwards; a second one
            // from LAME would sit in front of the audio frames for nothing.
            flags.write_id3tag_automatic = false

            val result = lame.lame_init_params(flags)
            if (result < 0) {
                throw IOException("LAME rejected ${sampleRate} Hz / $channels ch ($result)")
            }
        }

        /**
         * Encode [frames] interleaved 16-bit samples starting at [offset].
         *
         * LAME takes full-scale 32-bit samples, so each 16-bit value is shifted
         * up by 16 rather than scaled. Decoder output is native order, which is
         * little-endian on every ABI Android supports.
         */
        fun encode(pcm: ByteArray, offset: Int, frames: Int, out: ByteArray): Int {
            for (frame in 0 until frames) {
                val base = offset + frame * channels * 2
                val first = sampleAt(pcm, base) shl 16
                left[frame] = first
                right[frame] = if (channels == 2) (sampleAt(pcm, base + 2) shl 16) else first
            }
            val written =
                lame.lame_encode_buffer_int(flags, left, right, frames, out, 0, out.size)
            if (written < 0) throw IOException("LAME rejected a PCM chunk ($written)")
            return written
        }

        fun finish(out: ByteArray): Int {
            val written = lame.lame_encode_flush(flags, out, 0, out.size)
            return if (written < 0) 0 else written
        }

        fun close() {
            runCatching { lame.lame_close(flags) }
        }

        private fun sampleAt(pcm: ByteArray, index: Int): Int =
            (pcm[index].toInt() and 0xFF) or (pcm[index + 1].toInt() shl 8)
    }
}
