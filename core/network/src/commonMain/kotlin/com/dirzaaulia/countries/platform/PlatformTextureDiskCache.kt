package com.dirzaaulia.countries.platform

expect fun readCachedPlanetTexture(filename: String): ByteArray?

expect fun writeCachedPlanetTexture(
    filename: String,
    bytes: ByteArray,
)
