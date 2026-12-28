package pugoffical;

import java.util.ArrayDeque;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

public class PugPay implements ClientModInitializer {
    // Change this if DonutSMP words payments differently. The line must START with the name.
    static final Pattern PAY = Pattern.compile("^(\\.?\\w{3,16}) paid you \\$ ?([\\d,]+(?:\\.\\d+)?) ?([KMBT]?)\\.?$", Pattern.CASE_INSENSITIVE);

    record Payment(String name, double amount) {}
    static final ArrayDeque<Payment> QUEUE = new ArrayDeque<>();
    static Payment current;
    static long start;

    @Override
    public void onInitializeClient() {
        // System messages only, so players cannot fake a payment by typing it in chat
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) read(message.getString());
        });
        // Type !pugtest 1b in chat to preview. It is never sent to the server.
        ClientSendMessageEvents.ALLOW_CHAT.register(text -> {
            if (!text.startsWith("!pugtest")) return true;
            String amount = text.substring(8).trim();
            read("TestDonor paid you $" + (amount.isEmpty() ? "1M" : amount));
            return false;
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("pugoffical", "pay"), (g, delta) -> frame(g));
    }

    static void read(String line) {
        Matcher m = PAY.matcher(line.replaceAll("\u00a7.", "").trim());
        if (!m.matches()) return;
        double mult = switch (m.group(3).toUpperCase()) {
            case "K" -> 1e3; case "M" -> 1e6; case "B" -> 1e9; case "T" -> 1e12; default -> 1;
        };
        QUEUE.add(new Payment(m.group(1), Double.parseDouble(m.group(2).replace(",", "")) * mult));
    }

    static void frame(net.minecraft.client.gui.GuiGraphicsExtractor g) {
        long now = System.currentTimeMillis();
        if (current != null && now - start > Show.length(current.amount())) current = null;
        if (current == null) {
            current = QUEUE.poll();
            if (current == null) return;
            start = now;
            int tier = Show.tier(current.amount());
            sound(SoundEvents.PLAYER_LEVELUP, 1f);
            if (tier >= 2) sound(SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 0.8f);
            if (tier >= 3) sound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1f);
        }
        Show.draw(g, current, (now - start) / 1000f);
    }

    static void sound(SoundEvent s, float pitch) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(s, pitch));
    }
}
