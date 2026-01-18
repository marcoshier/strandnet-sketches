package lib

import kotlinx.coroutines.yield
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.cbor.Cbor
import java.io.File

@OptIn(ExperimentalSerializationApi::class)
fun decodeSnapshots(path: String, resolution: Double = 1.0): List<Snapshot> {
    val file = File(path)

    val step = (1.0 / resolution).toInt()

    val seq = sequence {
        file.inputStream().buffered().use { stream ->
            var index = 0
            while (true) {
                val lengthBytes = stream.readNBytes(4)
                if (lengthBytes.size < 4) break // EOF

                val length = bytesToInt(lengthBytes)

                if (index % step == 0) {
                    val data = stream.readNBytes(length)
                    val snapshot = Cbor.decodeFromByteArray(Snapshot.serializer(), data)
                    yield(snapshot)
                } else {
                    stream.readNBytes(length)
                }

                index++
            }
        }
    }

    return seq.toList()
}

fun bytesToInt(bytes: ByteArray): Int =
    (bytes[0].toInt() and 0xFF shl 24) or
            (bytes[1].toInt() and 0xFF shl 16) or
            (bytes[2].toInt() and 0xFF shl 8) or
            (bytes[3].toInt() and 0xFF)