package com.soraaris.jcmpidstagfilter;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class PidsTagMetadata {
	private final String packId;
	private final Set<String> packTags;
	private final Map<String, Set<String>> presets;

	private PidsTagMetadata(String packId, Set<String> packTags, Map<String, Set<String>> presets) {
		this.packId = packId;
		this.packTags = Collections.unmodifiableSet(packTags);
		this.presets = Collections.unmodifiableMap(presets);
	}

	public static PidsTagMetadata parse(String json) {
		final JsonElement rootElement = JsonParser.parseString(json);
		if (!rootElement.isJsonObject()) {
			throw new JsonParseException("Tag metadata root must be an object");
		}

		final JsonObject root = rootElement.getAsJsonObject();
		if (!root.has("schemaVersion") || !root.get("schemaVersion").isJsonPrimitive()
				|| !root.getAsJsonPrimitive("schemaVersion").isNumber()
				|| root.get("schemaVersion").getAsInt() != 1) {
			throw new JsonParseException("Unsupported or missing schemaVersion; expected 1");
		}
		if (!root.has("pack") || !root.get("pack").isJsonObject()) {
			throw new JsonParseException("Tag metadata must contain a pack object");
		}

		final JsonObject pack = root.getAsJsonObject("pack");
		final String packId = requiredString(pack, "id", "pack.id");
		final Set<String> packTags = readTags(pack.get("tags"), "pack.tags");
		final Map<String, Set<String>> presets = new LinkedHashMap<>();
		if (root.has("presets")) {
			if (!root.get("presets").isJsonObject()) {
				throw new JsonParseException("presets must be an object");
			}
			for (final Map.Entry<String, JsonElement> entry : root.getAsJsonObject("presets").entrySet()) {
				final String presetId = entry.getKey().trim();
				if (presetId.isEmpty()) {
					throw new JsonParseException("Preset ids cannot be blank");
				}
				presets.put(normalize(presetId), readTags(entry.getValue(), "presets." + entry.getKey()));
			}
		}
		return new PidsTagMetadata(
				packId,
				packTags,
				Collections.unmodifiableMap(presets)
		);
	}

	public String packId() {
		return packId;
	}

	public Set<String> packTags() {
		return packTags;
	}

	public Map<String, Set<String>> presets() {
		return presets;
	}

	private static String requiredString(JsonObject object, String key, String path) {
		if (!object.has(key) || !object.get(key).isJsonPrimitive() || !object.getAsJsonPrimitive(key).isString()) {
			throw new JsonParseException(path + " must be a non-empty string");
		}
		final String value = object.get(key).getAsString().trim();
		if (value.isEmpty()) {
			throw new JsonParseException(path + " must be a non-empty string");
		}
		return value;
	}

	private static Set<String> readTags(JsonElement element, String path) {
		if (element == null || !element.isJsonArray()) {
			throw new JsonParseException(path + " must be an array of strings");
		}
		final Set<String> tags = new LinkedHashSet<>();
		final JsonArray array = element.getAsJsonArray();
		for (final JsonElement tagElement : array) {
			if (!tagElement.isJsonPrimitive() || !tagElement.getAsJsonPrimitive().isString()) {
				throw new JsonParseException(path + " must contain only strings");
			}
			final String tag = tagElement.getAsString().trim();
			if (!tag.isEmpty()) {
				tags.add(tag);
			}
		}
		return Collections.unmodifiableSet(tags);
	}

	private static String normalize(String value) {
		return value.toLowerCase(Locale.ROOT);
	}
}
