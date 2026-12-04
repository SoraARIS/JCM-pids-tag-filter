package com.soraaris.jcmpidstagfilter.mixin;

import com.lx862.amberui.gui.widget.AbstractListItem;
import com.lx862.amberui.gui.widget.ContentItem;
import com.lx862.amberui.gui.widget.ListViewWidget;
import com.lx862.jcm.mod.data.pids.preset.PIDSPresetBase;
import com.lx862.jcm.mod.gui.screen.PIDSPresetScreen;
import com.soraaris.jcmpidstagfilter.PidsTagCatalog;
import com.soraaris.jcmpidstagfilter.PidsTagSearch;
import org.mtr.mapping.holder.ClickableWidget;
import org.mtr.mapping.holder.Text;
import org.mtr.mapping.mapper.ButtonWidgetExtension;
import org.mtr.mapping.mapper.TextHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;

@Mixin(value = PIDSPresetScreen.class, remap = false)
public abstract class PIDSPresetScreenMixin {
	@Unique
	private static final int jcmPidsTagFilter$buttonHeight = 20;

	@Unique
	private ListViewWidget jcmPidsTagFilter$listView;

	@Unique
	private String jcmPidsTagFilter$activePresetId;

	@Unique
	private String jcmPidsTagFilter$searchTerm = "";

	@Unique
	private String jcmPidsTagFilter$selectedTag = "";

	@Unique
	private String jcmPidsTagFilter$selectedPack = "";

	@Unique
	private boolean jcmPidsTagFilter$expanded;

	@Unique
	private int jcmPidsTagFilter$page;

	@Unique
	private int jcmPidsTagFilter$baseListHeight;

	@Unique
	private ButtonWidgetExtension jcmPidsTagFilter$toggleButton;

	@Unique
	private ButtonWidgetExtension jcmPidsTagFilter$previousPageButton;

	@Unique
	private ButtonWidgetExtension jcmPidsTagFilter$nextPageButton;

	@Unique
	private List<ButtonWidgetExtension> jcmPidsTagFilter$choiceButtons = new ArrayList<>();

	@Inject(method = "addConfigEntries", at = @At("HEAD"), remap = false)
	private void jcmPidsTagFilter$captureList(ListViewWidget listViewWidget, CallbackInfo callbackInfo) {
		jcmPidsTagFilter$listView = listViewWidget;
	}

	@Inject(method = "addPreset", at = @At("HEAD"), remap = false)
	private void jcmPidsTagFilter$capturePreset(ListViewWidget listViewWidget, PIDSPresetBase preset, CallbackInfo callbackInfo) {
		jcmPidsTagFilter$activePresetId = preset.getId();
	}

	@Inject(method = "addPreset", at = @At("RETURN"), remap = false)
	private void jcmPidsTagFilter$clearPreset(ListViewWidget listViewWidget, PIDSPresetBase preset, CallbackInfo callbackInfo) {
		jcmPidsTagFilter$activePresetId = null;
	}

	@ModifyArg(
			method = "addPreset",
			at = @At(
					value = "INVOKE",
					target = "Lcom/lx862/amberui/gui/widget/ListViewWidget;add(Lcom/lx862/amberui/gui/widget/AbstractListItem;)V",
					remap = false
			),
			index = 0,
			remap = false
	)
	private AbstractListItem jcmPidsTagFilter$wrapPresetItem(AbstractListItem item) {
		if (jcmPidsTagFilter$activePresetId == null || !(item instanceof ContentItem contentItem)) {
			return item;
		}
		return new TaggedPresetContentItem(contentItem, jcmPidsTagFilter$activePresetId, this);
	}

	@ModifyArg(
			method = "init2",
			at = @At(
					value = "INVOKE",
					target = "Lcom/lx862/amberui/gui/widget/AlwaysRenderedTextField;setChangedListener2(Ljava/util/function/Consumer;)V",
					remap = false
			),
			index = 0,
			remap = false
	)
	private Consumer<String> jcmPidsTagFilter$trackSearchTerm(Consumer<String> listener) {
		return searchTerm -> {
			jcmPidsTagFilter$searchTerm = searchTerm;
			listener.accept(searchTerm);
		};
	}

