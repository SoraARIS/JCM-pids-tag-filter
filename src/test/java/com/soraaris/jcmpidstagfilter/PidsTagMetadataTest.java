package com.soraaris.jcmpidstagfilter;

import com.google.gson.JsonParseException;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PidsTagMetadataTest {
	@Test
	void parsesPackAndPerPresetTags() {
		final PidsTagMetadata metadata = PidsTagMetadata.parse("""
				{
				  "schemaVersion": 1,
				  "pack": {"id": "Example Pack", "tags": ["regional", "urban"]},
				  "presets": {"example:airport": ["express"]}
				}
				""");

		assertEquals("Example Pack", metadata.packId());
		assertEquals(2, metadata.packTags().size());
		assertEquals(Set.of("example:airport"), metadata.presets().keySet());
		assertEquals("express", metadata.presets().get("example:airport").iterator().next());
	}

	@Test
	void rejectsMissingOrUnsupportedSchemaVersion() {
		assertThrows(JsonParseException.class, () -> PidsTagMetadata.parse("""
				{"pack":{"id":"Example Pack","tags":[]}}
				"""));
		assertThrows(JsonParseException.class, () -> PidsTagMetadata.parse("""
				{"schemaVersion":2,"pack":{"id":"Example Pack","tags":[]}}
				"""));
	}
}
