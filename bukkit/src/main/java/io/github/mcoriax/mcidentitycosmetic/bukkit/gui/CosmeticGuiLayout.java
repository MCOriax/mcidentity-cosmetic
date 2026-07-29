package io.github.mcoriax.mcidentitycosmetic.bukkit.gui;

/**
 * The fixed layout of the cosmetic menu.
 *
 * <p>Kept apart from the rendering code so each inventory position is named
 * once. The menu is a single row: a close button, the skin, and the aura.</p>
 */
public final class CosmeticGuiLayout {

    /**
     * The menu size, in inventory slots.
     */
    public static final int SIZE = 9;

    /**
     * The menu title, also used to recognise the menu on click.
     */
    public static final String TITLE = "Cosmetic GUI";

    /**
     * The inventory slot holding the close button.
     */
    public static final int CLOSE_SLOT = 0;

    /**
     * The inventory slot showing the equipped skin.
     */
    public static final int SKIN_SLOT = 3;

    /**
     * The inventory slot showing the equipped aura.
     */
    public static final int AURA_SLOT = 5;

    private CosmeticGuiLayout() {
    }

    /**
     * Whether an inventory position is one of the two cosmetic slots.
     * @param inventorySlot The inventory slot clicked.
     * @return True when the position shows a cosmetic.
     */
    public static boolean isCosmeticSlot(int inventorySlot) {
        return inventorySlot == SKIN_SLOT || inventorySlot == AURA_SLOT;
    }
}
