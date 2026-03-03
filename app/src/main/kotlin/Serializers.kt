package org.example.app

import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.ClassSerialDescriptorBuilder
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.buildClassSerialDescriptor
import kotlinx.serialization.descriptors.element
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.encoding.encodeStructure
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class Serializers {
    companion object {

        fun ClassSerialDescriptorBuilder.celestialBodyBase() {
            element<String>("candidateId")
            element<Int>("row")
            element<Int>("column")
        }

        fun getPolyanetSerializerForCandidateId(candidateId: String) = object : KSerializer<Polyanet> {
            override val descriptor: SerialDescriptor = buildClassSerialDescriptor("Polyanet") {
                celestialBodyBase()
            }

            override fun serialize(
                encoder: Encoder,
                value: Polyanet
            ) {
                encoder.encodeStructure(descriptor) {
                    encodeStringElement(descriptor, 0, candidateId)
                    encodeIntElement(descriptor, 1, value.row)
                    encodeIntElement(descriptor, 2, value.column)
                }
            }

            override fun deserialize(decoder: Decoder): Polyanet {
                TODO("Kserializer breaks solid rules by requiring an implementation that isn't needed")
            }
        }

        fun getSoloonsSerializerForCandidateId(candidateId: String) = object : KSerializer<Soloons> {
            override val descriptor: SerialDescriptor = buildClassSerialDescriptor("Soloons") {
                celestialBodyBase()
                element<String>("color")
            }

            override fun serialize(
                encoder: Encoder,
                value: Soloons
            ) {
                encoder.encodeStructure(descriptor) {
                    encodeStringElement(descriptor, 0, candidateId)
                    encodeIntElement(descriptor, 1, value.row)
                    encodeIntElement(descriptor, 2, value.column)
                    encodeStringElement(descriptor, 3, value.color.value)
                }
            }

            override fun deserialize(decoder: Decoder): Soloons {
                TODO("Kserializer breaks solid rules by requiring an implementation that isn't needed")
            }
        }

        fun getComethSerializerForCandidateId(candidateId: String) = object : KSerializer<Cometh> {
            override val descriptor: SerialDescriptor = buildClassSerialDescriptor("Cometh") {
                celestialBodyBase()
                element<String>("direction")

            }

            override fun serialize(
                encoder: Encoder,
                value: Cometh
            ) {
                encoder.encodeStructure(descriptor) {
                    encodeStringElement(descriptor, 0, candidateId)
                    encodeIntElement(descriptor, 1, value.row)
                    encodeIntElement(descriptor, 2, value.column)
                    encodeStringElement(descriptor, 3, value.direction.value)
                }
            }

            override fun deserialize(decoder: Decoder): Cometh {
                TODO("Kserializer breaks solid rules by requiring an implementation that isn't needed")
            }
        }


        fun goalSerializer() = object : KSerializer<List<CelestialPosition>> {

            override val descriptor: SerialDescriptor = buildClassSerialDescriptor("Polyanet")
            override fun serialize(
                encoder: Encoder,
                value: List<CelestialPosition>
            ) {

            }

            override fun deserialize(decoder: Decoder): List<CelestialPosition> {
                val mutableList = mutableListOf<CelestialPosition>()
                val jsonDecoder = decoder as? JsonDecoder
                    ?: throw Exception("Expected JsonDecoder")
                val element = jsonDecoder.decodeJsonElement()
                val goalArray = element.jsonObject["goal"]?.jsonArray ?: throw Exception("Expected goal element")

                for ((rowIndex, row) in goalArray.withIndex()) {
                    for ((colIndex, cell) in row.jsonArray.withIndex()) {
                        val value = cell.jsonPrimitive.content
                        if (value == "POLYANET") {
                            mutableList.add(Polyanet(colIndex, rowIndex))
                        } else if (value == "WHITE_SOLOON") {
                            mutableList.add(Soloons(colIndex, rowIndex, SoloonColor.WHITE))
                        } else if (value == "BLUE_SOLOON") {
                            mutableList.add(Soloons(colIndex, rowIndex, SoloonColor.BLUE))

                        } else if (value == "PURPLE_SOLOON") {
                            mutableList.add(Soloons(colIndex, rowIndex, SoloonColor.PURPLE))

                        } else if (value == "RED_SOLOON") {
                            mutableList.add(Soloons(colIndex, rowIndex, SoloonColor.RED))

                        } else if (value == "UP_COMETH") {
                            mutableList.add(Cometh(colIndex, rowIndex, ComethDirection.UP))

                        } else if (value == "DOWN_COMETH") {
                            mutableList.add(Cometh(colIndex, rowIndex, ComethDirection.DOWN))

                        } else if (value == "LEFT_COMETH") {
                            mutableList.add(Cometh(colIndex, rowIndex, ComethDirection.LEFT))

                        } else if (value == "RIGHT_COMETH") {
                            mutableList.add(Cometh(colIndex, rowIndex, ComethDirection.RIGHT))

                        }
                    }
                }
                return mutableList
            }
        }
    }
}