package org.example.app

import java.lang.Thread.sleep
import java.net.http.HttpResponse


class CelestialPlacer(val api: NetworkApiHelper) {

    val defaultSleepTime = 1000L
    val exponentialBackOff = 2L

    fun handler(polys: MutableList<CelestialPosition>, method: (CelestialPosition) -> HttpResponse<String>){
        var sleepTime = defaultSleepTime
        while (polys.isNotEmpty()) {
            val poly = polys.removeFirstOrNull()
            poly?.let {
                val response = method(poly)
                if (response.isSuccessful()) {
                    sleepTime = defaultSleepTime
                } else if (response.tooManyRequests()) {
                    val headerSleep = response.headers().retryAfter()
                    sleepTime = headerSleep ?: (sleepTime * exponentialBackOff)
                    println("$poly Failed due to too many requests, waiting before retrying $sleepTime. There are ${polys.size + 1} left to place")
                    polys.add(0, poly)
                    sleep(sleepTime)
                }
            }
        }

    }

    fun place(polys: MutableList<CelestialPosition>) {
        handler(polys, api::addItem)
    }

    fun clear(polys: MutableList<CelestialPosition>){
        handler(polys, api::clearItem)
    }
}

class Challenge() {
    fun run() {
        val helper = NetworkApiHelper.createNetworkApiHelper()
        val items = helper.getLevelGoal()
        val placer = CelestialPlacer(helper)
        placer.place(items.toMutableList())
        if(helper.verifyResult()){
            println("Success the challenge is completed")
        }
    }
}


fun main() {
    Challenge().run()
}
