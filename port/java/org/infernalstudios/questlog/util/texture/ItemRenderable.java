// Modified for the unofficial Cozycraft Fabric 26.1.2 port of Questlog 3.6.0. See NOTICE.
package org.infernalstudios.questlog.util.texture;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.infernalstudios.questlog.Questlog;
import org.jetbrains.annotations.Nullable;

public class ItemRenderable implements Blittable {

    private final Identifier item;
    private ItemStack cachedStack;
    private boolean isResolved = false;

    public ItemRenderable(Identifier item) {
        this.item = item;
    }

    public ItemRenderable(ItemStack stack) {
        this.item = null;
        this.cachedStack = stack;
        this.isResolved = true;
    }

    @Nullable
    private ItemStack getItem() {
        if (!this.isResolved) {
            if (this.item != null) {
                Item item = BuiltInRegistries.ITEM.getValue(this.item);
                if (item != Items.AIR) {
                    this.cachedStack = item.getDefaultInstance();
                } else {
                    Questlog.LOGGER.warn("Item {} not found", this.item);
                }
            }
            this.isResolved = true;
        }

        return this.cachedStack;
    }

    @Override
    public int width() {
        return 16;
    }

    @Override
    public int height() {
        return 16;
    }

    @Override
    public void blit(GuiGraphicsExtractor ps, int x, int y) {
        ItemStack item = this.getItem();
        if (item == null) {
            return;
        }

        ps.item(item, x, y);
    }
}
