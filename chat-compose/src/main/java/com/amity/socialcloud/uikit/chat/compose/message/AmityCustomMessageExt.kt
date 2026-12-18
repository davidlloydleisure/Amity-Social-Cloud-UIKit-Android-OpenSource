package com.amity.socialcloud.uikit.chat.compose.message

import com.amity.socialcloud.sdk.model.chat.message.AmityMessage
import com.google.gson.JsonObject

/**
 * Reserved key a host app sets to tie several messages into one visual message.
 *
 * Read from a custom message's `data` or from any message's `metadata`, so a host can tag the
 * custom message it owns the payload of and a plain text message alike. Must match
 * `MessageModel.groupIdKey` in the iOS UIKit fork.
 */
const val AMITY_MESSAGE_GROUP_ID_KEY = "amityMessageGroupId"

/** Key of the text a custom message carries for clients that cannot draw its payload. */
private const val CUSTOM_MESSAGE_FALLBACK_TEXT_KEY = "text"

/** `data` payload of a custom message; `null` for every other message type. */
fun AmityMessage.customData(): JsonObject? =
    (getData() as? AmityMessage.Data.CUSTOM)?.getRawData()

/**
 * What the host app may draw a view for: the `data` of a custom message, or the `metadata` of a
 * text message. The latter lets a host attach a payload to an ordinary text message, which
 * clients that don't know the payload keep showing as plain text.
 */
fun AmityMessage.hostPayload(): JsonObject? =
    customData() ?: getMetadata()?.takeIf { getData() is AmityMessage.Data.TEXT }

/**
 * Text a custom message carries for clients that cannot draw its payload, or `null` when the
 * message is not a custom one or carries no text.
 */
fun AmityMessage.customFallbackText(): String? =
    (getData() as? AmityMessage.Data.CUSTOM)?.fallbackText()

/** Text this custom payload carries for clients that cannot draw it, or `null` when it has none. */
fun AmityMessage.Data.CUSTOM.fallbackText(): String? =
    getRawData()?.stringOrNull(CUSTOM_MESSAGE_FALLBACK_TEXT_KEY)?.takeIf { it.isNotBlank() }

/**
 * Identifier shared by messages the sender posted as one unit, or `null` for an ordinary
 * standalone message. The message list draws a run of these as a single message.
 */
fun AmityMessage.groupId(): String? =
    customData()?.stringOrNull(AMITY_MESSAGE_GROUP_ID_KEY)
        ?: getMetadata()?.stringOrNull(AMITY_MESSAGE_GROUP_ID_KEY)

/**
 * Whether [other] was posted by the same sender as part of the same group as this message.
 *
 * A deleted message leaves its group, so the survivors keep their own chrome rather than
 * losing the timestamp to a tombstone.
 */
fun AmityMessage.isGroupedWith(other: AmityMessage?): Boolean {
    if (other == null || isDeleted() || other.isDeleted()) return false
    if (getCreatorId() != other.getCreatorId()) return false
    val groupId = groupId() ?: return false
    return groupId == other.groupId()
}

private fun JsonObject.stringOrNull(key: String): String? =
    get(key)?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }?.asString
