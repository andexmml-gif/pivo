
package com.pivo.app.core

object Constants {
    // Cloudinary Setup
    const val CLOUDINARY_URL = "https://api.cloudinary.com/v1_1/dplj9h9e6/auto/upload"
    const val CLOUDINARY_PRESET = "pivo_unsigned"

    // Cloudinary Folders
    const val F_POSTS   = "pivo_posts"
    const val F_REELS   = "pivo_reels"
    const val F_AVATARS = "pivo_avatars"
    const val F_CHAT    = "pivo_chat"
    const val F_VOICE   = "pivo_voice"

    // Firestore Collections
    const val COL_USERS        = "pivo_users"
    const val COL_POSTS        = "pivo_posts"
    const val COL_STORIES      = "pivo_stories"
    const val COL_CHATS        = "pivo_chats"
    const val COL_RESERVED     = "reserved_usernames"
    const val COL_VERIFY_REQS  = "verification_requests"
    const val DOC_LATEST_APP   = "app_config/latest_release"

    // Coins System
    const val COINS_POST = 25
    const val COINS_REEL = 75
    const val UPLOAD_COOLDOWN_MS = 10_000L
    const val DAILY_SPINS = 2

    // Protected Handles (VIP/Admin)
    val PROTECTED_HANDLES = setOf(
        "pivo", "pivo_official", "admin", "administrator",
        "support", "mod", "moderator", "security", "help",
        "official", "rahul"
    )
}
