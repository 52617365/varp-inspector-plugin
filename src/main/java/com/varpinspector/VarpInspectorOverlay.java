package com.varpinspector;

import net.runelite.api.VarbitComposition;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayPriority;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

import javax.inject.Inject;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.util.Collection;

public class VarpInspectorOverlay extends OverlayPanel
{
	private final VarpInspectorPlugin plugin;
	private final VarpInspectorConfig config;

	@Inject
	public VarpInspectorOverlay(VarpInspectorPlugin plugin, VarpInspectorConfig config)
	{
		super(plugin);
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.BOTTOM_LEFT);
		setPriority(OverlayPriority.HIGH);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		int watchedVarp = config.watchedVarp();
		if (watchedVarp < 0)
		{
			return null;
		}

		int varpValue = plugin.getVarpValue(watchedVarp);
		String varpName = plugin.getVarpName(watchedVarp);

		// Title with varp index and name if available
		String title = "Varp " + watchedVarp;
		if (varpName != null)
		{
			title += " (" + varpName + ")";
		}

		panelComponent.getChildren().add(TitleComponent.builder()
			.text(title)
			.color(Color.CYAN)
			.build());

		panelComponent.getChildren().add(LineComponent.builder()
			.left("Value")
			.right(String.valueOf(varpValue))
			.rightColor(Color.WHITE)
			.build());

		panelComponent.getChildren().add(LineComponent.builder()
			.left("Binary")
			.right(Integer.toBinaryString(varpValue))
			.rightColor(Color.LIGHT_GRAY)
			.build());

		// Show varbits within this varp
		Collection<Integer> varbitIds = plugin.getVarpToVarbits().get(watchedVarp);
		if (!varbitIds.isEmpty())
		{
			panelComponent.getChildren().add(LineComponent.builder()
				.left("Varbits")
				.right(String.valueOf(varbitIds.size()) + " total")
				.rightColor(Color.YELLOW)
				.build());

			boolean onlyNonZero = config.showOnlyNonZeroVarbits();

			for (int varbitId : varbitIds)
			{
				int varbitValue = plugin.getVarbitValue(varbitId);

				if (onlyNonZero && varbitValue == 0)
				{
					continue;
				}

				VarbitComposition comp = plugin.getVarbitComposition(varbitId);
				String bitRange = "";
				if (comp != null)
				{
					bitRange = " [" + comp.getLeastSignificantBit() + "-" + comp.getMostSignificantBit() + "]";
				}

				String varbitName = plugin.getVarbitName(varbitId);
				String leftText = String.valueOf(varbitId);
				if (varbitName != null)
				{
					leftText += " " + varbitName;
				}
				leftText += bitRange;

				panelComponent.getChildren().add(LineComponent.builder()
					.left(leftText)
					.leftColor(Color.LIGHT_GRAY)
					.right(String.valueOf(varbitValue))
					.rightColor(varbitValue != 0 ? Color.ORANGE : Color.GRAY)
					.build());
			}
		}
		else
		{
			panelComponent.getChildren().add(LineComponent.builder()
				.left("No varbits")
				.leftColor(Color.GRAY)
				.build());
		}

		return super.render(graphics);
	}
}
