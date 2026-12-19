package com.farmplanner;

import net.runelite.api.gameval.ObjectID;

/**
 * Rekent uit wanneer Hespori klaar is. Werkt met de echte tijd (wanneer geplant),
 * dus de timer loopt door als je uitgelogd bent. Puur Java, zodat het los te testen is.
 */
public final class HesporiTimer
{
	/** Eén groeifase van Hespori: 640 minuten. */
	static final long STAGE_MILLIS = 640L * 60_000L;
	/** Hespori heeft 3 fases: 1.920 minuten (32 uur). */
	static final long GROW_MILLIS = 3 * STAGE_MILLIS;
	/** Geen timer. */
	static final long NONE = 0;

	enum Stage
	{
		/** Leeg, onkruid of dood: geen timer. */
		EMPTY,
		/** Groeit; het getal is de fase (0 = net geplant). */
		GROWING_0,
		GROWING_1,
		GROWING_2,
		READY,
		/** Onbekend object: niets aanpassen. */
		UNKNOWN
	}

	private HesporiTimer()
	{
	}

	/** Welk stadium hoort bij het object dat de Hespori-patch nu laat zien. */
	static Stage stageFor(int objectId)
	{
		switch (objectId)
		{
			case ObjectID.HESPORI_PATCH_SEED:
				return Stage.GROWING_0;
			case ObjectID.HESPORI_PLANT_1:
				return Stage.GROWING_1;
			case ObjectID.HESPORI_PLANT_2:
				return Stage.GROWING_2;
			case ObjectID.HESPORI_PLANT_FULLYGROWN:
				return Stage.READY;
			case ObjectID.HESPORI_PATCH_WEEDS_1:
			case ObjectID.HESPORI_PATCH_WEEDS_2:
			case ObjectID.HESPORI_PATCH_WEEDS_3:
			case ObjectID.HESPORI_PATCH_WEEDED:
			case ObjectID.HESPORI_PLANT_DEAD:
				return Stage.EMPTY;
			default:
				return Stage.UNKNOWN;
		}
	}

	/**
	 * Past de planttijd aan op wat je in de wereld ziet.
	 *
	 * @param plantedAt opgeslagen planttijd (ms), of NONE
	 * @return de nieuwe planttijd, of NONE als er niets groeit
	 */
	static long reconcile(long plantedAt, Stage stage, long now)
	{
		switch (stage)
		{
			case EMPTY:
				return NONE;
			case READY:
				return plantedAt == NONE || plantedAt + GROW_MILLIS > now ? now - GROW_MILLIS : plantedAt;
			case GROWING_0:
			case GROWING_1:
			case GROWING_2:
				int k = stage.ordinal() - Stage.GROWING_0.ordinal();
				long elapsed = now - plantedAt;
				// Klopt de opgeslagen tijd ongeveer met deze fase? Dan houden (groeien gaat in vaste stappen).
				boolean fits = plantedAt != NONE
					&& elapsed >= (k - 1) * STAGE_MILLIS
					&& elapsed < (k + 1) * STAGE_MILLIS;
				return fits ? plantedAt : now - k * STAGE_MILLIS;
			default:
				return plantedAt;
		}
	}

	/** Tijdstip waarop Hespori klaar is, of NONE. */
	static long readyAt(long plantedAt)
	{
		return plantedAt == NONE ? NONE : plantedAt + GROW_MILLIS;
	}

	/** Bijv. "5h 12m" / "5u 12m", of "1d 3h" bij meer dan een dag. */
	static String formatRemaining(long millis, Language lang)
	{
		long minutes = Math.max(0, (millis + 59_999) / 60_000);
		long hours = minutes / 60;
		String h = lang.t("h", "u");
		if (hours >= 24)
		{
			return (hours / 24) + "d " + (hours % 24) + h;
		}
		if (hours > 0)
		{
			return hours + h + " " + (minutes % 60) + "m";
		}
		return minutes + "m";
	}

	/** Korte tekst voor het paneel. */
	static String status(long plantedAt, long now, Language lang)
	{
		if (plantedAt == NONE)
		{
			return lang.t("Hespori: no timer", "Hespori: geen timer");
		}
		long left = readyAt(plantedAt) - now;
		if (left <= 0)
		{
			return lang.t("Hespori: READY!", "Hespori: KLAAR!");
		}
		return lang.t("Hespori: ready in ", "Hespori: klaar over ") + formatRemaining(left, lang);
	}
}
