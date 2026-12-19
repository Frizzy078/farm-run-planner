package com.farmplanner;

import static org.junit.Assert.assertEquals;

import net.runelite.api.gameval.ObjectID;
import org.junit.Test;

public class HesporiTimerTest
{
	private static final long NOW = 1_000_000_000_000L;
	private static final long HOUR = 3_600_000L;

	@Test
	public void plantedJustNowIsReadyIn32Hours()
	{
		long planted = HesporiTimer.reconcile(HesporiTimer.NONE, HesporiTimer.Stage.GROWING_0, NOW);
		assertEquals(NOW, planted);
		assertEquals(NOW + 32 * HOUR, HesporiTimer.readyAt(planted));
		assertEquals("Hespori: klaar over 1d 8u", HesporiTimer.status(planted, NOW, Language.DUTCH));
		assertEquals("Hespori: ready in 5h 0m", HesporiTimer.status(planted, NOW + 27 * HOUR, Language.ENGLISH));
	}

	@Test
	public void keepsSavedTimeWhenStageFitsAndCorrectsWhenNot()
	{
		long planted = NOW - 12 * HOUR; // fase 1 loopt van 10u40 tot 21u20
		assertEquals(planted, HesporiTimer.reconcile(planted, HesporiTimer.Stage.GROWING_1, NOW));
		// opgeslagen tijd past niet bij fase 2: schatten vanaf het begin van fase 2
		assertEquals(NOW - 2 * HesporiTimer.STAGE_MILLIS,
			HesporiTimer.reconcile(NOW - HOUR, HesporiTimer.Stage.GROWING_2, NOW));
	}

	@Test
	public void readyAndEmptyStages()
	{
		long ready = HesporiTimer.reconcile(NOW - HOUR, HesporiTimer.Stage.READY, NOW);
		assertEquals(NOW, HesporiTimer.readyAt(ready));
		assertEquals("Hespori: KLAAR!", HesporiTimer.status(ready, NOW, Language.DUTCH));
		assertEquals(HesporiTimer.NONE, HesporiTimer.reconcile(NOW - HOUR, HesporiTimer.Stage.EMPTY, NOW));
		assertEquals(HesporiTimer.Stage.READY, HesporiTimer.stageFor(ObjectID.HESPORI_PLANT_FULLYGROWN));
		assertEquals(HesporiTimer.Stage.EMPTY, HesporiTimer.stageFor(ObjectID.HESPORI_PLANT_DEAD));
	}
}
