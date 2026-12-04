package com.soraaris.jcmpidstagfilter;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;

import java.io.IOException;

import static com.mojang.brigadier.arguments.StringArgumentType.greedyString;
import static com.mojang.brigadier.arguments.StringArgumentType.getString;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public final class PidsTagCommand {
	private static final SuggestionProvider<FabricClientCommandSource> PRESET_SUGGESTIONS =
			(context, builder) -> CommandSource.suggestMatching(PidsTagCatalog.presetIds(), builder);

	private PidsTagCommand() {
	}

	public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
		dispatcher.register(literal("mtrtag")
				.then(literal("add")
						.then(literal("pids")
								.then(argument("preset_id", StringArgumentType.word())
										.suggests(PRESET_SUGGESTIONS)
										.then(argument("tag", greedyString())
												.executes(context -> add(context.getSource(),
														getString(context, "preset_id"),
														getString(context, "tag")))))))
				.then(literal("remove")
						.then(literal("pids")
								.then(argument("preset_id", StringArgumentType.word())
										.suggests(PRESET_SUGGESTIONS)
										.then(argument("tag", greedyString())
												.executes(context -> remove(context.getSource(),
														getString(context, "preset_id"),
														getString(context, "tag")))))))
				.then(literal("export")
						.then(literal("pids").executes(context -> export(context.getSource())))));
	}

	private static int add(FabricClientCommandSource source, String presetId, String tag) {
		if (PidsTagCatalog.findPreset(presetId) == null) {
			source.sendFeedback(Text.literal("Unknown loaded PIDS preset: " + presetId));
			return 0;
		}
		if (tag.isBlank()) {
			source.sendFeedback(Text.literal("A tag cannot be blank."));
			return 0;
		}
		try {
			if (!PidsTagCatalog.addLocalTag(presetId, tag)) {
				source.sendFeedback(Text.literal("That local PIDS tag already exists."));
				return 0;
			}
			source.sendFeedback(Text.literal("Added local tag \"" + tag.trim() + "\" to PIDS preset " + presetId + "."));
			return 1;
		} catch (IOException exception) {
			source.sendFeedback(Text.literal("Could not save local PIDS tags: " + exception.getMessage()));
			return 0;
		}
	}

	private static int remove(FabricClientCommandSource source, String presetId, String tag) {
		if (PidsTagCatalog.findPreset(presetId) == null) {
			source.sendFeedback(Text.literal("Unknown loaded PIDS preset: " + presetId));
			return 0;
		}
		if (tag.isBlank()) {
			source.sendFeedback(Text.literal("A tag cannot be blank."));
			return 0;
		}
		try {
			if (!PidsTagCatalog.removeLocalTag(presetId, tag)) {
				source.sendFeedback(Text.literal("No matching local PIDS tag was found."));
				return 0;
			}
			source.sendFeedback(Text.literal("Removed local tag \"" + tag.trim() + "\" from PIDS preset " + presetId + "."));
			return 1;
		} catch (IOException exception) {
			source.sendFeedback(Text.literal("Could not save local PIDS tags: " + exception.getMessage()));
			return 0;
		}
	}

	private static int export(FabricClientCommandSource source) {
		try {
			source.sendFeedback(Text.literal("Exported local PIDS tags to " + PidsTagCatalog.exportLocalTags() + "."));
			return 1;
		} catch (IOException exception) {
			source.sendFeedback(Text.literal("Could not export local PIDS tags: " + exception.getMessage()));
			return 0;
		}
	}
}
