package dev.center.arachnophobia.client;

import java.util.ArrayList;
import java.util.List;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Runes;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Language;

/** What an enchantment does, under its name: on a book always, on a thing while Shift is held. And how far the thing has been raised. */
final class Lore {
	private Lore() { }
	static Text about(RegistryEntry<Enchantment> e) { String k = e.getKey().map(q -> "about." + Arachnophobia.ID + "." + q.getValue().getNamespace() + "." + q.getValue().getPath()).orElse(""); return Language.getInstance().hasTranslation(k) ? Text.translatable(k) : null; }
	static List<String> wrap(String s, int n) { List<String> l = new ArrayList<>(); StringBuilder b = new StringBuilder(); for (String w : s.split(" ")) { if (b.length() > 0 && b.length() + w.length() > n) { l.add(b.toString()); b.setLength(0); } if (b.length() > 0) b.append(' '); b.append(w); } if (b.length() > 0) l.add(b.toString()); return l; }
	static void register() {
		ItemTooltipCallback.EVENT.register((s, context, type, lines) -> {
			int n = Runes.stage(s); if (n > 0) lines.add(Math.min(1, lines.size()), Text.translatable("stage." + Arachnophobia.ID, "★".repeat(n) + "☆".repeat(Runes.STAGES - n)).formatted(Formatting.GOLD));
			ItemEnchantmentsComponent on = s.getOrDefault(DataComponentTypes.ENCHANTMENTS, ItemEnchantmentsComponent.DEFAULT), in = s.getOrDefault(DataComponentTypes.STORED_ENCHANTMENTS, ItemEnchantmentsComponent.DEFAULT); if (on.isEmpty() && in.isEmpty()) return;
			if (in.isEmpty() && !Screen.hasShiftDown()) { lines.add(Text.translatable("about." + Arachnophobia.ID + ".more").formatted(Formatting.DARK_GRAY)); return; }
			for (var c : List.of(on, in)) for (var e : c.getEnchantmentEntries()) {
				Text about = about(e.getKey()); if (about == null) continue; String name = Enchantment.getName(e.getKey(), e.getIntValue()).getString(); int at = lines.size(); for (int i = 0; i < lines.size(); i++) if (lines.get(i).getString().equals(name)) { at = i + 1; break; }
				for (String line : wrap(about.getString(), 46)) lines.add(at++, Text.literal(" " + line).formatted(Formatting.DARK_GRAY));
			}
		});
	}
}
