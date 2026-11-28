package de.thm.mni.boardloggd_frontend

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform