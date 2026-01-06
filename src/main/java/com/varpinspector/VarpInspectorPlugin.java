package com.varpinspector;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.inject.Provides;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.IndexDataBase;
import net.runelite.api.VarbitComposition;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

import javax.inject.Inject;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

@Slf4j
@PluginDescriptor(
	name = "Varp Inspector",
	description = "Displays the current state of a specific varp and its varbits",
	tags = {"varp", "varbit", "debug", "developer"}
)
public class VarpInspectorPlugin extends Plugin
{
	private static final int VARBITS_ARCHIVE_ID = 14;

	private static final Map<Integer, String> VARP_NAMES = loadNames("/com/varpinspector/varp_names.properties");
	private static final Map<Integer, String> VARBIT_NAMES = loadNames("/com/varpinspector/varbit_names.properties");

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private VarpInspectorOverlay overlay;

	@Inject
	private VarpInspectorConfig config;

	@Getter
	private Multimap<Integer, Integer> varpToVarbits = HashMultimap.create();

	@Getter
	private Map<Integer, VarbitComposition> varbitCompositions = new HashMap<>();

	@Provides
	VarpInspectorConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(VarpInspectorConfig.class);
	}

	@Override
	protected void startUp() throws Exception
	{
		overlayManager.add(overlay);
		clientThread.invoke(this::buildVarbitIndex);
	}

	@Override
	protected void shutDown() throws Exception
	{
		overlayManager.remove(overlay);
		varpToVarbits.clear();
		varbitCompositions.clear();
	}

	private void buildVarbitIndex()
	{
		varpToVarbits.clear();
		varbitCompositions.clear();

		IndexDataBase indexVarbits = client.getIndexConfig();
		final int[] varbitIds = indexVarbits.getFileIds(VARBITS_ARCHIVE_ID);

		for (int id : varbitIds)
		{
			VarbitComposition varbit = client.getVarbit(id);
			if (varbit != null)
			{
				varpToVarbits.put(varbit.getIndex(), id);
				varbitCompositions.put(id, varbit);
			}
		}

		log.info("Built varbit index with {} varbits across {} varps", varbitCompositions.size(), varpToVarbits.keySet().size());
	}

	public int getVarpValue(int varpIndex)
	{
		int[] varps = client.getVarps();
		if (varps == null || varpIndex < 0 || varpIndex >= varps.length)
		{
			return 0;
		}
		return varps[varpIndex];
	}

	public int getVarbitValue(int varbitId)
	{
		return client.getVarbitValue(varbitId);
	}

	public VarbitComposition getVarbitComposition(int varbitId)
	{
		return varbitCompositions.get(varbitId);
	}

	public String getVarpName(int varpIndex)
	{
		return VARP_NAMES.get(varpIndex);
	}

	public String getVarbitName(int varbitId)
	{
		return VARBIT_NAMES.get(varbitId);
	}

	private static Map<Integer, String> loadNames(String resourcePath)
	{
		Map<Integer, String> names = new HashMap<>();
		try (InputStream is = VarpInspectorPlugin.class.getResourceAsStream(resourcePath))
		{
			if (is == null)
			{
				log.warn("Could not find resource: {}", resourcePath);
				return names;
			}

			Properties props = new Properties();
			props.load(is);

			for (String key : props.stringPropertyNames())
			{
				try
				{
					names.put(Integer.parseInt(key), props.getProperty(key));
				}
				catch (NumberFormatException e)
				{
					// Skip invalid entries
				}
			}

			log.info("Loaded {} names from {}", names.size(), resourcePath);
		}
		catch (IOException e)
		{
			log.warn("Failed to load names from {}", resourcePath, e);
		}
		return names;
	}
}