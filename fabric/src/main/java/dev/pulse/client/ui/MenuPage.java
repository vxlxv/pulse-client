package dev.pulse.client.ui;

/** A page in the Pulse menu sidebar. Drawn every frame inside the given rectangle, which is already clipped. */
public interface MenuPage {
    String title();
    /** Lucide icon name. */
    String icon();
    void draw(Ui ui, float x, float y, float w, float h);
    /** Return false to leave the page out of the sidebar, e.g. while its module is off. */
    default boolean isAvailable() { return true; }
    /** Called when the page is shown. */
    default void onOpen() { }
    /** Called when the page or the menu closes. Release textures here. */
    default void onClose() { }
}
