package com.example.guessinggame.data

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import com.example.guessinggame.proto.GameStats
import com.google.protobuf.InvalidProtocolBufferException
import java.io.InputStream
import java.io.OutputStream

object GameStatsSerializer : Serializer<GameStats> {
    override val defaultValue: GameStats = GameStats.getDefaultInstance()

    override suspend fun readFrom(input: InputStream): GameStats {
        try {
            return GameStats.parseFrom(input)
        } catch (exception: InvalidProtocolBufferException) {
            throw CorruptionException("Cannot read proto.", exception)
        }
    }

    override suspend fun writeTo(t: GameStats, output: OutputStream) {
        t.writeTo(output)
    }
}
