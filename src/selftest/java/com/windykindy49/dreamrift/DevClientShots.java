package com.windykindy49.dreamrift;

import java.util.List;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.util.ScreenshotRecorder;

/** Takes a picture every three seconds while the gallery runs. Never shipped. */
public final class DevClientShots {
    private static int ticks;
    private static int shot;

    private static boolean clicked, listening;
    private static String air = "";

    private DevClientShots() {
    }

    public static void init() {
        if (System.getProperty("dreamrift.leave") != null) {
            DevLeave.init();
            return;
        }
        if (System.getProperty("dreamrift.deep.shots") != null) {
            com.windykindy49.dreamrift.deep.DevDeepShots.init();
            return;
        }
        if ("stage".equals(System.getProperty("dreamrift.selftest"))) {
            DevStage.init();
            return;
        }
        if ("afar".equals(System.getProperty("dreamrift.selftest"))) {
            DevAfarClient.init();
            return;
        }
        if ("viewers".equals(System.getProperty("dreamrift.selftest"))) {
            DevViewers.init();
            return;
        }
        if (System.getProperty("dreamrift.seam.shots") != null) {
            DevSeam.init();
            return;
        }
        if ("bed".equals(System.getProperty("dreamrift.selftest"))) {
            DevBedClient.init();
        }
        if (System.getProperty("dreamrift.waking.shots") != null) {
            DevWakingDoor.shots();
            return;
        }
        if ("wonders".equals(System.getProperty("dreamrift.selftest"))) {
            DevWonders.init();
        }
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (DevGallery.over) {
                client.scheduleStop();
                return;
            }
            if (client.world == null || client.player == null) {
                // the game asks, of a world that has dimensions of a mod's, whether one knows what one is doing: the gallery does
                if (client.currentScreen instanceof net.minecraft.client.gui.screen.BackupPromptScreen ask) {
                    for (net.minecraft.client.gui.Element e : ask.children()) {
                        if (e instanceof net.minecraft.client.gui.widget.ButtonWidget button && button.getMessage().getContent() instanceof net.minecraft.text.TranslatableTextContent words
                            && words.getKey().equals("selectWorld.backupJoinSkipButton")) {
                            Dreamrift.LOG.info("GALLERY answers the game: " + words.getKey());
                            button.onPress();
                            break;
                        }
                    }
                }
                return;
            }
            // every line the mod says, in the chat and over the hotbar, instead of the walk
            if (Boolean.getBoolean("dreamrift.words")) {
                DevWords.tick(client);
                return;
            }
            // (a walk begun in the middle may drop its viewer into the void: up again, for the next scene)
            if (client.currentScreen instanceof net.minecraft.client.gui.screen.DeathScreen) {
                client.player.requestRespawn();
                client.setScreen(null);
            }
            // the one who stages the pictures says with a number that the sky of the plane is to be shown
            com.windykindy49.dreamrift.client.DreamSky.preview = client.player.experienceLevel == 77 ? com.windykindy49.dreamrift.client.DreamSky.PLANE : -1;
            // and with other numbers, that the dream book is to lie open at the constellations
            if (!List.of("screens", "bed").contains(System.getProperty("dreamrift.selftest", "")) && client.currentScreen instanceof com.windykindy49.dreamrift.client.book.BookScreen book) {
                int level = client.player.experienceLevel;
                if (level >= 80 && level <= 96) {
                    book.showSky(level - 81);
                } else if (level == 300) {
                    // the hand on the book, without a hand: every way of going about it is tried once and what came of it is written down
                    if (!clicked) {
                        clicked = true;
                        int x = (book.width - 310) / 2, y = (book.height - 200) / 2;
                        book.showSection(null);
                        Runnable draw = () -> book.render(new net.minecraft.client.gui.DrawContext(client, client.getBufferBuilders().getEntityVertexConsumers()), 0, 0, 0.0F);
                        Dreamrift.LOG.info("BOOKCLICK start " + book.state());
                        draw.run();
                        book.mouseClicked(x + 164 + 30, y + 16 + 16 + 7 * 10 + 3, 0);
                        Dreamrift.LOG.info("BOOKCLICK section " + book.state());
                        draw.run();
                        book.mouseScrolled(x + 100, y + 100, -1.0);
                        Dreamrift.LOG.info("BOOKCLICK list_wheel " + book.state());
                        book.keyPressed(263, 0, 0);
                        Dreamrift.LOG.info("BOOKCLICK list_arrow_key " + book.state());
                        draw.run();
                        book.mouseClicked(x + 164 + 30, y + 16 + 2 + 3, 0);
                        Dreamrift.LOG.info("BOOKCLICK chapter " + book.state());
                        draw.run();
                        book.mouseClicked(x + 310 - 22, y + 200 - 14, 0);
                        Dreamrift.LOG.info("BOOKCLICK next_arrow " + book.state());
                        book.mouseClicked(x + 22, y + 200 - 14, 0);
                        Dreamrift.LOG.info("BOOKCLICK prev_arrow " + book.state());
                        book.mouseClicked(x + 310 - 30, y + 8, 0);
                        Dreamrift.LOG.info("BOOKCLICK ribbon_on " + book.state());
                        book.mouseClicked(x + 310 - 30, y + 8, 0);
                        Dreamrift.LOG.info("BOOKCLICK ribbon_off " + book.state());
                        book.mouseClicked(x + 100, y + 100, 1);
                        Dreamrift.LOG.info("BOOKCLICK right_button " + book.state());
                        book.keyPressed(259, 0, 0);
                        Dreamrift.LOG.info("BOOKCLICK backspace " + book.state());
                        draw.run();
                        book.mouseClicked(x + 18 + 20, y + 200 - 31, 0);
                        for (char c : "oni".toCharArray()) {
                            book.charTyped(c, 0);
                        }
                        Dreamrift.LOG.info("BOOKCLICK search " + book.state());
                        draw.run();
                        book.mouseClicked(x + 164 + 30, y + 16 + 2 + 3, 0);
                        Dreamrift.LOG.info("BOOKCLICK found " + book.state());
                        // a way out of a page: the first underlined word of the chapter that lies open
                        draw.run();
                        Dreamrift.LOG.info("BOOKCLICK link " + book.followFirstLink() + " " + book.state());
                        book.mouseClicked(x + 10, y + 8, 0);
                        Dreamrift.LOG.info("BOOKCLICK back_arrow " + book.state());
                        // a thing in a recipe leads to its own chapter
                        book.show("workbench", 2);
                        draw.run();
                        Dreamrift.LOG.info("BOOKCLICK recipe_thing " + book.followFirstThing() + " " + book.state());
                        // the constellations and back
                        book.mouseClicked(x + 310 - 40, y - 6, 0);
                        Dreamrift.LOG.info("BOOKCLICK sky " + book.state());
                        book.mouseClicked(x + 310 - 40, y - 6, 0);
                        Dreamrift.LOG.info("BOOKCLICK sky_again " + book.state());
                    }
                } else if (level == 98) {
                    book.showSection(null);
                } else if (level >= 100 && level < 100 + com.windykindy49.dreamrift.DevGallery.SECTIONS.length) {
                    book.showSection(com.windykindy49.dreamrift.DevGallery.SECTIONS[level - 100]);
                } else if (level >= 200 && level < 260 && com.windykindy49.dreamrift.client.ClientDream.lastKnown != null) {
                    // the newest chapter, at the turn of its pages the number names
                    book.show(com.windykindy49.dreamrift.client.ClientDream.lastKnown, level - 200);
                } else if (level < 80 && com.windykindy49.dreamrift.client.ClientDream.lastKnown != null) {
                    book.show(com.windykindy49.dreamrift.client.ClientDream.lastKnown, 0);
                }
            }
            // and that a letter is being written: the words go onto the paper as if typed
            if (client.currentScreen instanceof com.windykindy49.dreamrift.client.LetterScreen letter && client.player.experienceLevel == 310 && letter.text().isEmpty()) {
                for (char c : (client.options.language.startsWith("ru") ? "Кто бы это ни нашёл: я был здесь, я спал, и это было красиво." : "Whoever finds this: I was here, I was asleep, and it was beautiful.").toCharArray()) {
                    letter.charTyped(c, 0);
                }
            }
            if ("hotel".equals(System.getProperty("dreamrift.selftest"))) {
                com.windykindy49.dreamrift.hotel.DevHotelCamera.tick(client);
                return;
            }
            // the showroom of single things says when it wants a picture and under what name, and waits until it is taken
            if (DevCreatures.over) {
                client.scheduleStop();
                return;
            }
            String want = DevCreatures.want;
            if (want != null) {
                client.options.hudHidden = true;
                if (DevCreatures.clientDo != null && DevCreatures.patience <= 7) {
                    DevCreatures.clientDo.run();
                    DevCreatures.clientDo = null;
                }
                if (DevCreatures.clientState != null && DevCreatures.patience == 12) {
                    client.world.setBlockState(DevCreatures.stageAt, DevCreatures.clientState, 3);
                    DevCreatures.clientState = null;
                }
                if (DevCreatures.patience-- <= 0) {
                    ScreenshotRecorder.saveScreenshot(client.runDirectory, want + ".png", client.getFramebuffer(), text -> { });
                    DevCreatures.want = null;
                }
                return;
            }
            ticks++;
            // what is heard is written down: where the listener is taken to be, what is played there, and every single sound that begins
            if (!listening) {
                listening = true;
                client.getSoundManager().registerListener((sound, set) -> Dreamrift.LOG.info("HEARD {} {} at {} {} {}{}", DevGallery.now(), sound.getId(), (int)sound.getX(), (int)sound.getY(), (int)sound.getZ(), sound.isRelative() ? " (at the ear)" : ""));
            }
            if (ticks % 10 == 0) {
                String now = com.windykindy49.dreamrift.client.sound.DreamAir.ground() + " " + com.windykindy49.dreamrift.client.sound.DreamAir.near() + " " + Math.round(com.windykindy49.dreamrift.client.sound.DreamAir.closeness() * 5.0F)
                    + " " + (com.windykindy49.dreamrift.client.sound.DreamScore.playing() == null ? "rest" : com.windykindy49.dreamrift.client.sound.DreamScore.playing().getId().getPath()) + " echo " + com.windykindy49.dreamrift.client.sound.DreamEcho.works();
                if (!now.equals(air)) {
                    air = now;
                    Dreamrift.LOG.info("AIR {} {}", DevGallery.now(), now);
                }
            }
            if (ticks % 60 == 0 && !List.of("creatures", "blocks", "screens", "wonders", "greats", "nail", "bed").contains(System.getProperty("dreamrift.selftest", ""))) {
                Dreamrift.LOG.info("SHOT " + shot + " gloom=" + com.windykindy49.dreamrift.client.ClientDream.gloom + "/" + com.windykindy49.dreamrift.client.ClientDream.gloomShown + " dread="
                    + com.windykindy49.dreamrift.client.ClientDream.dread + " effects=" + client.player.getStatusEffects().stream().map(e -> e.getEffectType().getTranslationKey()).toList());
                ScreenshotRecorder.saveScreenshot(client.runDirectory, String.format("shot_%03d_%05d.png", shot++, DevGallery.now()), client.getFramebuffer(), text -> { });
            }
        });
    }
}
