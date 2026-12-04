package com.soraaris.jcmpidstagfilter;

import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

public final class PidsTagResourceReloadListener implements SimpleSynchronousResourceReloadListener {
	@Override
	public Identifier getFabricId() {
		return new Identifier(PidsTagCatalog.MOD_ID, "pids_tags");
	}

	@Override
	public void reload(ResourceManager manager) {
		PidsTagCatalog.reload(manager);
	}
}
