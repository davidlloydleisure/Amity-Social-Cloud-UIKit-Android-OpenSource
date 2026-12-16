package com.amity.socialcloud.uikit.chat.compose.message

import android.content.Context
import com.google.gson.JsonObject

open class AmityMessageBubbleBehavior {

    /**
     * Lets the host app draw its own view for a custom message payload, and say where it goes.
     *
     * Called while the bubble is being composed, so a builder that formats or maps should
     * `remember` its result rather than redo the work per call.
     *
     * Returns `null` by default: the bubble then shows the payload's fallback `text`, so payloads
     * the app does not recognise keep rendering as plain text.
     *
     * @param data the custom message's `data` payload.
     * @param isCurrentUser `true` when the current user sent the message.
     */
    open fun customMessagePresentation(
        data: JsonObject,
        isCurrentUser: Boolean,
    ): AmityCustomMessagePresentation? = null

    /**
     * Tapping the sender avatar on a peer message bubble.
     *
     * Opens the full-screen avatar viewer by default; a user with no avatar is a no-op.
     * Override to do something else instead — the default does not run when you do.
     */
    open fun onAvatarTap(
        context: Context,
        userId: String,
        avatarUrl: String?,
    ) {
        if (avatarUrl.isNullOrBlank()) return
        context.startActivity(AmityAvatarFullScreenPageActivity.newIntent(context, avatarUrl))
    }

    /**
     * Tapping an @mention inside message text.
     *
     * No-op by default. A channel mention (@all) never reaches here; it carries no user.
     */
    open fun onMentionUserTap(
        context: Context,
        userId: String,
    ) {
        // Override to handle a mention tap
    }
}
