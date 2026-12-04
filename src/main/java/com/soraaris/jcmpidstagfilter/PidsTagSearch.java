package com.soraaris.jcmpidstagfilter;

import java.util.Collection;
import java.util.Locale;

public final class PidsTagSearch {
	private PidsTagSearch() {
	}

	public static boolean matchesTag(Collection<String> tags, String query) {
		final String normalizedQuery = query.trim().toLowerCase(Locale.ROOT);
		if (normalizedQuery.isEmpty()) {
			return false;
		}
		return tags.stream().anyMatch(tag -> tag.toLowerCase(Locale.ROOT).contains(normalizedQuery));
	}

	public static boolean hasTag(Collection<String> tags, String selectedTag) {
		return tags.stream().anyMatch(tag -> tag.equalsIgnoreCase(selectedTag));
	}

	public static boolean matchesPack(String packName, String query) {
		final String normalizedQuery = query.trim().toLowerCase(Locale.ROOT);
		return !normalizedQuery.isEmpty() && packName.toLowerCase(Locale.ROOT).contains(normalizedQuery);
	}

	public static boolean hasPack(String packName, String selectedPack) {
		return packName.equalsIgnoreCase(selectedPack);
	}
}
