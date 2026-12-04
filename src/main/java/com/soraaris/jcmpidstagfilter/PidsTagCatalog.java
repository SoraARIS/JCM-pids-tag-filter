package com.soraaris.jcmpidstagfilter;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.lx862.jcm.mod.data.pids.PIDSManager;
import com.lx862.jcm.mod.data.pids.preset.PIDSPresetBase;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public final class PidsTagCatalog {
	public static final String MOD_ID = "jcm_pids_tag_filter";
	private static final String JCM_RESOURCE_NAMESPACE = "jsblock";
	private static final String JCM_RESOURCE_PATH = "joban_custom_resources.json";
	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static volatile Snapshot snapshot = Snapshot.empty();
	private static volatile Map<String, Set<String>> localTags = Collections.emptyMap();

	private PidsTagCatalog() {
	}

	public static void reload(ResourceManager manager) {
		final Map<String, Set<String>> metadataTags = new HashMap<>();
		final Map<String, Set<String>> packTags = new HashMap<>();
		final Map<String, String> packByPreset = collectPresetPacks(manager);
		manager.findResources("packs", id -> id.getNamespace().equals(MOD_ID) && id.getPath().endsWith(".json"))
				.forEach((id, resource) -> {
					try (Reader reader = resource.getReader()) {
						final PidsTagMetadata metadata = PidsTagMetadata.parse(readAll(reader));
						final String packKey = normalize(metadata.packId());
						packTags.computeIfAbsent(packKey, ignored -> new LinkedHashSet<>()).addAll(metadata.packTags());
						metadata.presets().forEach((presetId, tags) ->
								metadataTags.computeIfAbsent(presetId, ignored -> new LinkedHashSet<>()).addAll(tags));
					} catch (IOException | JsonParseException | IllegalArgumentException exception) {
						LOGGER.error("Ignoring invalid JCM PIDS tag metadata at {}", id, exception);
					}
				});

		packByPreset.forEach((presetId, packName) -> {
			final Set<String> tags = packTags.get(normalize(packName));
			if (tags != null && !tags.isEmpty()) {
				metadataTags.computeIfAbsent(presetId, ignored -> new LinkedHashSet<>()).addAll(tags);
			}
		});

		snapshot = Snapshot.create(metadataTags, packByPreset);
	}

	public static void loadLocalTags() {
		final Path file = localTagsPath();
		if (!Files.exists(file)) {
			localTags = Collections.emptyMap();
			return;
		}
		try {
			final PidsTagMetadata metadata = PidsTagMetadata.parse(Files.readString(file));
			localTags = immutableTagMap(metadata.presets());
		} catch (IOException | JsonParseException | IllegalArgumentException exception) {
			LOGGER.error("Unable to load local JCM PIDS tags from {}", file, exception);
		}
	}

	public static PIDSPresetBase findPreset(String id) {
		return PIDSManager.getPreset(id);
	}

	public static List<PresetInfo> presets() {
		final Map<String, PresetInfo> unique = new LinkedHashMap<>();
		addPresets(unique, PIDSManager.getBuiltInPresets());
		addPresets(unique, PIDSManager.getCustomPresets());
		final List<PresetInfo> result = new ArrayList<>(unique.values());
		result.sort(Comparator.comparing(PresetInfo::id, String.CASE_INSENSITIVE_ORDER));
		return Collections.unmodifiableList(result);
	}

	public static Set<String> presetIds() {
		final Set<String> ids = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
		presets().forEach(preset -> ids.add(preset.id()));
		return Collections.unmodifiableSet(ids);
	}

	public static Set<String> tagsFor(String presetId) {
		final Set<String> tags = new LinkedHashSet<>(snapshot.tagsByPreset().getOrDefault(normalize(presetId), Collections.emptySet()));
		tags.addAll(localTags.getOrDefault(normalize(presetId), Collections.emptySet()));
		return Collections.unmodifiableSet(tags);
	}

	public static String packFor(String presetId) {
		return snapshot.packByPreset().getOrDefault(normalize(presetId), "");
	}

	public static Set<String> availableTags() {
		final Set<String> tags = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
		for (final PresetInfo preset : presets()) {
			tags.addAll(tagsFor(preset.id()));
		}
		return Collections.unmodifiableSet(tags);
	}

	public static Set<String> availableUntaggedPacks() {
		final Set<String> packs = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
		for (final PresetInfo preset : presets()) {
			final String packName = packFor(preset.id());
			if (!packName.isEmpty() && tagsFor(preset.id()).isEmpty()) {
				packs.add(packName);
			}
		}
		return Collections.unmodifiableSet(packs);
	}

	public static boolean addLocalTag(String presetId, String tag) throws IOException {
		return updateLocalTag(presetId, tag, true);
	}

	public static boolean removeLocalTag(String presetId, String tag) throws IOException {
		return updateLocalTag(presetId, tag, false);
	}

	public static Path exportLocalTags() throws IOException {
		final Path output = FabricLoader.getInstance().getConfigDir()
				.resolve(MOD_ID)
				.resolve("export")
				.resolve("packs")
				.resolve("local-tags.json");
		Files.createDirectories(output.getParent());
		Files.writeString(output, GSON.toJson(metadataJson(localTags)));
		return output;
	}

	private static boolean updateLocalTag(String presetId, String tag, boolean add) throws IOException {
		final String presetKey = normalize(presetId);
		final Map<String, Set<String>> updated = mutableTagMap(localTags);
		final Set<String> tags = updated.computeIfAbsent(presetKey, ignored -> new LinkedHashSet<>());
		final boolean changed;
		if (add) {
			changed = tags.stream().noneMatch(existing -> existing.equalsIgnoreCase(tag.trim()));
			if (changed) {
				tags.add(tag.trim());
			}
		} else {
			changed = tags.removeIf(existing -> existing.equalsIgnoreCase(tag.trim()));
			if (tags.isEmpty()) {
				updated.remove(presetKey);
			}
		}
		if (!changed) {
			return false;
		}

		final Map<String, Set<String>> immutable = immutableTagMap(updated);
		writeLocalTags(immutable);
		localTags = immutable;
		return true;
	}

	private static void writeLocalTags(Map<String, Set<String>> tags) throws IOException {
		final Path file = localTagsPath();
		Files.createDirectories(file.getParent());
		final Path temporaryFile = file.resolveSibling(file.getFileName() + ".tmp");
		Files.writeString(temporaryFile, GSON.toJson(metadataJson(tags)));
		try {
			Files.move(temporaryFile, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
		} catch (AtomicMoveNotSupportedException exception) {
			Files.move(temporaryFile, file, StandardCopyOption.REPLACE_EXISTING);
		}
	}

	private static JsonObject metadataJson(Map<String, Set<String>> tags) {
		final JsonObject root = new JsonObject();
		root.addProperty("schemaVersion", 1);
		final JsonObject pack = new JsonObject();
		pack.addProperty("id", "local-tags");
		pack.add("tags", new JsonArray());
		root.add("pack", pack);

		final JsonObject presets = new JsonObject();
		final List<String> presetIds = new ArrayList<>(tags.keySet());
		presetIds.sort(String.CASE_INSENSITIVE_ORDER);
		for (final String presetId : presetIds) {
			final JsonArray presetTags = new JsonArray();
			final List<String> sortedTags = new ArrayList<>(tags.get(presetId));
			sortedTags.sort(String.CASE_INSENSITIVE_ORDER);
			sortedTags.forEach(presetTags::add);
			presets.add(presetId, presetTags);
		}
		root.add("presets", presets);
		return root;
	}

	private static Map<String, String> collectPresetPacks(ResourceManager manager) {
		final Map<String, String> packByPreset = new HashMap<>();
		final Identifier id = new Identifier(JCM_RESOURCE_NAMESPACE, JCM_RESOURCE_PATH);
		for (final Resource resource : manager.getAllResources(id)) {
			try (Reader reader = resource.getReader()) {
				final JsonElement root = JsonParser.parseReader(reader);
				if (!root.isJsonObject() || !root.getAsJsonObject().has("pids_images")
						|| !root.getAsJsonObject().get("pids_images").isJsonArray()) {
					continue;
				}
				for (final JsonElement element : root.getAsJsonObject().getAsJsonArray("pids_images")) {
					if (element.isJsonObject() && element.getAsJsonObject().has("id")) {
						final JsonElement presetId = element.getAsJsonObject().get("id");
						if (presetId.isJsonPrimitive() && presetId.getAsJsonPrimitive().isString()
								&& !presetId.getAsString().isBlank()) {
							packByPreset.put(normalize(presetId.getAsString()), resource.getResourcePackName());
						}
					}
				}
			} catch (IOException | JsonParseException | IllegalStateException exception) {
				LOGGER.warn("Unable to read JCM PIDS preset origins from {}", id, exception);
			}
		}
		return packByPreset;
	}

	private static void addPresets(Map<String, PresetInfo> presets, List<PIDSPresetBase> source) {
		for (final PIDSPresetBase preset : source) {
			presets.putIfAbsent(normalize(preset.getId()), new PresetInfo(preset.getId(), preset.getName(), preset.builtin));
		}
	}

	private static String readAll(Reader reader) throws IOException {
		final StringBuilder content = new StringBuilder();
		final char[] buffer = new char[2048];
		int length;
		while ((length = reader.read(buffer)) != -1) {
			content.append(buffer, 0, length);
		}
		return content.toString();
	}

	private static Path localTagsPath() {
		return FabricLoader.getInstance().getConfigDir().resolve(MOD_ID).resolve("local-tags.json");
	}

	private static Map<String, Set<String>> mutableTagMap(Map<String, Set<String>> source) {
		final Map<String, Set<String>> copy = new LinkedHashMap<>();
		source.forEach((id, tags) -> copy.put(id, new LinkedHashSet<>(tags)));
		return copy;
	}

	private static Map<String, Set<String>> immutableTagMap(Map<String, Set<String>> source) {
		final Map<String, Set<String>> copy = new LinkedHashMap<>();
		source.forEach((id, tags) -> copy.put(normalize(id), Collections.unmodifiableSet(new LinkedHashSet<>(tags))));
		return Collections.unmodifiableMap(copy);
	}

	private static String normalize(String value) {
		return value.trim().toLowerCase(Locale.ROOT);
	}

	public record PresetInfo(String id, String name, boolean builtin) {
	}

	private record Snapshot(Map<String, Set<String>> tagsByPreset, Map<String, String> packByPreset) {
		private static Snapshot empty() {
			return new Snapshot(Collections.emptyMap(), Collections.emptyMap());
		}

		private static Snapshot create(Map<String, Set<String>> tagsByPreset, Map<String, String> packByPreset) {
			final Map<String, Set<String>> immutableTags = new HashMap<>();
			tagsByPreset.forEach((id, tags) -> immutableTags.put(normalize(id), Collections.unmodifiableSet(new LinkedHashSet<>(tags))));
			final Map<String, String> immutablePacks = new HashMap<>();
			packByPreset.forEach((id, name) -> immutablePacks.put(normalize(id), name));
			return new Snapshot(Collections.unmodifiableMap(immutableTags), Collections.unmodifiableMap(immutablePacks));
		}
	}
}
