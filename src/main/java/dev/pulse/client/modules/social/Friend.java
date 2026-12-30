package dev.pulse.client.modules.social;

import java.util.List;

/** One entry of the local friends list. */
public final class Friend {
    public final String name;
    public final String note;
    public final String category;
    public final boolean favorite;

    Friend(String name, String note, String category, boolean favorite) {
        this.name = name;
        this.note = note;
        this.category = category;
        this.favorite = favorite;
    }
}
