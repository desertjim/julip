package org.example.app

import kotlinx.serialization.json.Json
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

// This ended up being wishful thinking on my part as the header doesn't exist
fun java.net.http.HttpHeaders.retryAfter(): Long? {
    val secondsToMilliseconds = 1000L
    val item = this.firstValue("Retry-After")
    if (item.isPresent && item.get().toIntOrNull() != null) {
        return item.get().toInt() * secondsToMilliseconds
    }
    return null
}

fun <T> HttpResponse<T>.isSuccessful(): Boolean {
    return this.statusCode() == 200
}

fun <T> HttpResponse<T>.tooManyRequests(): Boolean {
    return this.statusCode() == 429
}

class NetworkApiHelper(val client: HttpClient, val candidateId: String) {

    companion object {
        // static creators because dependency injection isn't in use here
        fun createNetworkApiHelper(): NetworkApiHelper {
            return NetworkApiHelper(
                HttpClient.newHttpClient(), candidateId = "094c9a91-0700-44ce-8853-18746ace9f30"
            )
        }
    }

    fun addItem(instance: CelestialPosition): HttpResponse<String> {
        return processRequest(instance, "POST")
    }

    fun clearItem(instance: CelestialPosition): HttpResponse<String> {
        return processRequest(instance, "DELETE")
    }

    private fun processRequest(instance: CelestialPosition, method: String="POST"): HttpResponse<String> {
        val (uri, jsonPayload) = when (instance) {
            is Polyanet -> {
                URI.create("https://challenge.crossmint.com/api/polyanets") to Json.encodeToString(
                    Serializers.getPolyanetSerializerForCandidateId(candidateId),
                    instance
                )
            }

            is Soloons -> {
                URI.create("https://challenge.crossmint.com/api/soloons") to Json.encodeToString(
                    Serializers.getSoloonsSerializerForCandidateId(candidateId),
                    instance
                )

            }

            is Cometh -> {
                URI.create("https://challenge.crossmint.com/api/comeths") to Json.encodeToString(
                    Serializers.getComethSerializerForCandidateId(candidateId),
                    instance
                )
            }

            else -> {
                throw Exception("Unexpected type detected")
            }
        }

        val request = baseBuilder()
            .uri(uri)
            .method(method, HttpRequest.BodyPublishers.ofString(jsonPayload))
            .build()

        val response = client.send(request, HttpResponse.BodyHandlers.ofString())
        return response
    }



    private fun baseBuilder(): HttpRequest.Builder {
        return HttpRequest.newBuilder()
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
            .GET()

    }

    fun getLevelGoal(): List<CelestialPosition> {
        val request = baseBuilder()
            .uri(URI.create("https://challenge.crossmint.com/api/map/$candidateId/goal"))
            .build()

        val response = client.send(request, HttpResponse.BodyHandlers.ofString())

        if (response.statusCode() != 200) {
            throw RuntimeException("Failed: ${response.statusCode()} ${response.body()}")
        }

        val json = Json {
            // I want to know if my parsing is problematic
            ignoreUnknownKeys = false
        }

        return json.decodeFromString(Serializers.Companion.goalSerializer(), response.body())
    }

    fun verifyResult(): Boolean {
        val request = baseBuilder()
            .uri(URI.create("https://challenge.crossmint.com/api/map/$candidateId/validate"))
            .build()
        val response = client.send(request, HttpResponse.BodyHandlers.ofString())
        return response.statusCode() != 200
    }
}