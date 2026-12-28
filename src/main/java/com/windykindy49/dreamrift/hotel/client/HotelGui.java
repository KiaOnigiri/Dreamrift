package com.windykindy49.dreamrift.hotel.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelItems;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelScreens;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Rulebook;
import com.windykindy49.dreamrift.hotel.block.HotelDoorBlock;
import com.windykindy49.dreamrift.hotel.entity.SleeperEntity;
import com.windykindy49.dreamrift.hotel.room.Untrue;
import com.windykindy49.dreamrift.hotel.wing.GuestBook;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.BedPart;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

/** Everything of the hotel that is looked at on a screen: the desk, the machine, the lifts, the booklet, the guest book, and the board where numbers are made up. */
public final class HotelGui {
    private static final Identifier DESK = picture("desk"), MACHINE = picture("machine"), LIFT = picture("lift"), BUTTONS = picture("buttons"), RULES = picture("rules"), LEDGER = picture("ledger"),
        NUMBER = picture("number"), DIGITS = picture("digits"), NOTE = picture("note"), MARKS = Dreamrift.id("textures/gui/wing_marks.png");
    /** Ink on paper, a paler ink, gold on wood, red. */
    private static final int INK = 0x4A2C1C, PALE = 0x9A7E62, GILT = 0xF4DDA6, RED = 0x8E2230;

    private HotelGui() {
    }

    private static Identifier picture(String name) {
        return Dreamrift.id("textures/gui/hotel_" + name + ".png");
    }

