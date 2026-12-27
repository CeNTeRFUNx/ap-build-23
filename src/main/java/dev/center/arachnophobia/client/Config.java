package dev.center.arachnophobia.client;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
	public boolean menu = true, scares = true, fog = true, shake = true, bossBars = true, music = true, gibs = true, sky = true;
	public float scareVolume = 1f, barSize = .66f, shakePower = 1f;
	/** No more effects than this at once; the oldest go first. */
	public int maxEffects = 400;
	/** 0: painted, 1-3: alive, finer and finer. */
	public int clouds = 2;
	/** Bars of our bosses are shown up to this many blocks away; 0: never. */
	public int barRange = 32;
	/** Quads of spiders in one frame before the lighter meshes take over. */
	public int detail = 110_000;

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("arachnophobia.json");
	public static final Config I = load();

	private static Config load() {
		try { if (Files.exists(FILE)) { Config c = GSON.fromJson(Files.readString(FILE), Config.class); if (c != null) return c; } } catch (IOException | JsonParseException ignored) { } // a broken file means defaults
		return new Config();
	}
	public void save() { try { Files.writeString(FILE, GSON.toJson(this)); } catch (IOException e) { System.err.println("[Arachnophobia] Cannot save config: " + e); } }
}
