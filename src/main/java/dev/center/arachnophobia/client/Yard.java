package dev.center.arachnophobia.client;

import java.util.List;

import dev.center.arachnophobia.Arachnophobia;
import dev.center.arachnophobia.Vessel;
import dev.center.arachnophobia.Works;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** What is seen of the workshop and of everything that sails. */
final class Yard {
	private Yard() { }
	static void register() {
		HandledScreens.register(Works.DESK4, Desk::new); HandledScreens.register(Works.DESK5, Desk::new); HandledScreens.register(Works.HOARD14, Hoard::new); HandledScreens.register(Works.HOARD18, Hoard::new);
		Vessel.TYPES.forEach((n, t) -> EntityRendererRegistry.register(t, Afloat::new)); EntityRendererRegistry.register(Vessel.BALL, Shot::new);
	}
	private static Identifier art(String n) { return Arachnophobia.id("textures/gui/" + n + ".png"); }

	private static final class Desk extends HandledScreen<Works.Desk> {
		private static final int COLS = 5, ROWS = 5;
		private final List<Works.Plan> plans; private int chosen = -1, top;
		Desk(Works.Desk h, PlayerInventory inv, Text title) { super(h, inv, title); plans = Works.plans(h.size); backgroundWidth = 260; backgroundHeight = 216; titleX = 10; titleY = 7; playerInventoryTitleX = 48; playerInventoryTitleY = 121; }
		private int rows() { return (plans.size() + COLS - 1) / COLS; }
		@Override protected void drawBackground(DrawContext d, float delta, int mx, int my) {
			d.drawTexture(RenderLayer::getGuiTextured, art("bench_" + handler.size), x, y, 0, 0, backgroundWidth, backgroundHeight, 512, 256); top = Math.clamp(top, 0, Math.max(0, rows() - ROWS));
			for (int k = 0; k < COLS * ROWS; k++) { int i = top * COLS + k; if (i >= plans.size()) break; int px = x + 11 + k % COLS * 18, py = y + 20 + k / COLS * 18; boolean can = Works.Desk.can(handler.bag, plans.get(i)); d.fill(px, py, px + 16, py + 16, i == chosen ? 0xFFB07A34 : can ? 0xFF4A3A30 : 0xFF2A2024); d.drawItem(plans.get(i).result(), px, py); if (!can) d.fill(RenderLayer.getGuiOverlay(), px, py, px + 16, py + 16, 0x90201418); }
			if (chosen < 0) return; Works.Plan p = plans.get(chosen);
			for (int i = 0; i < p.size() * p.size(); i++) { // what is still missing, as a shadow
				String need = p.at(i); if (need == null) continue; var slot = handler.getSlot(i / p.size() * handler.size + i % p.size()); if (slot.hasStack()) continue;
				d.drawItem(Works.show(need), x + slot.x, y + slot.y); d.fill(RenderLayer.getGuiOverlay(), x + slot.x, y + slot.y, x + slot.x + 16, y + slot.y + 16, 0xA02A1C20);
			}
		}
		@Override protected void drawForeground(DrawContext d, int mx, int my) { d.drawText(textRenderer, title, titleX, titleY, 0xE8D6B0, false); d.drawText(textRenderer, playerInventoryTitle, playerInventoryTitleX, playerInventoryTitleY, 0xB8A488, false); }
		private int at(double mx, double my) { int c = (int) Math.floor((mx - x - 11) / 18), r = (int) Math.floor((my - y - 20) / 18); if (c < 0 || r < 0 || c >= COLS || r >= ROWS) return -1; int i = (r + top) * COLS + c; return i < plans.size() ? i : -1; }
		@Override public boolean mouseClicked(double mx, double my, int b) {
			int i = at(mx, my); if (i < 0) return super.mouseClicked(mx, my, b); chosen = i; client.interactionManager.clickButton(handler.syncId, i); client.getSoundManager().play(net.minecraft.client.sound.PositionedSoundInstance.master(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1)); return true;
		}
		@Override public boolean mouseScrolled(double mx, double my, double h, double v) { top = Math.clamp(top - (int) Math.signum(v), 0, Math.max(0, rows() - ROWS)); return true; }
		@Override public void render(DrawContext d, int mx, int my, float delta) {
			super.render(d, mx, my, delta); drawMouseoverTooltip(d, mx, my); int i = at(mx, my); if (i >= 0) d.drawItemTooltip(textRenderer, plans.get(i).result(), mx, my);
			if (chosen < 0 || !handler.getCursorStack().isEmpty()) return; Works.Plan p = plans.get(chosen);
			for (int k = 0; k < p.size() * p.size(); k++) { var slot = handler.getSlot(k / p.size() * handler.size + k % p.size()); if (p.at(k) != null && !slot.hasStack() && isPointWithinBounds(slot.x, slot.y, 16, 16, mx, my)) d.drawItemTooltip(textRenderer, Works.show(p.at(k)), mx, my); }
		}
	}

