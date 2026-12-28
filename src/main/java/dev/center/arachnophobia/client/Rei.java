package dev.center.arachnophobia.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Works;
import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.client.view.ViewSearchBuilder;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.Display;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Shows what the large benches make to those who have Roughly Enough Items. Never loaded without it. */
public final class Rei implements REIClientPlugin {
	private static final CategoryIdentifier<Shown> GREAT = CategoryIdentifier.of(Arachnophobia.id("great_bench")), GRAND = CategoryIdentifier.of(Arachnophobia.id("grand_bench"));

	private record Shown(Works.Plan plan) implements Display {
		EntryIngredient at(int i) { String n = plan.at(i); return n == null ? EntryIngredient.empty() : n.charAt(0) == '#' ? EntryIngredients.ofItemTag(TagKey.of(RegistryKeys.ITEM, Identifier.of(n.substring(1)))) : EntryIngredients.of(Works.show(n)); }
		@Override public List<EntryIngredient> getInputEntries() { List<EntryIngredient> l = new ArrayList<>(); for (int i = 0; i < plan.size() * plan.size(); i++) if (plan.at(i) != null) l.add(at(i)); return l; }
		@Override public List<EntryIngredient> getOutputEntries() { return List.of(EntryIngredients.of(plan.result())); }
		@Override public CategoryIdentifier<?> getCategoryIdentifier() { return plan.size() == 5 ? GRAND : GREAT; }
		@Override public Optional<Identifier> getDisplayLocation() { return Optional.of(Arachnophobia.id("bench/" + plan.make())); }
		@Override public DisplaySerializer<? extends Display> getSerializer() { return null; }
	}
	private record Page(CategoryIdentifier<Shown> id, int size, net.minecraft.block.Block bench) implements DisplayCategory<Shown> {
		@Override public CategoryIdentifier<? extends Shown> getCategoryIdentifier() { return id; }
		@Override public Text getTitle() { return bench.getName(); }
		@Override public Renderer getIcon() { return EntryStacks.of(new ItemStack(bench)); }
		@Override public int getDisplayHeight() { return size * 18 + 12; }
		@Override public int getDisplayWidth(Shown d) { return size * 18 + 76; }
		@Override public List<Widget> setupDisplay(Shown d, Rectangle b) {
			List<Widget> l = new ArrayList<>(); l.add(Widgets.createRecipeBase(b)); int x = b.x + 7, y = b.y + 7; for (int i = 0; i < size * size; i++) l.add(Widgets.createSlot(new Point(x + i % size * 18, y + i / size * 18)).entries(d.at(i)).markInput());
			Point out = new Point(x + size * 18 + 38, b.getCenterY() - 8); l.add(Widgets.createArrow(new Point(x + size * 18 + 4, b.getCenterY() - 8))); l.add(Widgets.createResultSlotBackground(out)); l.add(Widgets.createSlot(out).entries(d.getOutputEntries().getFirst()).disableBackground().markOutput()); return l;
		}
	}
	@Override public void registerCategories(CategoryRegistry r) {
		r.add(new Page(GREAT, 4, Works.GREAT), new Page(GRAND, 5, Works.GRAND)); r.addWorkstations(GREAT, EntryStacks.of(Works.GREAT), EntryStacks.of(Works.GRAND)); r.addWorkstations(GRAND, EntryStacks.of(Works.GRAND));
		CategoryIdentifier<?> craft = CategoryIdentifier.of("minecraft", "plugins/crafting"), smelt = CategoryIdentifier.of("minecraft", "plugins/smelting"); r.addWorkstations(craft, EntryStacks.of(Works.GREAT), EntryStacks.of(Works.GRAND)); Works.KILNS.values().forEach(b -> r.addWorkstations(smelt, EntryStacks.of(b)));
	}
	@Override public void registerDisplays(DisplayRegistry r) { for (Works.Plan p : Works.PLANS) r.add(new Shown(p)); }
	/** For the test. */
	static boolean open(String item) { return ViewSearchBuilder.builder().addRecipesFor(EntryStacks.of(net.minecraft.registry.Registries.ITEM.get(Arachnophobia.id(item)))).open(); }
}