	@Inject(method = "init2", at = @At("TAIL"), remap = false)
	private void jcmPidsTagFilter$initializeTagControls(CallbackInfo callbackInfo) {
		final PIDSPresetScreen screen = (PIDSPresetScreen) (Object) this;
		if (jcmPidsTagFilter$listView == null) {
			return;
		}
		jcmPidsTagFilter$baseListHeight = (int) ((screen.height - 60) * 0.76);
		jcmPidsTagFilter$choiceButtons = new ArrayList<>();
		final int squareSize = jcmPidsTagFilter$buttonHeight;
		final int toggleY = screen.height - squareSize * 3;

		jcmPidsTagFilter$toggleButton = new ButtonWidgetExtension(
				screen.width / 2 - 90, toggleY, 180, squareSize, "",
				button -> {
					jcmPidsTagFilter$expanded = !jcmPidsTagFilter$expanded;
					jcmPidsTagFilter$refreshControls();
				}
		);
		jcmPidsTagFilter$previousPageButton = new ButtonWidgetExtension(
				screen.width - squareSize * 2, toggleY, squareSize, squareSize, "<",
				button -> {
					jcmPidsTagFilter$page = Math.max(0, jcmPidsTagFilter$page - 1);
					jcmPidsTagFilter$refreshControls();
				}
		);
		jcmPidsTagFilter$nextPageButton = new ButtonWidgetExtension(
				screen.width - squareSize, toggleY, squareSize, squareSize, ">",
				button -> {
					jcmPidsTagFilter$page = Math.min(jcmPidsTagFilter$page + 1, jcmPidsTagFilter$pageCount() - 1);
					jcmPidsTagFilter$refreshControls();
				}
		);
		screen.addChild(new ClickableWidget(jcmPidsTagFilter$toggleButton));
		screen.addChild(new ClickableWidget(jcmPidsTagFilter$previousPageButton));
		screen.addChild(new ClickableWidget(jcmPidsTagFilter$nextPageButton));

		for (final FilterChoice choice : jcmPidsTagFilter$collectChoices()) {
			final ButtonWidgetExtension choiceButton = new ButtonWidgetExtension(
					0, 0, 0, squareSize, choice.kind + ":" + choice.value,
					button -> jcmPidsTagFilter$selectChoice(choice)
			);
			jcmPidsTagFilter$choiceButtons.add(choiceButton);
			screen.addChild(new ClickableWidget(choiceButton));
		}
		jcmPidsTagFilter$refreshControls();
	}

	@Unique
	private List<FilterChoice> jcmPidsTagFilter$collectChoices() {
		final List<FilterChoice> choices = new ArrayList<>();
		PidsTagCatalog.availableTags().stream()
				.sorted(String.CASE_INSENSITIVE_ORDER)
				.forEach(tag -> choices.add(new FilterChoice("tag", tag)));
		PidsTagCatalog.availableUntaggedPacks().stream()
				.sorted(String.CASE_INSENSITIVE_ORDER)
				.forEach(pack -> choices.add(new FilterChoice("pack", pack)));
		return choices;
	}

	@Unique
	private void jcmPidsTagFilter$selectChoice(FilterChoice choice) {
		if (choice.kind.equals("tag")) {
			jcmPidsTagFilter$selectedTag = jcmPidsTagFilter$selectedTag.equalsIgnoreCase(choice.value) ? "" : choice.value;
			jcmPidsTagFilter$selectedPack = "";
		} else {
			jcmPidsTagFilter$selectedPack = jcmPidsTagFilter$selectedPack.equalsIgnoreCase(choice.value) ? "" : choice.value;
			jcmPidsTagFilter$selectedTag = "";
		}
		if (jcmPidsTagFilter$listView != null) {
			jcmPidsTagFilter$listView.setSearchTerm(jcmPidsTagFilter$searchTerm);
		}
		jcmPidsTagFilter$refreshControls();
	}

	@Unique
	private int jcmPidsTagFilter$pageCount() {
		final PIDSPresetScreen screen = (PIDSPresetScreen) (Object) this;
		final int columns = Math.max(1, screen.width / 110);
		final int pageCapacity = columns * 2;
		return Math.max(1, (jcmPidsTagFilter$choiceButtons.size() + pageCapacity - 1) / pageCapacity);
	}

