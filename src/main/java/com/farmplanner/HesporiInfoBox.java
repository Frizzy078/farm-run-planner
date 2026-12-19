package com.farmplanner;

import java.awt.Color;
import java.awt.image.BufferedImage;
import net.runelite.client.ui.overlay.infobox.InfoBox;

/** Klein vakje in beeld met de tijd tot Hespori klaar is. */
class HesporiInfoBox extends InfoBox
{
	private final FarmPlannerPlugin plugin;

	HesporiInfoBox(BufferedImage image, FarmPlannerPlugin plugin)
	{
		super(image, plugin);
		this.plugin = plugin;
	}

	@Override
	public String getText()
	{
		long left = HesporiTimer.readyAt(plugin.getHesporiPlantedAt()) - System.currentTimeMillis();
		if (left <= 0)
		{
			return plugin.getLanguage().t("Ready", "Klaar");
		}
		long hours = left / 3_600_000L;
		return hours > 0 ? hours + plugin.getLanguage().t("h", "u") : (left / 60_000L + 1) + "m";
	}

	@Override
	public Color getTextColor()
	{
		return HesporiTimer.readyAt(plugin.getHesporiPlantedAt()) <= System.currentTimeMillis()
			? Color.GREEN : Color.WHITE;
	}

	@Override
	public String getTooltip()
	{
		return HesporiTimer.status(plugin.getHesporiPlantedAt(), System.currentTimeMillis(), plugin.getLanguage());
	}

	@Override
	public boolean render()
	{
		return plugin.getHesporiPlantedAt() != HesporiTimer.NONE && plugin.getConfig().hesporiInfoBox();
	}
}
