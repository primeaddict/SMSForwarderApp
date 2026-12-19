package ch.benlu.smsforwarderapp.data.model

/**
 * Where an incoming message was observed.
 */
enum class MessageSource {
    /** Delivered by Android's SMS_RECEIVED broadcast. */
    SMS,

    /** Read from a supported messaging app's notification (for example RCS in Google Messages). */
    NOTIFICATION
}