	@Unique
	private void jcmPidsTagFilter$refreshControls() {
		if (jcmPidsTagFilter$toggleButton == null) {
			return;
		}
		final PIDSPresetScreen screen = (PIDSPresetScreen) (Object) this;
		final int squareSize = jcmPidsTagFilter$buttonHeight;
		final int columns = Math.max(1, screen.width / 110);
		final int pageCapacity = columns * 2;
		final int pageCount = jcmPidsTagFilter$pageCount();
		jcmPidsTagFilter$page = Math.min(jcmPidsTagFilter$page, pageCount - 1);
		final String activeFilter = !jcmPidsTagFilter$selectedTag.isEmpty()
				? "tag:" + jcmPidsTagFilter$selectedTag
				: !jcmPidsTagFilter$selectedPack.isEmpty() ? "pack:" + jcmPidsTagFilter$selectedPack : "all";
		jcmPidsTagFilter$toggleButton.setMessage2(new Text(TextHelper.literal(
				"Filters: " + activeFilter + (jcmPidsTagFilter$expanded ? " [-]" : " [+]")
		).data));
		jcmPidsTagFilter$previousPageButton.visible = jcmPidsTagFilter$expanded && jcmPidsTagFilter$page > 0;
		jcmPidsTagFilter$nextPageButton.visible = jcmPidsTagFilter$expanded && jcmPidsTagFilter$page < pageCount - 1;

		final int startIndex = jcmPidsTagFilter$page * pageCapacity;
		final int pageChoiceCount = Math.min(pageCapacity, Math.max(0, jcmPidsTagFilter$choiceButtons.size() - startIndex));
		final int rows = pageChoiceCount == 0 ? 0 : (pageChoiceCount + columns - 1) / columns;
		final int panelHeight = jcmPidsTagFilter$expanded ? rows * squareSize : 0;
		final int listWidth = (int) Math.min(screen.width * 0.75, 400);
		jcmPidsTagFilter$listView.setXYSize(
				(screen.width - listWidth) / 2,
				80,
				listWidth,
				Math.max(squareSize, jcmPidsTagFilter$baseListHeight - panelHeight)
		);
		jcmPidsTagFilter$listView.positionWidgets();
		final int toggleY = screen.height - squareSize * 3;
		final int buttonWidth = Math.max(110, screen.width / columns);
		final int panelStartY = toggleY - panelHeight;

		for (int index = 0; index < jcmPidsTagFilter$choiceButtons.size(); index++) {
			final ButtonWidgetExtension button = jcmPidsTagFilter$choiceButtons.get(index);
			final int pageIndex = index - startIndex;
			final boolean visible = jcmPidsTagFilter$expanded && pageIndex >= 0 && pageIndex < pageChoiceCount;
			button.visible = visible;
			if (visible) {
				button.setX2((pageIndex % columns) * buttonWidth);
				button.setY2(panelStartY + (pageIndex / columns) * squareSize);
				button.setWidth2(buttonWidth);
			}
		}
	}

	@Unique
	private boolean jcmPidsTagFilter$matchesSelection(String presetId) {
		final Set<String> tags = PidsTagCatalog.tagsFor(presetId);
		final String packName = PidsTagCatalog.packFor(presetId);
		return (jcmPidsTagFilter$selectedTag.isEmpty() || PidsTagSearch.hasTag(tags, jcmPidsTagFilter$selectedTag))
				&& (jcmPidsTagFilter$selectedPack.isEmpty() || PidsTagSearch.hasPack(packName, jcmPidsTagFilter$selectedPack));
	}

	@Unique
	private boolean jcmPidsTagFilter$matchesSearch(String presetId, String query) {
		final String normalizedQuery = query.trim();
		if (normalizedQuery.regionMatches(true, 0, "tag:", 0, 4)) {
			return PidsTagSearch.matchesTag(PidsTagCatalog.tagsFor(presetId), normalizedQuery.substring(4));
		}
		if (normalizedQuery.regionMatches(true, 0, "pack:", 0, 5)) {
			return PidsTagSearch.matchesPack(PidsTagCatalog.packFor(presetId), normalizedQuery.substring(5));
		}
		return true;
	}

	@Unique
	private boolean jcmPidsTagFilter$hasName(String query, String presetName) {
		return presetName.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT));
	}

	private static final class TaggedPresetContentItem extends ContentItem {
		private final String presetId;
		private final PIDSPresetScreenMixin owner;

		private TaggedPresetContentItem(ContentItem delegate, String presetId, PIDSPresetScreenMixin owner) {
			super(delegate.title, delegate.widget, delegate.getHeight());
			if (delegate.hasIcon()) {
				setIconCallback(delegate.drawIconCallback);
			}
			this.presetId = presetId;
			this.owner = owner;
		}

		@Override
		public boolean matchQuery(String query) {
			if (!owner.jcmPidsTagFilter$matchesSelection(presetId)) {
				return false;
			}
			final String normalizedQuery = query.trim();
			if (normalizedQuery.regionMatches(true, 0, "tag:", 0, 4)
					|| normalizedQuery.regionMatches(true, 0, "pack:", 0, 5)) {
				return owner.jcmPidsTagFilter$matchesSearch(presetId, normalizedQuery);
			}
			return owner.jcmPidsTagFilter$hasName(normalizedQuery, title.getString());
		}
	}

	private static final class FilterChoice {
		private final String kind;
		private final String value;

		private FilterChoice(String kind, String value) {
			this.kind = kind;
			this.value = value;
		}
	}
}
