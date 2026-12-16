package com.amity.socialcloud.uikit.chat.compose.message

import androidx.compose.runtime.Composable

/**
 * Where a host-supplied view for a custom message is drawn. Returned by
 * [AmityMessageBubbleBehavior.customMessagePresentation].
 */
sealed class AmityCustomMessagePresentation {

    abstract val content: @Composable () -> Unit

    /**
     * Drawn **above** the bubble and outside its chrome, so the host can style it as a card of
     * its own. The bubble underneath still renders the message's fallback text (`data.text`), so
     * the card and the text read as a single message and keep the usual bubble colours,
     * reactions, timestamp and long-press menu.
     */
    class Accessory(override val content: @Composable () -> Unit) : AmityCustomMessagePresentation()

    /**
     * Drawn **instead of** the bubble, with no bubble background and no long-press menu. The
     * fallback text is not rendered: it exists only for clients that cannot draw the payload,
     * and the words the member typed travel as a separate message grouped with this one
     * (see [AMITY_MESSAGE_GROUP_ID_KEY]).
     */
    class Replacement(override val content: @Composable () -> Unit) : AmityCustomMessagePresentation()
}
