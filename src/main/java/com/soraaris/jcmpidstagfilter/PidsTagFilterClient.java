package com.soraaris.jcmpidstagfilter;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.resource.ResourceType;

public final class PidsTagFilterClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		PidsTagCatalog.loadLocalTags();
		ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(new PidsTagResourceReloadListener());
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> PidsTagCommand.register(dispatcher));
	}
}
