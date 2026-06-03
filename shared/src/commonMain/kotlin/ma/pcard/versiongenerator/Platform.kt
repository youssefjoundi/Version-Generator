package ma.pcard.versiongenerator

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform