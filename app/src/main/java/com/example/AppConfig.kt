package com.example

/**
 * Centralized public app configuration for INNER ROOM.
 *
 * Firebase backend config is provisioned automatically in:
 *  - app/google-services.json
 *  - app/src/main/res/values/firebase_applet_config.xml
 *
 * Owner Admin Mode uses verified Google Sign-In matched against OWNER_EMAIL
 * and enforced server-side in firestore.rules (no hardcoded client PIN secrets).
 */
object AppConfig {
    const val APP_VERSION = "INNER ROOM v1.0"
    const val OWNER_EMAIL = "erikphiri2304@gmail.com"
    const val FIREBASE_RTDB_URL = "https://gen-lang-client-0290691950-default-rtdb.firebaseio.com"

    // Public founder feedback & contact links
    const val FEEDBACK_EMAIL = "erikphiri2304@gmail.com"
    const val FEEDBACK_WHATSAPP = "260973449283"
    const val WHATSAPP_FEEDBACK_URL =
        "https://wa.me/$FEEDBACK_WHATSAPP?text=INNER%20ROOM%20feedback%3A"
    const val EMAIL_FEEDBACK_URI =
        "mailto:$FEEDBACK_EMAIL?subject=INNER%20ROOM%20feedback"
    const val FACEBOOK_LINK = "https://www.facebook.com/Erikdutchman23"
}