    /** Somebody asleep in a bed of the hotel, for a page of the book: one looks down on them from the side. */
    public static void asleep(DrawContext c, int x, int y, float size, SleeperEntity who) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (who.owner() == null && client.player != null) {
            // (with the face of whoever reads)
            who.setOwner(client.player.getUuid(), client.player.getGameProfile().getName());
        }
        MatrixStack m = c.getMatrices();
        m.push();
        m.translate(x, y, 80.0F);
        m.multiplyPositionMatrix(new Matrix4f().scaling(size, -size, size));
        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(38.0F));
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(58.0F));
        m.translate(-0.5F, -0.45F, -1.0F);
        BlockState bed = HotelBlocks.BED.getDefaultState().with(BedBlock.FACING, Direction.NORTH);
        client.getBlockRenderManager().renderBlockAsEntity(bed.with(BedBlock.PART, BedPart.HEAD), m, c.getVertexConsumers(), LightmapTextureManager.MAX_LIGHT_COORDINATE, OverlayTexture.DEFAULT_UV);
        m.push();
        m.translate(0.0F, 0.0F, 1.0F);
        client.getBlockRenderManager().renderBlockAsEntity(bed.with(BedBlock.PART, BedPart.FOOT), m, c.getVertexConsumers(), LightmapTextureManager.MAX_LIGHT_COORDINATE, OverlayTexture.DEFAULT_UV);
        m.pop();
        long now = net.minecraft.util.Util.getMeasuringTimeMs();
        who.setYaw(Direction.NORTH.asRotation());
        // (it breathes, but breathes no letters out into the world)
        who.age = who.lastZ = (int)(now / 50L);
        client.getEntityRenderDispatcher().setRenderShadows(false);
        RenderSystem.runAsFancy(() -> client.getEntityRenderDispatcher().render(who, 0.5, 0.5625, 0.5, 0.0F, now % 50L / 50.0F, m, c.getVertexConsumers(), LightmapTextureManager.MAX_LIGHT_COORDINATE));
        client.getEntityRenderDispatcher().setRenderShadows(true);
        c.draw();
        m.pop();
    }

    /** A key drawn from one of our pictures: at rest, under the hand, not to be had, one below another; a key wider than its picture has its middle drawn on. */
    private static class Key extends ButtonWidget {
        private final Identifier picture;
        private final int u, v, wide, high;
        final SoundEvent sound;
        ItemStack stack = ItemStack.EMPTY;
        /** A little sign out of the picture of the desk, in place of words. */
        int[] sign;
        int ink = GILT;
        boolean lit;

        Key(Identifier picture, int u, int v, int wide, int high, int x, int y, int width, Text says, SoundEvent sound, Runnable does) {
            super(x, y, width, high, says, b -> does.run(), DEFAULT_NARRATION_SUPPLIER);
            this.picture = picture;
            this.u = u;
            this.v = v;
            this.wide = wide;
            this.high = high;
            this.sound = sound;
        }

        @Override
        protected void renderButton(DrawContext c, int mouseX, int mouseY, float delta) {
            int v = this.v + this.high * (!this.active ? 2 : this.isSelected() ? 1 : 0);
            this.back(c, v);
            TextRenderer font = MinecraftClient.getInstance().textRenderer;
            int x = this.getX(), y = this.getY();
            if (this.sign != null) {
                c.drawTexture(DESK, x + (this.width - this.sign[2]) / 2, y + (this.height - this.sign[3]) / 2, this.sign[0], this.sign[1], this.sign[2], this.sign[3], 512, 256);
            } else if (!this.stack.isEmpty()) {
                c.drawItem(this.stack, x + 2, y + (this.height - 16) / 2);
                c.drawItemInSlot(font, this.stack, x + 2, y + (this.height - 16) / 2);
                Words.line(c, font, this.getMessage(), x + this.width - 5, y + (this.height - 8) / 2, this.width - 22, 1, this.active ? this.ink : 0x8A7560, true);
            } else {
                Words.line(c, font, this.getMessage(), x + this.width / 2, y + (this.height - 8) / 2, this.width - 4, 0, this.active ? this.ink : 0x8A7560, true);
            }
        }

        void back(DrawContext c, int v) {
            int side = Math.min(6, this.wide / 2), x = this.getX(), y = this.getY();
            if (this.width == this.wide) {
                c.drawTexture(this.picture, x, y, this.u, v, this.width, this.height, this.across(), 256);
                return;
            }
            c.drawTexture(this.picture, x, y, this.u, v, side, this.height, this.across(), 256);
            for (int i = side; i < this.width - side; i += this.wide - 2 * side) {
                int n = Math.min(this.wide - 2 * side, this.width - side - i);
                c.drawTexture(this.picture, x + i, y, this.u + side, v, n, this.height, this.across(), 256);
            }
            c.drawTexture(this.picture, x + this.width - side, y, this.u + this.wide - side, v, side, this.height, this.across(), 256);
        }

        private int across() {
            return this.picture == DESK || this.picture == RULES || this.picture == LEDGER ? 512 : 256;
        }

        @Override
        public void playDownSound(SoundManager sounds) {
            sounds.play(PositionedSoundInstance.master(this.sound, 1.0F, 0.6F));
        }
    }

    /** A round button of a lift, which lights up. A number of three figures and more makes it longer. */
    private static class Round extends Key {
        private final int size;

        Round(Identifier picture, int u, int size, int step, int x, int y, Text says, SoundEvent sound, Runnable does) {
            super(picture, u, 0, size, step, x, y, wide(size, says), says, sound, does);
            this.size = size;
            this.height = size;
        }

        static int wide(int size, Text says) {
            return size + Math.max(0, MinecraftClient.getInstance().textRenderer.getWidth(says) - 12);
        }

        /** Where it begins that stands in the row `col` of so many, all of them about the middle of the plate. */
        static int from(int col, int columns, Text says) {
            return 66 + (col * 2 - columns + 1) * (columns == 2 ? 20 : 16) - wide(18, says) / 2;
        }

        @Override
        void back(DrawContext c, int v) {
        }

        @Override
        protected void renderButton(DrawContext c, int mouseX, int mouseY, float delta) {
            Identifier picture = this.size == 18 ? LIFT : BUTTONS;
            int x = this.getX(), y = this.getY(), half = this.size / 2, u = this.size == 18 ? 140 : 112, v = (this.lit ? 2 : this.isSelected() && this.active ? 1 : 0) * (this.size + 2);
            c.drawTexture(picture, x, y, u, v, half, this.size, 256, 256);
            for (int i = half; i < this.width - half; i++) {
                c.drawTexture(picture, x + i, y, u + half, v, 1, this.size, 256, 256);
            }
            c.drawTexture(picture, x + this.width - half, y, u + half, v, half, this.size, 256, 256);
            Words.line(c, MinecraftClient.getInstance().textRenderer, this.getMessage(), x + this.width / 2, y + (this.size - 8) / 2, this.width - 4, 0, this.lit ? 0x6A2C0A : 0x3A3A44, false);
        }
    }

    /** A screen behind which a guest and the house keep the same count of things. */
    private abstract static class Kept<T extends ScreenHandler> extends HandledScreen<T> {
        Kept(T handler, PlayerInventory inv, Text title) {
            super(handler, inv, title);
        }

        void press(int id) {
            if (this.client != null && this.client.interactionManager != null) {
                this.client.interactionManager.clickButton(this.handler.syncId, id);
            }
        }

        void tips(DrawContext c, int x, int y, int n, int color) {
            c.drawItem(new ItemStack(HotelItems.TIP), x, y);
            Words.line(c, this.textRenderer, Text.literal(Integer.toString(n)), x + 18, y + 5, 40, -1, color, color == GILT);
        }

        @Override
        public void render(DrawContext c, int mouseX, int mouseY, float delta) {
            this.renderBackground(c);
            super.render(c, mouseX, mouseY, delta);
            this.drawMouseoverTooltip(c, mouseX, mouseY);
        }
    }

    // ------------------------------------------------------------------------------------------------ the desk

    /** The Porter has turned the book round: the cloakroom, the parcels to the bed, what he sells, and the way home. */
    public static final class DeskScreen extends Kept<HotelScreens.Desk> {
        private static final int LEFT = HotelScreens.Desk.LEFT, MID = 176, RIGHT = HotelScreens.Desk.RIGHT, FOOT = 97;
        private Key lost, supper;

        public DeskScreen(HotelScreens.Desk handler, PlayerInventory inv, Text title) {
            super(handler, inv, title);
            this.backgroundWidth = LEFT + MID + RIGHT;
            this.backgroundHeight = 18 + handler.rows * 18 + FOOT;
            this.titleX = LEFT + 8;
            this.titleY = 6;
            this.playerInventoryTitleX = LEFT + 8;
            this.playerInventoryTitleY = 18 + handler.rows * 18 + 4;
        }

        @Override
        protected void init() {
            super.init();
            int y = this.y + 25;
            for (int i = 0; i < this.handler.offers.size(); i++) {
                HotelScreens.Offer o = this.handler.offers.get(i);
                final int id = HotelScreens.SOLD + i;
                Key k = new Key(DESK, 320, 0, 35, 20, this.x + 5 + i % 2 * 37, y + i / 2 * 21, 35, Text.literal(Integer.toString(o.price())), HotelSounds.TIPS, () -> this.press(id));
                k.stack = o.stack();
                k.setTooltip(Tooltip.of(o.stack().getName()));
                if (o.stack().isOf(HotelScreens.LATER_SIGN)) {
                    k.setTooltip(Tooltip.of(Text.translatable("screen.dreamrift.hotel_desk.later")));
                    // (it is sold a few times a night)
                    k.active = o.price() > 0;
                    if (!k.active) {
                        k.setMessage(Text.empty());
                    }
                }
                if (o.stack().isOf(HotelItems.SUPPER)) {
                    this.supper = k;
                    this.handledScreenTick();
                }
                this.addDrawableChild(k);
            }
            int goods = this.handler.offers.size();
            // the lost and found lies beside the last of the goods, and under them are those who can be called back
            this.lost = new Key(DESK, 414, 0, 17, 20, this.x + 5 + goods % 2 * 37, y + goods / 2 * 21, goods % 2 == 1 ? 35 : 17, Text.empty(), HotelSounds.SUITCASE_OPENS, () -> this.press(HotelScreens.LOST));
            y += (goods + 1) / 2 * 21 + 1;
            this.lost.sign = new int[]{460, 18, 12, 9};
            this.lost.active = !this.handler.lost.isEmpty();
            this.lost.setTooltip(Tooltip.of(this.handler.lost.isEmpty() ? Text.translatable("screen.dreamrift.hotel_desk.lost")
                : Text.translatable("screen.dreamrift.hotel_desk.lost").append(ScreenTexts.LINE_BREAK).append(Text.translatable("screen.dreamrift.hotel_desk.priced", this.handler.lost.get(0).getName(), HotelScreens.LOST_PRICE)
                    .formatted(Formatting.GRAY))));
            this.addDrawableChild(this.lost);
            for (int i = 0; i < Math.min(3, this.handler.away.size()); i++) {
                final int id = HotelScreens.CALL_BACK + i;
                Key k = new Key(DESK, 414, 0, 17, 20, this.x + (goods % 2 == 1 ? 5 : 23) + i * 18, y, 17, Text.empty(), HotelSounds.PHONE_RINGS, () -> this.press(id));
                k.sign = new int[]{476, 18, 12, 9};
                k.setTooltip(Tooltip.of(Text.translatable("screen.dreamrift.hotel_desk.priced", Text.translatable("screen.dreamrift.hotel_desk.back", this.handler.away.get(i)), HotelScreens.RECALL_PRICE)));
                this.addDrawableChild(k);
            }
            this.addDrawableChild(new Key(DESK, 360, 0, 50, 24, this.x + LEFT + MID + 4, this.y + this.backgroundHeight - 32, 50, Text.translatable("screen.dreamrift.hotel_desk.out"), HotelSounds.BELL, () -> this.press(HotelScreens.CHECK_OUT)));
            com.windykindy49.dreamrift.hotel.own.client.OwnGui.atDesk(this.x, this.y, this.backgroundHeight, this.handler.rows, b -> this.addDrawableChild(b));
        }

        @Override
        protected void handledScreenTick() {
            if (this.supper != null) {
                this.supper.active = !this.handler.supperComes();
            }
        }

        @Override
        protected void drawBackground(DrawContext c, float delta, int mouseX, int mouseY) {
            c.drawTexture(DESK, this.x, this.y, 0, 0, this.backgroundWidth, 18, 512, 256);
            for (int i = 0; i < this.handler.rows; i++) {
                c.drawTexture(DESK, this.x, this.y + 18 + i * 18, 0, 18, this.backgroundWidth, 18, 512, 256);
            }
            c.drawTexture(DESK, this.x, this.y + 18 + this.handler.rows * 18, 0, 36, this.backgroundWidth, FOOT, 512, 256);
            for (int i = 0; i < 3; i++) {
                c.drawTexture(DESK, this.x + LEFT + MID + 19, this.y + 29 + i * 22, 436, i < this.handler.parcels ? 0 : 20, 18, 18, 512, 256);
            }
        }

        @Override
        protected void drawForeground(DrawContext c, int mouseX, int mouseY) {
            Words.line(c, this.textRenderer, this.title, this.titleX, this.titleY, 60, -1, GILT, true);
            int left = this.handler.secondsLeft();
            Words.line(c, this.textRenderer, Text.translatable("screen.dreamrift.hotel_desk.dawn", String.format(java.util.Locale.ROOT, "%d:%02d", left / 60, left % 60)), LEFT + MID - 8, 6, 94, 1, left < 60 ? 0xFF9A80 : GILT, true);
            Words.line(c, this.textRenderer, this.playerInventoryTitle, this.playerInventoryTitleX, this.playerInventoryTitleY, 150, -1, INK, false);
            this.tips(c, 6, 5, this.handler.tips(), GILT);
            Words.line(c, this.textRenderer, Text.translatable("screen.dreamrift.hotel_desk.bed"), LEFT + MID + RIGHT / 2, 12, RIGHT - 4, 0, GILT, true);
        }
    }

    // ------------------------------------------------------------------------------------------------ the machine

    /** The drinks machine on a landing: three lit windows, a cup behind each. What is in them is told to whoever points at it. */
    public static final class MachineScreen extends Kept<HotelScreens.Machine> {
        public MachineScreen(HotelScreens.Machine handler, PlayerInventory inv, Text title) {
            super(handler, inv, title);
            this.backgroundWidth = 176;
            this.backgroundHeight = 122;
        }

        @Override
        protected void init() {
            super.init();
            for (int i = 0; i < this.handler.offers.size(); i++) {
                HotelScreens.Offer o = this.handler.offers.get(i);
                final int id = i;
                Key k = new Key(MACHINE, 176, 0, 48, 20, this.x + 12 + i * 52, this.y + 76, 48, Text.literal(Integer.toString(o.price())), HotelSounds.TIPS, () -> this.press(id));
                k.stack = new ItemStack(HotelItems.TIP);
                k.setTooltip(Tooltip.of(o.stack().getName()));
                this.addDrawableChild(k);
            }
        }

        @Override
        protected void drawBackground(DrawContext c, float delta, int mouseX, int mouseY) {
            c.drawTexture(MACHINE, this.x, this.y, 0, 0, this.backgroundWidth, this.backgroundHeight);
            for (int i = 0; i < this.handler.offers.size(); i++) {
                c.getMatrices().push();
                c.getMatrices().translate(this.x + 12 + i * 52 + 8, this.y + 21 + 9, 0.0F);
                c.getMatrices().scale(2.0F, 2.0F, 1.0F);
                c.drawItem(this.handler.offers.get(i).stack(), 0, 0);
                c.getMatrices().pop();
            }
        }

        @Override
        protected void drawForeground(DrawContext c, int mouseX, int mouseY) {
            Words.line(c, this.textRenderer, this.title, this.backgroundWidth / 2, 7, 150, 0, GILT, true);
            this.tips(c, 73, 99, this.handler.tips(), GILT);
        }

        @Override
        protected void drawMouseoverTooltip(DrawContext c, int mouseX, int mouseY) {
            super.drawMouseoverTooltip(c, mouseX, mouseY);
            int i = Math.floorDiv(mouseX - this.x - 12, 52);
            if (i >= 0 && i < this.handler.offers.size() && mouseX - this.x - 12 - i * 52 < 48 && mouseY >= this.y + 21 && mouseY < this.y + 69) {
                c.drawItemTooltip(this.textRenderer, this.handler.offers.get(i).stack(), mouseX, mouseY);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ the lift

    /** The Liftman asks which floor. The highest is above, the lobby below, as in any lift. One column of buttons has the names of the landings beside it, two are named when one points at them. */
    public static final class LiftScreen extends Kept<HotelScreens.Lift> {
        private static final int FOOT = 28;
        /** Beyond the hundredth number the landings no longer go on one board: each hundred has a board of its own. */
        private final int boards;
        private int board, first, floors, columns, rows;

        public LiftScreen(HotelScreens.Lift handler, PlayerInventory inv, Text title) {
            super(handler, inv, title);
            this.boards = Math.max(1, (handler.highest + 99) / 100);
            this.board = this.boards - 1;
            this.lay();
        }

        private void lay() {
            this.first = this.board == 0 ? 0 : this.board * 10 + 1;
            this.floors = Math.min(this.handler.highest / 10, this.board * 10 + 10) - this.first + 1;
            this.columns = (this.floors + 5) / 6;
            this.rows = (this.floors + this.columns - 1) / this.columns;
            this.backgroundWidth = 132;
            this.backgroundHeight = 30 + this.rows * 24 + FOOT;
        }

        private void turn(int by) {
            this.board = Math.max(0, Math.min(this.boards - 1, this.board + by));
            this.lay();
            this.clearAndInit();
        }

        @Override
        protected void init() {
            super.init();
            for (int i = 0; i < this.floors; i++) {
                final int id = this.first + i;
                int col = i / this.rows, row = this.rows - 1 - i % this.rows;
                Text says = Text.literal(id == 0 ? "L" : Integer.toString(id * 10));
                Round k = new Round(LIFT, 140, 18, 20, this.x + (this.columns == 1 ? 13 : Round.from(col, this.columns, says)), this.y + 30 + row * 24 + 2, says, HotelSounds.LAMP_CLICK, () -> this.ride(id));
                k.lit = id * 10 == this.handler.here;
                k.active = !k.lit;
                if (this.columns > 1) {
                    k.setTooltip(Tooltip.of(landing(id * 10)));
                }
                this.addDrawableChild(k);
            }
            if (this.boards > 1) {
                for (int d : new int[]{-1, 1}) {
                    Round k = new Round(LIFT, 140, 18, 20, d < 0 ? this.x + 8 : this.x + 106, this.y + 7, Text.literal(d < 0 ? "<" : ">"), HotelSounds.LAMP_CLICK, () -> this.turn(d));
                    k.active = this.board + d >= 0 && this.board + d < this.boards;
                    this.addDrawableChild(k);
                }
            }
        }

        private static Text landing(int number) {
            return number == 0 ? Text.translatable("screen.dreamrift.hotel_lift.lobby") : Text.translatable("screen.dreamrift.hotel_lift.landing", number);
        }

        /** The wheel goes up and down as the lift does. */
        @Override
        public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
            if (this.boards > 1 && amount != 0.0) {
                int was = this.board;
                this.turn(amount > 0.0 ? 1 : -1);
                if (this.board != was) {
                    this.client.getSoundManager().play(net.minecraft.client.sound.PositionedSoundInstance.master(HotelSounds.LAMP_CLICK, 1.0F));
                }
                return true;
            }
            return super.mouseScrolled(mouseX, mouseY, amount);
        }

        private void ride(int id) {
            if (id < 100) {
                this.press(id);
            } else {
                // (the game itself has no more than a byte for a button)
                net.minecraft.network.PacketByteBuf buf = net.fabricmc.fabric.api.networking.v1.PacketByteBufs.create();
                buf.writeVarInt(id * 10);
                net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(com.windykindy49.dreamrift.hotel.wing.WingNet.LIFT, buf);
            }
        }

        @Override
        protected void drawBackground(DrawContext c, float delta, int mouseX, int mouseY) {
            c.drawTexture(LIFT, this.x, this.y, 0, 0, 132, 30);
            for (int i = 0; i < this.rows; i++) {
                c.drawTexture(LIFT, this.x, this.y + 30 + i * 24, 0, 30, 132, 24);
            }
            c.drawTexture(LIFT, this.x, this.y + 30 + this.rows * 24, 0, 92 - FOOT, 132, FOOT);
        }

        @Override
        protected void drawForeground(DrawContext c, int mouseX, int mouseY) {
            Words.line(c, this.textRenderer, this.boards > 1 ? Text.literal(this.board * 100 + 1 + "–" + (this.board + 1) * 100) : this.title, 66, 14, this.boards > 1 ? 74 : 106, 0, INK, false);
            for (int i = 0; this.columns == 1 && i < this.floors; i++) {
                int n = (this.first + i) * 10;
                Words.line(c, this.textRenderer, landing(n), 36, 30 + (this.rows - 1 - i) * 24 + 7, 84, -1, n == this.handler.here ? RED : INK, false);
            }
            this.tips(c, 52, 30 + this.rows * 24 + 3, this.handler.tips(), INK);
        }
    }

    // ------------------------------------------------------------------------------------------------ a bellhop is sent for

    /** The pigeon-holes of the cloakroom, seen from another dream. What is pointed at is brought. */
    public static final class CallScreen extends Kept<HotelScreens.Call> {
        public CallScreen(HotelScreens.Call handler, PlayerInventory inv, Text title) {
            super(handler, inv, title);
            this.backgroundWidth = 176;
            this.backgroundHeight = 18 + handler.rows * 18 + 6;
        }

        @Override
        protected void drawBackground(DrawContext c, float delta, int mouseX, int mouseY) {
            int u = HotelScreens.Desk.LEFT;
            c.drawTexture(DESK, this.x, this.y, u, 0, 176, 18, 512, 256);
            for (int i = 0; i < this.handler.rows; i++) {
                c.drawTexture(DESK, this.x, this.y + 18 + i * 18, u, 18, 176, 18, 512, 256);
            }
            c.drawTexture(DESK, this.x, this.y + 18 + this.handler.rows * 18, u, 127, 176, 6, 512, 256);
        }

        @Override
        protected void drawForeground(DrawContext c, int mouseX, int mouseY) {
            Words.line(c, this.textRenderer, this.title, 8, 6, 160, -1, GILT, true);
        }
    }

    // ------------------------------------------------------------------------------------------------ a number of brass

    /** The board on which the number of a door is made up out of digits. */
    public static final class NumberScreen extends Screen {
        private final BlockPos pos;
        private final String was;
        private String number;
        private int left, top, age;

        /** Whether the digits are not to stay on the plate, but are dialled. */
        private final boolean dials;

        public NumberScreen(BlockPos pos, String was) {
            this(pos, was, false);
        }

        private NumberScreen(BlockPos pos, String was, boolean dials) {
            super(dials ? HotelBlocks.PHONE.getName() : HotelItems.DIGIT.getName());
            this.pos = pos;
            this.was = was;
            this.number = was;
            this.dials = dials;
        }

        /** The handset is off its hook. */
        public static NumberScreen dial(BlockPos set) {
            return new NumberScreen(set, "", true);
        }

        @Override
        protected void init() {
            this.left = (this.width - 176) / 2;
            this.top = (this.height - 128) / 2;
            this.addDrawableChild(new Key(DESK, 360, 0, 50, 24, this.left, this.top + 107, 87, Text.translatable(this.dials ? "screen.dreamrift.hotel_dial.done" : "screen.dreamrift.hotel_number.done"), this.dials ? HotelSounds.PHONE_PICKED : HotelSounds.KEYS, () -> this.done(this.number)));
            this.addDrawableChild(new Key(DESK, 360, 0, 50, 24, this.left + 89, this.top + 107, 87, Text.translatable(this.dials ? "screen.dreamrift.hotel_dial.none" : "screen.dreamrift.hotel_number.none"), this.dials ? HotelSounds.PHONE_PICKED : HotelSounds.KEYS, () -> this.done("")));
        }

        private void done(String number) {
            if (this.dials) {
                if (!number.isEmpty()) {
                    PacketByteBuf buf = PacketByteBufs.create();
                    buf.writeBlockPos(this.pos);
                    buf.writeString(number, 8);
                    ClientPlayNetworking.send(HotelNet.DIAL, buf);
                }
                this.close();
                return;
            }
            if (!number.equals(this.was)) {
                PacketByteBuf buf = PacketByteBufs.create();
                buf.writeBlockPos(this.pos);
                buf.writeString(number, 8);
                ClientPlayNetworking.send(HotelNet.NUMBER_SET, buf);
            }
            this.close();
        }

        private void add(char c) {
            if (c >= '0' && c <= '9' && this.number.length() < HotelDoorBlock.LONGEST) {
                this.number += c;
                this.client.getSoundManager().play(PositionedSoundInstance.master(this.dials ? HotelSounds.PHONE_DIALS : HotelSounds.TIPS, this.dials ? 0.94F + (c - '0') * 0.012F : 1.2F, this.dials ? 0.7F : 0.4F));
            }
        }

        @Override
        public void tick() {
            this.age++;
        }

        @Override
        public boolean charTyped(char c, int modifiers) {
            this.add(c);
            return true;
        }

        @Override
        public boolean keyPressed(int key, int scan, int modifiers) {
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                this.done(this.number);
                return true;
            }
            if (key == GLFW.GLFW_KEY_BACKSPACE && !this.number.isEmpty()) {
                this.number = this.number.substring(0, this.number.length() - 1);
                return true;
            }
            return super.keyPressed(key, scan, modifiers);
        }

        /** The tray: which digit lies under this point, or -1. */
        private int tray(double x, double y) {
            int i = MathHelper.floor((x - this.left - 13) / 15.0);
            return y >= this.top + 74 && y < this.top + 94 && i >= 0 && i < 10 ? i : -1;
        }

        @Override
        public boolean mouseClicked(double x, double y, int button) {
            int d = this.tray(x, y);
            if (d >= 0) {
                this.add((char)('0' + d));
                return true;
            }
            return super.mouseClicked(x, y, button);
        }

        @Override
        public boolean shouldPause() {
            return false;
        }

        @Override
        public void render(DrawContext c, int mouseX, int mouseY, float delta) {
            this.renderBackground(c);
            c.drawTexture(NUMBER, this.left, this.top, 0.0F, 0.0F, 176, 104, 256, 128);
            Words.line(c, this.textRenderer, this.title, this.left + 88, this.top + 11, 150, 0, GILT, true);
            RenderSystem.enableBlend();
            int n = this.number.length(), shown = Math.min(HotelDoorBlock.LONGEST, n + (n < HotelDoorBlock.LONGEST ? 1 : 0));
            c.getMatrices().push();
            c.getMatrices().translate(this.left + 88, this.top + 33, 0.0F);
            c.getMatrices().scale(3.0F, 3.0F, 1.0F);
            int x0 = -(shown * 6 - 1) / 2;
            // each throws a little shadow on the plate
            c.setShaderColor(0.25F, 0.12F, 0.02F, 0.45F);
            c.getMatrices().push();
            c.getMatrices().translate(1.0F / 3.0F, 1.0F / 3.0F, 0.0F);
            HotelEyes.digits(c, this.number, 2, x0, 0);
            c.getMatrices().pop();
            c.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            HotelEyes.digits(c, this.number, 0, x0, 0);
            if (n < HotelDoorBlock.LONGEST && this.age / 8 % 2 == 0) {
                c.fill(x0 + n * 6, 7, x0 + n * 6 + 5, 8, 0xB0301A08);
            }
            c.getMatrices().pop();
            int over = this.tray(mouseX, mouseY);
            for (int i = 0; i < 10; i++) {
                c.getMatrices().push();
                c.getMatrices().translate(this.left + 13 + i * 15 + 2, this.top + 76 - (over == i ? 1 : 0), 0.0F);
                c.getMatrices().scale(2.0F, 2.0F, 1.0F);
                HotelEyes.digits(c, Integer.toString(i), 0, 0, 0);
                c.getMatrices().pop();
            }
            super.render(c, mouseX, mouseY, delta);
        }
    }

    // ------------------------------------------------------------------------------------------------ paper

    /** A book lying open: two pages, and leaves to turn. */
    private abstract static class Opened extends Screen {
        static final int W = 292, H = 180;
        private final Identifier picture;
        int left, top, spread;

        Opened(Text title, Identifier picture) {
            super(title);
            this.picture = picture;
        }

        abstract int spreads();

        abstract void page(DrawContext c, int page, int x, int y);

        int foot() {
            return 0;
        }

        /** How far down the corners are by which a leaf is turned. */
        int corners() {
            return 156;
        }

        @Override
        protected void init() {
            this.left = (this.width - W) / 2;
            this.top = Math.max(2, (this.height - H - this.foot()) / 2);
        }

        /** 0 for the leaf back, 1 for the leaf on, -1 for neither. */
        private int leaf(double x, double y) {
            if (y < this.top + this.corners() - 3 || y > this.top + this.corners() + 11) {
                return -1;
            }
            return this.spread > 0 && x >= this.left + 18 && x < this.left + 36 ? 0 : this.spread < this.spreads() - 1 && x >= this.left + W - 36 && x < this.left + W - 18 ? 1 : -1;
        }

        private void turn(int by) {
            int to = MathHelper.clamp(this.spread + by, 0, this.spreads() - 1);
            if (to != this.spread) {
                this.spread = to;
                HotelEyes.rustle(this.client);
            }
        }

        @Override
        public boolean mouseClicked(double x, double y, int button) {
            int l = this.leaf(x, y);
            if (l >= 0) {
                this.turn(l == 0 ? -1 : 1);
                return true;
            }
            return super.mouseClicked(x, y, button);
        }

        @Override
        public boolean mouseScrolled(double x, double y, double by) {
            this.turn(by > 0.0 ? -1 : 1);
            return true;
        }

        @Override
        public boolean keyPressed(int key, int scan, int modifiers) {
            if (!(this.getFocused() instanceof TextFieldWidget f && f.isFocused())) {
                if (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_PAGE_UP) {
                    this.turn(-1);
                    return true;
                }
                if (key == GLFW.GLFW_KEY_RIGHT || key == GLFW.GLFW_KEY_PAGE_DOWN) {
                    this.turn(1);
                    return true;
                }
                if (this.client.options.inventoryKey.matchesKey(key, scan)) {
                    this.close();
                    return true;
                }
            }
            return super.keyPressed(key, scan, modifiers);
        }

        @Override
        public boolean shouldPause() {
            return false;
        }

        @Override
        public void render(DrawContext c, int mouseX, int mouseY, float delta) {
            this.renderBackground(c);
            c.drawTexture(this.picture, this.left, this.top, 0.0F, 0.0F, W, H, 512, 256);
            this.page(c, this.spread * 2, this.left + 12, this.top + 10);
            this.page(c, this.spread * 2 + 1, this.left + 152, this.top + 10);
            int over = this.leaf(mouseX, mouseY);
            if (this.spread > 0) {
                c.drawTexture(this.picture, this.left + 21, this.top + this.corners(), 300.0F, over == 0 ? 11.0F : 0.0F, 12, 9, 512, 256);
            }
            if (this.spread < this.spreads() - 1) {
                c.drawTexture(this.picture, this.left + W - 33, this.top + this.corners(), 314.0F, over == 1 ? 11.0F : 0.0F, 12, 9, 512, 256);
            }
            super.render(c, mouseX, mouseY, delta);
        }
    }

    /** "House rules": those of its lines whose rule has been met. */
    public static final class RulesScreen extends Opened {
        private final List<String> rules;
        /** By page: lines of text with how far down they stand and what colour they are. */
        private final List<List<Line>> pages = new ArrayList<>();

        private record Line(OrderedText text, int x, int y, int color) {
        }

        public RulesScreen(List<String> rules) {
            super(Text.translatable("screen.dreamrift.hotel_rules"), RULES);
            this.rules = rules;
        }

        /** The number a rule bears. */
        private static String number(String rule) {
            for (int i = 0; i < Rulebook.LINES.length; i++) {
                if (Rulebook.LINES[i].equals(rule)) {
                    return Integer.toString(i + 1);
                }
            }
            return "";
        }

        @Override
        protected void init() {
            super.init();
            this.pages.clear();
            List<Line> page = new ArrayList<>();
            int y = 44;
            for (String r : this.rules) {
                List<OrderedText> lines = this.textRenderer.wrapLines(Text.translatable("hotel.dreamrift.rule." + r), 98);
                int tall = lines.size() * 9 + 6;
                if (y + tall > 144) {
                    this.pages.add(page);
                    page = new ArrayList<>();
                    y = 10;
                }
                OrderedText number = Text.literal(number(r)).formatted(Formatting.BOLD).asOrderedText();
                page.add(new Line(number, 20 - this.textRenderer.getWidth(number), y, RED));
                for (OrderedText l : lines) {
                    page.add(new Line(l, 23, y, INK));
                    y += 9;
                }
                y += 6;
            }
            this.pages.add(page);
            this.spread = Math.min(this.spread, this.spreads() - 1);
        }

        @Override
        int spreads() {
            return (this.pages.size() + 1) / 2;
        }

        @Override
        void page(DrawContext c, int page, int x, int y) {
            if (page == 0) {
                c.drawTexture(RULES, x + 56, y + 6, 330.0F, 40.0F, 16, 14, 512, 256);
                Words.line(c, this.textRenderer, this.title, x + 64, y + 25, 110, 0, RED, false);
                c.fill(x + 34, y + 36, x + 94, y + 37, 0xFFC9A28A);
            }
            if (page < this.pages.size()) {
                for (Line l : this.pages.get(page)) {
                    c.drawText(this.textRenderer, l.text, x + l.x, y + l.y, l.color, false);
                }
            }
        }
    }

    /** A card with a few words on it, held up to the light: whatever is pressed, it is put down again. */
    public static final class NoteScreen extends Screen {
        private static final int W = 176, H = 124, FOLD = 62;
        private final int words;
        private List<OrderedText> lines = List.of();

        public NoteScreen(int words) {
            super(Text.translatable("block.dreamrift.hotel_note"));
            this.words = words;
        }

        @Override
        protected void init() {
            this.lines = this.textRenderer.wrapLines(Text.translatable("hotel.dreamrift.note." + this.words), 142);
        }

        @Override
        public boolean mouseClicked(double x, double y, int button) {
            this.close();
            return true;
        }

        @Override
        public boolean keyPressed(int key, int scan, int modifiers) {
            this.close();
            return true;
        }

        @Override
        public void close() {
            HotelEyes.rustle(this.client);
            super.close();
        }

        @Override
        public boolean shouldPause() {
            return false;
        }

        @Override
        public void render(DrawContext c, int mouseX, int mouseY, float delta) {
            this.renderBackground(c);
            int left = (this.width - W) / 2, top = Math.max(2, (this.height - H) / 2);
            c.drawTexture(NOTE, left, top, 0.0F, 0.0F, W, H, 256, 128);
            // (each has its own little sign above the words)
            int sign = Math.floorMod(this.words, 12);
            c.drawTexture(NOTE, left + W / 2 - 12, top + 11, 180.0F + sign % 3 * 25, sign / 3 * 25.0F, 24, 24, 256, 128);
            int step = this.lines.size() > 5 ? 9 : 10, y = 38 + Math.max(0, (58 - this.lines.size() * step) / 2);
            // (the card is folded across the middle, and the fold goes between two lines: through one of them it looks as if that had been crossed out)
            int over = Math.floorMod(FOLD - 8 - y, step);
            y += top + (over * 2 <= step ? over : over - step);
            for (OrderedText l : this.lines) {
                c.drawText(this.textRenderer, l, left + (W - this.textRenderer.getWidth(l)) / 2, y, INK, false);
                y += step;
            }
            Words.line(c, this.textRenderer, Text.translatable("hotel.dreamrift.note.from").formatted(Formatting.ITALIC), left + W - 17, top + H - 23, 120, 1, PALE, false);
            super.render(c, mouseX, mouseY, delta);
        }
    }

    /** One guest on a list of the farthest: on what place, how far, and what stands beside their name (see {@link GuestBook}). */
    public record Far(int place, String name, int how, int marks) {
    }

    /** One guest who has written something into the guest book. */
    public record Entry(String name, int best, int marks, long day, String words) {
    }

    /** The guest book: on the first leaves who has been farthest, ever and in one night, on those after them what the guests have to say. */
    public static final class LedgerScreen extends Opened {
        /** How wide a page is and how far down it is written on; the lines it is ruled with, those of blue and the red one beside the numbers. */
        private static final int PAGE = 128, DEEP = 134, BLUE_LINE = 0x8C799CBD, RED_LINE = 0x73B14243;
        private final List<Far> ever, night;
        private final List<Entry> entries;
        /** What the guests have to say, by pages. */
        private final List<List<Said>> said = new ArrayList<>();
        private final String was;
        private TextFieldWidget field;

        /** The words of one guest as they stand on a page: from where on, how much room they take, and whether the day goes under them or at the end of the last line. */
        private record Said(Entry by, List<OrderedText> lines, Text day, boolean under, int y, int tall) {
        }

        public LedgerScreen(String own, List<Far> ever, List<Far> night, List<Entry> entries) {
            super(Text.translatable("screen.dreamrift.hotel_book"), LEDGER);
            this.was = own;
            this.ever = ever;
            this.night = night;
            this.entries = entries;
        }

        @Override
        int foot() {
            return 26;
        }

        /** (under the last of its lines) */
        @Override
        int corners() {
            return 162;
        }

        @Override
        protected void init() {
            super.init();
            String typed = this.field == null ? this.was : this.field.getText();
            this.field = new TextFieldWidget(this.textRenderer, this.left + 1, this.top + H + 4, 202, 20, Text.translatable("screen.dreamrift.hotel_book.words"));
            this.field.setMaxLength(GuestBook.LETTERS);
            this.field.setText(typed);
            this.field.setPlaceholder(Text.translatable("screen.dreamrift.hotel_book.words").formatted(Formatting.DARK_GRAY));
            this.addDrawableChild(this.field);
            this.addDrawableChild(new Key(DESK, 360, 0, 50, 24, this.left + 206, this.top + H + 2, 85, Text.translatable("screen.dreamrift.hotel_book.sign"), SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, this::sign));
            this.said.clear();
            int y = DEEP;
            for (Entry e : this.entries) {
                List<OrderedText> lines = this.textRenderer.wrapLines(Text.literal(e.words()), PAGE - 4);
                Text day = Text.translatable("screen.dreamrift.hotel_book.day", e.day());
                boolean under = lines.isEmpty() || this.textRenderer.getWidth(lines.get(lines.size() - 1)) + 8 + this.textRenderer.getWidth(day) > PAGE - 4;
                int tall = 18 + (lines.size() + (under ? 1 : 0)) * 9;
                if (y + tall > DEEP) {
                    this.said.add(new ArrayList<>());
                    y = 0;
                }
                this.said.get(this.said.size() - 1).add(new Said(e, lines, day, under, y, tall));
                y += tall;
            }
            this.spread = Math.min(this.spread, this.spreads() - 1);
        }

        private void sign() {
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeString(this.field.getText().strip());
            ClientPlayNetworking.send(HotelNet.WORDS, buf);
            this.close();
        }

        @Override
        public void tick() {
            this.field.tick();
        }

        @Override
        int spreads() {
            return 1 + (this.said.size() + 1) / 2;
        }

        @Override
        void page(DrawContext c, int page, int x, int y) {
            if (page < 2) {
                this.farthest(c, page == 0 ? this.ever : this.night, Text.translatable("screen.dreamrift.hotel_book." + (page == 0 ? "ever" : "night")), page == 0 ? Text.literal("№") : Text.translatable("screen.dreamrift.hotel_book.rooms"), x, y);
                return;
            }
            this.head(c, Text.translatable("screen.dreamrift.hotel_book.said"), Text.literal("№"), x, y);
            if (page - 2 >= this.said.size()) {
                return;
            }
            for (Said s : this.said.get(page - 2)) {
                int row = y + 17 + s.y;
                this.name(c, Text.literal(s.by.name()), s.by.marks(), x + 2, row, 94);
                Words.line(c, this.textRenderer, Text.literal(s.by.best() > 0 ? Integer.toString(s.by.best()) : "–"), x + 113, row, 26, 0, INK, false);
                row += 2;
                for (OrderedText l : s.lines) {
                    c.drawText(this.textRenderer, l, x + 2, row += 9, 0x6E4C36, false);
                }
                c.drawText(this.textRenderer, s.day, x + PAGE - 2 - this.textRenderer.getWidth(s.day), s.under ? row + 9 : row, PALE, false);
                c.fill(x, y + 12 + s.y + s.tall, x + PAGE, y + 13 + s.y + s.tall, BLUE_LINE);
            }
        }

        private void head(DrawContext c, Text of, Text what, int x, int y) {
            Words.line(c, this.textRenderer, of, x + 2, y, 94, -1, RED, false);
            Words.line(c, this.textRenderer, what, x + 113, y, 29, 0, RED, false);
        }

        private void farthest(DrawContext c, List<Far> of, Text title, Text what, int x, int y) {
            this.head(c, title, what, x, y);
            for (int i = 0; i < GuestBook.LINES; i++) {
                c.fill(x, y + 30 + i * 17, x + PAGE, y + 31 + i * 17, BLUE_LINE);
            }
            c.fill(x + 98, y + 14, x + 99, y + 154, RED_LINE);
            for (int i = 0; i < of.size(); i++) {
                Far f = of.get(i);
                int row = y + 20 + i * 17;
                // (whoever reads may stand far down the list)
                Words.line(c, this.textRenderer, Text.literal(f.place() < 100 ? f.place() + "." : Integer.toString(f.place())), x + 15, row, 18, 1, f.place() == 1 ? RED : INK, false);
                this.name(c, Text.literal(f.name()), f.marks(), x + 18, row, 78);
                Words.line(c, this.textRenderer, Text.literal(Integer.toString(f.how())).formatted(f.place() == 1 ? Formatting.BOLD : Formatting.RESET), x + 113, row, 29, 0, f.place() == 1 ? RED : INK, false);
            }
        }

        /** A name, underlined for whoever reads, and what stands beside it. */
        private void name(DrawContext c, Text name, int marks, int x, int row, int room) {
            room -= ((marks & GuestBook.STOPPED) != 0 ? 10 : 0) + ((marks & GuestBook.THIRTEEN) != 0 ? 10 : 0);
            int wide = Math.min(room, this.textRenderer.getWidth(name));
            Words.line(c, this.textRenderer, name, x, row, room, -1, INK, false);
            if ((marks & GuestBook.OWN) != 0) {
                c.fill(x, row + 8, x + wide, row + 9, 0xFFA8322A);
            }
            int at = x + 2 + wide;
            for (int sign : new int[]{GuestBook.STOPPED, GuestBook.THIRTEEN}) {
                if ((marks & sign) != 0) {
                    c.drawTexture(MARKS, at, row - 1, sign == GuestBook.STOPPED ? 0.0F : 9.0F, 0.0F, 9, 9, 32, 16);
                    at += 10;
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ the lift that goes elsewhere

    // ------------------------------------------------------------------------------------------------ a lift of one's own

    /** The same plate, with a button for every floor the shaft has: from the lowest at the foot of it to the highest. The name of each landing is written beside it, or told on pointing where there is
     * more than one column of them. */
    public static final class FloorsScreen extends Screen {
        private final BlockPos panel;
        private final List<String> names;
        private final int here, columns, rows, wide, high;
        private int left, top;

        public FloorsScreen(BlockPos panel, List<String> names, int here) {
            super(Text.translatable("screen.dreamrift.hotel_lift"));
            this.panel = panel;
            this.names = names;
            this.here = here;
            this.columns = Math.min(3, (names.size() + 7) / 8);
            this.rows = Math.max(1, (names.size() + this.columns - 1) / this.columns);
            this.wide = 132;
            this.high = 30 + this.rows * 24 + 12;
        }

        @Override
        protected void init() {
            this.left = (this.width - this.wide) / 2;
            this.top = Math.max(1, (this.height - this.high) / 2);
            for (int i = 0; i < this.names.size(); i++) {
                final int id = i;
                int col = i / this.rows, row = this.rows - 1 - i % this.rows;
                Text says = Text.literal(Integer.toString(i + 1));
                Round k = new Round(LIFT, 140, 18, 20, this.left + (this.columns == 1 ? 13 : Round.from(col, this.columns, says)), this.top + 32 + row * 24, says, HotelSounds.LAMP_CLICK, () -> this.press(id));
                k.lit = i == this.here;
                k.active = !k.lit;
                if (this.columns > 1) {
                    k.setTooltip(Tooltip.of(this.landing(i)));
                }
                this.addDrawableChild(k);
            }
        }

        private Text landing(int floor) {
            String name = this.names.get(floor);
            return name.isEmpty() ? Text.translatable("screen.dreamrift.hotel_floors.floor", floor + 1) : Text.literal(name);
        }

        private void press(int floor) {
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeBlockPos(this.panel);
            buf.writeVarInt(floor);
            ClientPlayNetworking.send(HotelNet.RIDE, buf);
            this.close();
        }

        /** The digits of the keyboard are buttons too. */
        @Override
        public boolean charTyped(char c, int modifiers) {
            int i = c - '1';
            if (i >= 0 && i < Math.min(9, this.names.size()) && i != this.here) {
                this.client.getSoundManager().play(PositionedSoundInstance.master(HotelSounds.LAMP_CLICK, 1.0F));
                this.press(i);
                return true;
            }
            return super.charTyped(c, modifiers);
        }

        @Override
        public boolean shouldPause() {
            return false;
        }

        @Override
        public void render(DrawContext c, int mouseX, int mouseY, float delta) {
            this.renderBackground(c);
            c.drawTexture(LIFT, this.left, this.top, 0, 0, this.wide, 30);
            for (int i = 0; i < this.rows; i++) {
                c.drawTexture(LIFT, this.left, this.top + 30 + i * 24, 0, 30, this.wide, 24);
            }
            c.drawTexture(LIFT, this.left, this.top + 30 + this.rows * 24, 0, 80, this.wide, 12);
            Words.line(c, this.textRenderer, this.title, this.left + 66, this.top + 14, 106, 0, INK, false);
            for (int i = 0; this.columns == 1 && i < this.names.size(); i++) {
                Words.line(c, this.textRenderer, this.landing(i), this.left + 36, this.top + 30 + (this.rows - 1 - i) * 24 + 7, 84, -1, i == this.here ? RED : INK, false);
            }
            super.render(c, mouseX, mouseY, delta);
        }
    }

    /** Thirteen keys and none of them the right one. Between the twelfth and the fourteenth there is just room for a finger. */
    public static final class ButtonsScreen extends Screen {
        private static final int W = 104, H = 204;
        private final String wanted;
        private int left, top;
        private float worn;

        public ButtonsScreen(String wanted) {
            super(Text.literal(wanted));
            this.wanted = wanted;
        }

        private static int x(int i) {
            return i % 2 == 0 ? 18 : 64;
        }

        @Override
        protected void init() {
            this.left = (this.width - W) / 2;
            this.top = Math.max(1, (this.height - H) / 2);
            for (int i = 0; i < 14; i++) {
                final int n = i + 1;
                if (n == Untrue.WrongLift.GAP) {
                    continue;
                }
                this.addDrawableChild(new Round(BUTTONS, 112, 22, 24, this.left + x(i), this.top + 34 + i / 2 * 23, Text.literal(Integer.toString(n)), HotelSounds.LAMP_CLICK, () -> this.press(n)));
            }
        }

        private void press(int n) {
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeByte(n);
            ClientPlayNetworking.send(HotelNet.PRESS, buf);
            this.close();
        }

        private boolean gap(double x, double y) {
            return x >= this.left + 14 && x < this.left + 44 && y >= this.top + 170 && y < this.top + 196;
        }

        @Override
        public boolean mouseClicked(double x, double y, int button) {
            if (this.gap(x, y)) {
                this.client.getSoundManager().play(PositionedSoundInstance.master(HotelSounds.LAMP_CLICK, 0.6F, 0.7F));
                this.press(Untrue.WrongLift.GAP);
                return true;
            }
            return super.mouseClicked(x, y, button);
        }

        @Override
        public boolean shouldPause() {
            return false;
        }

        @Override
        public void render(DrawContext c, int mouseX, int mouseY, float delta) {
            this.renderBackground(c);
            c.drawTexture(BUTTONS, this.left, this.top, 0, 0, W, H);
            Words.line(c, this.textRenderer, this.title, this.left + 52, this.top + 15, 72, 0, 0xFFB648, false);
            // the brass is warm where so many have tried it
            this.worn += ((this.gap(mouseX, mouseY) ? 1.0F : 0.0F) - this.worn) * Math.min(1.0F, delta * 0.12F);
            if (this.worn > 0.03F) {
                RenderSystem.enableBlend();
                c.setShaderColor(0.42F, 0.20F, 0.02F, this.worn * 0.55F);
                c.getMatrices().push();
                c.getMatrices().translate(this.left + 29, this.top + 183, 0.0F);
                c.drawTexture(DIGITS, -6, -4, 9.0F, 20.0F, 5, 8, 128, 32);
                c.drawTexture(DIGITS, 0, -4, 25.0F, 20.0F, 5, 8, 128, 32);
                c.getMatrices().pop();
                c.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            }
            super.render(c, mouseX, mouseY, delta);
        }

        /** What is wanted, for the pictures. */
        public String wanted() {
            return this.wanted;
        }
    }
}
