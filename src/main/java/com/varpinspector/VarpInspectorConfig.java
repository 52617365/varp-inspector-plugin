package com.varpinspector;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("varpinspector")
public interface VarpInspectorConfig extends Config
{
	@ConfigItem(
		keyName = "watchedVarp",
		name = "Varp ID",
		description = "The varp ID to display. Set to -1 to hide the overlay.",
		position = 1
	)
	default int watchedVarp()
	{
		return -1;
	}

	@ConfigItem(
		keyName = "showOnlyNonZeroVarbits",
		name = "Only Non-Zero Varbits",
		description = "Only show varbits that have a non-zero value",
		position = 2
	)
	default boolean showOnlyNonZeroVarbits()
	{
		return false;
	}
}
