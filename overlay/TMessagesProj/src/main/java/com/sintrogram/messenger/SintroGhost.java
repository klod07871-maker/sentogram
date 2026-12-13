package com.sintrogram.messenger;

import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_account;
import org.telegram.tgnet.tl.TL_stories;

/** Ghost mode: drops the requests that tell others what you are doing. */
public final class SintroGhost {
    private SintroGhost() {
    }

    /** Returns true when the request must not be sent. */
    public static boolean swallow(TLObject request) {
        if (request instanceof TLRPC.TL_messages_setTyping || request instanceof TLRPC.TL_messages_setEncryptedTyping) {
            return SintroConfig.get(SintroConfig.GHOST_TYPING);
        }
        if (request instanceof TLRPC.TL_messages_readHistory || request instanceof TLRPC.TL_channels_readHistory
                || request instanceof TLRPC.TL_messages_readDiscussion || request instanceof TLRPC.TL_messages_readEncryptedHistory
                || request instanceof TLRPC.TL_messages_readMessageContents || request instanceof TLRPC.TL_channels_readMessageContents) {
            return SintroConfig.get(SintroConfig.GHOST_READ);
        }
        if (request instanceof TL_stories.TL_stories_readStories) {
            return SintroConfig.get(SintroConfig.GHOST_STORIES);
        }
        if (request instanceof TL_account.updateStatus && SintroConfig.get(SintroConfig.GHOST_OFFLINE)) {
            ((TL_account.updateStatus) request).offline = true;
        }
        return false;
    }
}
