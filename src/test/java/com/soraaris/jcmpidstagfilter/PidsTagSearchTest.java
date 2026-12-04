package com.soraaris.jcmpidstagfilter;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PidsTagSearchTest {
	@Test
	void tagQueriesAreCaseInsensitivePartialMatches() {
		assertTrue(PidsTagSearch.matchesTag(Set.of("regional express"), "EXPRESS"));
		assertFalse(PidsTagSearch.matchesTag(Set.of("regional express"), " "));
		assertFalse(PidsTagSearch.matchesTag(Set.of("regional express"), "airport"));
	}

	@Test
	void selectedTagsUseExactCaseInsensitiveMatching() {
		assertTrue(PidsTagSearch.hasTag(Set.of("Regional"), "regional"));
		assertFalse(PidsTagSearch.hasTag(Set.of("Regional"), "region"));
	}
}
