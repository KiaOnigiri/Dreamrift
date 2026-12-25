package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.deep.Post;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** A letter off the white plain: what somebody would have told somebody. The last of them is to oneself, and what is in it is true. */
public final class AddressedScreen extends Screen {
    private static final Identifier SHEET = DeepClient.picture("gui/deep_letter");
    private static final int WIDE = 180, HIGH = 200;
    private final List<Text> says = new ArrayList<>();

    public AddressedScreen(ItemStack letter) {
        super(letter.getName());
        int who = Post.who(letter);
        if (who != Post.SELF) {
            this.says.add(Text.translatable("letter.dreamrift.deep_addressed." + Math.max(0, who)));
            return;
        }
        // what one has done, as it was counted; of what one has not done nothing is said
        NbtCompound n = letter.getNbt();
        String key = "letter.dreamrift.deep_addressed.own.";
        this.says.add(Text.translatable(key + "to"));
        this.says.add(n.getInt("Slept") > 0 ? Text.translatable(key + "days", Math.max(1, n.getInt("Days")), n.getInt("Slept")) : Text.translatable(key + "days_only", Math.max(1, n.getInt("Days"))));
        if (n.getInt("Walked") > 0) {
            this.says.add(Text.translatable(key + "walked", n.getInt("Walked")));
        }
        this.says.add(n.getInt("Died") > 0 ? Text.translatable(key + "died", n.getInt("Died")) : Text.translatable(key + "alive"));
        if (n.getInt("Fish") + n.getInt("Bread") > 0) {
            this.says.add(Text.translatable(key + "ate", n.getInt("Bread"), n.getInt("Fish")));
        }
        if (n.getInt("Jumped") > 0) {
            this.says.add(Text.translatable(key + "jumped", n.getInt("Jumped")));
        }
        this.says.add(Text.translatable(key + "end"));
        this.says.add(Text.translatable(key + "you"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        int x = (this.width - WIDE) / 2, y = Math.max(2, (this.height - HIGH) / 2), many = this.says.stream().mapToInt(part -> this.textRenderer.wrapLines(part, WIDE - 44).size()).sum();
        // it begins under the postmark; and whoever has much to say writes closer
        boolean close = many * 10 + this.says.size() * 3 > HIGH - 60;
        int at = y + (close ? 38 : 43);
        context.drawTexture(SHEET, x, y, 0, 0.0F, 0.0F, WIDE, HIGH, 256, 256);
        for (Text part : this.says) {
            for (OrderedText o : this.textRenderer.wrapLines(part, WIDE - 44)) {
                if (at < y + HIGH - 14) {
                    context.drawText(this.textRenderer, o, x + 22, at, 0x3A3A52, false);
                }
                at += close ? 9 : 10;
            }
            at += close ? 2 : 3;
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        this.close();
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (this.client != null && this.client.options.inventoryKey.matchesKey(key, scan)) {
            this.close();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