	private static final class Hoard extends HandledScreen<Works.Hoard> {
		Hoard(Works.Hoard h, PlayerInventory inv, Text title) { super(h, inv, title); backgroundWidth = 16 + h.wide * 18 - 2; backgroundHeight = 224; titleX = 8; titleY = 6; playerInventoryTitleX = 8 + (h.wide - 9) * 9; playerInventoryTitleY = 129; }
		@Override protected void init() { super.init(); for (int i = 0; i < 2; i++) { int k = i; ArachnoMenu.Plate p = new ArachnoMenu.Plate(x + backgroundWidth - 46 + i * 20, y + 127, 18, 14, Text.literal(i == 0 ? "1" : "2"), null, () -> client.interactionManager.clickButton(handler.syncId, k)) { @Override public boolean isSelected() { return handler.page() == k || super.isSelected(); } @Override protected void renderWidget(DrawContext c, int mx, int my, float delta) { if (handler.page() >= 0) super.renderWidget(c, mx, my, delta); } @Override public boolean isMouseOver(double mx, double my) { return handler.page() >= 0 && super.isMouseOver(mx, my); } }; addDrawableChild(p); } }
		@Override protected void drawBackground(DrawContext d, float delta, int mx, int my) { d.drawTexture(RenderLayer::getGuiTextured, art("hoard_" + handler.wide), x, y, 0, 0, backgroundWidth, backgroundHeight, 512, 256); }
		@Override protected void drawForeground(DrawContext d, int mx, int my) { d.drawText(textRenderer, title, titleX, titleY, 0xE8D6B0, false); d.drawText(textRenderer, playerInventoryTitle, playerInventoryTitleX, playerInventoryTitleY, 0xB8A488, false); }
		@Override public void render(DrawContext d, int mx, int my, float delta) { super.render(d, mx, my, delta); drawMouseoverTooltip(d, mx, my); }
	}

	private static final class State extends EntityRenderState { float yaw, wind, wobble; int side; boolean ship, ghost, plated, pale; }
	private static final class Afloat extends EntityRenderer<Vessel, State> {
		Afloat(EntityRendererFactory.Context c) { super(c); }
		@Override public State createRenderState() { return new State(); }
		@Override protected Box getBoundingBox(Vessel e) { return e.ship ? e.getBoundingBox().expand(6, 11, 6) : e.getBoundingBox().expand(1.5, 4, 1.5); } // the masts are seen when the hull is not
		@Override public void updateRenderState(Vessel e, State s, float delta) {
			super.updateRenderState(e, s, delta); s.yaw = e.getLerpedYaw(delta); s.ship = e.ship; s.ghost = e instanceof dev.center.arachnophobia.GhostShip; s.plated = e.fitted(0); s.pale = e.fitted(1); s.side = e.getDamageWobbleSide(); s.wobble = Math.max(0, e.getDamageWobbleTicks() - delta) * Math.max(0, e.getDamageWobbleStrength() - delta) / 40;
			float go = (float) Math.min(1, Math.hypot(e.getX() - e.prevX, e.getZ() - e.prevZ) / .5); s.wind = .35f + go * 1.5f;
		}
		@Override public void render(State s, MatrixStack m, VertexConsumerProvider v, int light) {
			m.push(); m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180 - s.yaw)); float t = s.age * .045f;
			m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(MathHelper.sin(t) * (s.ship ? .7f : 1.6f))); m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.sin(t * .73f + 1) * (s.ship ? .9f : 2) + s.side * MathHelper.sin(s.wobble * 3) * Math.min(6, s.wobble * 3)));
			m.scale(-1, -1, 1); m.translate(0, -1.501f, 0); if (s.ghost) light = light & 0xF00000 | Math.max(light & 0xF0, 11 << 4); /* it brings its own pale light */ if (s.pale) Heavy.sail("ghostsails", m, v, light, s.wind, s.age, false, false); Heavy.sail(s.ghost ? "ghostship" : s.ship ? "ship" : "sailboat", m, v, light, s.wind, s.age, s.plated, s.pale); m.pop(); super.render(s, m, v, light);
		}
	}
	private static final class Shot extends EntityRenderer<Vessel.Ball, EntityRenderState> {
		Shot(EntityRendererFactory.Context c) { super(c); }
		@Override public EntityRenderState createRenderState() { return new EntityRenderState(); }
		@Override public void render(EntityRenderState s, MatrixStack m, VertexConsumerProvider v, int light) { m.push(); m.translate(0, .2f, 0); m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(s.age * 24)); m.scale(-1, -1, 1); m.translate(0, -1.32f, 0); Heavy.draw("ball", m, v, light, false); m.pop(); }
	}
}
