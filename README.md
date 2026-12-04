# JCM PIDS Tag Filter

A client-side Fabric mod for Minecraft 1.20.1, JCM 2.3.0+1.20.1, and MTR 4.0.5. It adds searchable tags and source-pack filters to JCM's PIDS preset selector. It does not modify JCM or MTR, and does not add train-formation support.

## Install and quick start

1. Install Fabric for Minecraft 1.20.1, Fabric API, MTR 4.0.5, and JCM 2.3.0+1.20.1.
2. Put `jcm-pids-tag-filter-1.0.0.jar` in the Minecraft `mods` folder and launch the game.
3. Open a PIDS preset selector. Expand **Filters** to pick an available tag or source pack, or search for `tag:<text>` / `pack:<text>`.
4. To tag a loaded preset locally, run `/mtrtag add pids rv_pids express`. The tag appears in the selector when you open it again.

Use `/mtrtag remove pids rv_pids express` to remove that local tag, or `/mtrtag export pids` to export local tags for sharing. Replace `rv_pids` with an ID suggested by Tab completion for your installed presets.

## Resource-pack metadata

Add a JSON document per pack at `assets/jcm_pids_tag_filter/packs/<filename>.json`. `pack.id` must match the name JCM's resource JSON is loaded from. Pack tags apply to every loaded preset provided by that pack. Per-preset tags are additive.

```json
{
  "schemaVersion": 1,
  "pack": {
    "id": "Example PIDS Pack",
    "tags": ["regional", "city"]
  },
  "presets": {
    "example:airport": ["express", "accessible"]
  }
}
```

Preset IDs and display names are read from JCM's loaded preset manager. IDs in metadata are case-insensitive. Source pack names are recovered from JCM's `assets/jsblock/joban_custom_resources.json` resources when the resource packs reload. Unmatched presets remain available under their source pack name; tags from multiple metadata documents are merged. Reload resource packs and reopen the PIDS preset selector after changing metadata.

In the PIDS preset selector, expand **Filters** to choose a tag or an untagged source pack. The selector's existing search field also accepts `tag:<text>` and `pack:<text>`; regular text still searches preset names. A chosen filter combines with any entered search.

## In-game local tags

Use the same `/mtrtag` command root as MTR Category Filter, with `pids` as the resource type:

```text
/mtrtag add pids <preset_id> <tag>
/mtrtag remove pids <preset_id> <tag>
/mtrtag export pids
```

For example:

```text
/mtrtag add pids example:airport express
/mtrtag remove pids example:airport express
```

Tab completion lists IDs from JCM's currently loaded built-in and custom presets. Tags may contain spaces because the final argument is read as a whole. The command rejects IDs that are not currently loaded by JCM.

Local tags are saved in `config/jcm_pids_tag_filter/local-tags.json` and apply immediately; reopen the preset selector to refresh its filter choices. `remove` only removes a tag from this local override; it does not remove a tag supplied by resource-pack metadata. Export writes the local overrides in pack-metadata format to `config/jcm_pids_tag_filter/export/packs/local-tags.json`, which can be copied into a resource pack under `assets/jcm_pids_tag_filter/packs/`.

The export subcommand is `/mtrtag export pids` rather than `/mtrtag export` so it can coexist with MTR Category Filter's existing `/mtrtag export` command without replacing its behavior.

## Compatibility and build

This addon targets the JCM 2.3.0+1.20.1 PIDS preset API and `PIDSPresetScreen`. JCM is a required runtime dependency and is not bundled. The mixin depends on JCM's screen internals; other JCM versions are not supported. This mod and JCM should be installed client-side.

With JDK 17 or newer, run `./gradlew test build`. Gradle resolves Minecraft/Fabric, MTR 4.0.5, and JCM 2.3.0+1.20.1 from public repositories.
