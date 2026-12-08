# JCM PIDS Tag Filter

A client-side Fabric mod for Minecraft 1.20.1, JCM 2.3.0+1.20.1, and MTR 4.0.5. It adds searchable tags and source-pack filters to JCM's PIDS preset selector. It does not modify JCM or MTR, and does not add train-formation support.

## English

### Install and quick start

1. Install Fabric for Minecraft 1.20.1, Fabric API, MTR 4.0.5, and JCM 2.3.0+1.20.1.
2. Put `jcm-pids-tag-filter-1.0.0.jar` in the Minecraft `mods` folder and launch the game.
3. Open a PIDS preset selector. Expand **Filters** to pick an available tag or source pack, or search for `tag:<text>` / `pack:<text>`.
4. To tag a loaded preset locally, run `/mtrtag add pids rv_pids express`. The tag appears in the selector when you open it again.

Use `/mtrtag remove pids rv_pids express` to remove that local tag, or `/mtrtag export pids` to export local tags for sharing. Replace `rv_pids` with an ID suggested by Tab completion for your installed presets.

### Resource-pack metadata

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

### In-game local tags

Use the same `/mtrtag` command root as MTR Category Filter, with `pids` as the resource type:

```text
/mtrtag add pids <preset_id> <tag>
/mtrtag remove pids <preset_id> <tag>
/mtrtag export pids
```

For example:

```text
/mtrtag add pids rv_pids express
/mtrtag remove pids rv_pids express
```

Tab completion lists IDs from JCM's currently loaded built-in and custom presets. Tags may contain spaces because the final argument is read as a whole. The command rejects IDs that are not currently loaded by JCM.

Local tags are saved in `config/jcm_pids_tag_filter/local-tags.json` and apply immediately; reopen the preset selector to refresh its filter choices. `remove` only removes a tag from this local override; it does not remove a tag supplied by resource-pack metadata. Export writes the local overrides in pack-metadata format to `config/jcm_pids_tag_filter/export/packs/local-tags.json`, which can be copied into a resource pack under `assets/jcm_pids_tag_filter/packs/`.

The export subcommand is `/mtrtag export pids` rather than `/mtrtag export` so it can coexist with MTR Category Filter's existing `/mtrtag export` command without replacing its behavior.

### Compatibility and build

This addon targets the JCM 2.3.0+1.20.1 PIDS preset API and `PIDSPresetScreen`. JCM is a required runtime dependency and is not bundled. The mixin depends on JCM's screen internals; other JCM versions are not supported. This mod and JCM should be installed client-side.

With JDK 17 or newer, run `./gradlew test build`. Gradle resolves Minecraft/Fabric, MTR 4.0.5, and JCM 2.3.0+1.20.1 from public repositories.

## 简体中文

### 安装与快速开始

1. 为 Minecraft 1.20.1 安装 Fabric、Fabric API、MTR 4.0.5 和 JCM 2.3.0+1.20.1。
2. 将 `jcm-pids-tag-filter-1.0.0.jar` 放入 Minecraft 的 `mods` 文件夹，然后启动游戏。
3. 打开 PIDS 预设选择界面。展开 **Filters**，选择标签或来源资源包；也可以搜索 `tag:<文本>` 或 `pack:<文本>`。
4. 若要为已加载的预设添加本地标签，运行 `/mtrtag add pids rv_pids express`。重新打开预设选择界面后即可使用该标签。

运行 `/mtrtag remove pids rv_pids express` 可移除此本地标签；运行 `/mtrtag export pids` 可导出本地标签以便分享。请将 `rv_pids` 替换为你所安装预设的实际 ID；使用 Tab 补全可查看可用 ID。

### 资源包元数据

每个资源包可在 `assets/jcm_pids_tag_filter/packs/<文件名>.json` 中添加一个 JSON 文档。`pack.id` 必须与 JCM 加载该资源 JSON 时使用的资源包名称一致。资源包标签会应用于该资源包提供的所有已加载预设；单个预设的标签会与资源包标签叠加。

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

预设 ID 和显示名称来自 JCM 当前已加载的预设管理器。元数据中的预设 ID 不区分大小写。重载资源包时，本模组会从 JCM 的 `assets/jsblock/joban_custom_resources.json` 资源中读取来源资源包名称。没有匹配元数据的预设仍可按来源资源包名称筛选；多个元数据文档提供的标签会合并。修改元数据后，请重载资源包并重新打开 PIDS 预设选择界面。

在 PIDS 预设选择界面中展开 **Filters**，即可选择标签或没有标签的来源资源包。原有搜索框还支持 `tag:<文本>` 和 `pack:<文本>`；普通文本仍用于搜索预设名称。选择的筛选条件会与搜索文本同时生效。

### 游戏内本地标签

本模组使用与 MTR Category Filter 相同的 `/mtrtag` 命令根节点，并以 `pids` 表示 PIDS 预设：

```text
/mtrtag add pids <preset_id> <tag>
/mtrtag remove pids <preset_id> <tag>
/mtrtag export pids
```

例如：

```text
/mtrtag add pids rv_pids express
/mtrtag remove pids rv_pids express
```

Tab 补全会列出 JCM 当前加载的内置和自定义预设 ID。最后一个参数会作为完整标签读取，因此标签可以包含空格。命令会拒绝 JCM 当前未加载的预设 ID。

本地标签保存在 `config/jcm_pids_tag_filter/local-tags.json`，添加或移除后会立即生效；重新打开预设选择界面即可刷新筛选选项。`remove` 只会移除本地覆盖项中的标签，不会移除资源包元数据提供的标签。导出文件采用资源包元数据格式，保存至 `config/jcm_pids_tag_filter/export/packs/local-tags.json`；可将其复制到资源包的 `assets/jcm_pids_tag_filter/packs/` 目录。

导出命令使用 `/mtrtag export pids`，而不是 `/mtrtag export`，以便与 MTR Category Filter 已有的 `/mtrtag export` 命令共存，不覆盖其行为。

### 兼容性与构建

本模组针对 JCM 2.3.0+1.20.1 的 PIDS 预设 API 和 `PIDSPresetScreen`。JCM 是必需的运行时依赖，不会打包在本模组中。Mixin 依赖 JCM 的界面内部实现，因此不支持其他 JCM 版本。本模组和 JCM 都应安装在客户端。

使用 JDK 17 或更高版本运行 `./gradlew test build`。Gradle 会从公开仓库解析 Minecraft/Fabric、MTR 4.0.5 和 JCM 2.3.0+1.20.1。
