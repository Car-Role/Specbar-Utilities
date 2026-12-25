package com.specbar;

import com.specbar.GraniteMaulTracker.State;
import java.util.Arrays;
import java.util.Collections;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class GraniteMaulTrackerTest
{
    private static final int WHIP = 1;
    private static final int MAUL = 2;
    private static final int TICK = 600;

    private final GraniteMaulTracker maul = new GraniteMaulTracker();
    private int cost = 500;
    private long now = 10_000;

    @Before
    public void equip()
    {
        tick(MAUL, false, 1000);
    }

    private void tick(int weapon, boolean armed, int energy)
    {
        now += TICK;
        maul.onTick(weapon, weapon == MAUL ? cost : 0, armed, energy, now);
    }

    // Clicks this many milliseconds before the next tick arrives
    private void click(int... before)
    {
        for (int ms : before)
        {
            maul.onClick(now + TICK - ms);
        }
    }

    @Test
    public void testTurningTheBarOnReadiesOne()
    {
        click(300);
        assertEquals(State.ONE_READY, maul.getState()); // Before the server answers
        tick(MAUL, true, 1000);
        assertEquals(State.ONE_READY, maul.getState());
        assertEquals("1 click", maul.describeClicks());
        assertEquals("No spec yet", maul.describeOutcome());
    }

    @Test
    public void testOnAndOffReadiesTwoForThreeTicks()
    {
        click(400, 300);
        assertEquals(State.TWO_READY, maul.getState());
        tick(MAUL, false, 1000);
        for (int i = 0; i < GraniteMaulTracker.DOUBLE_SPEC_TICKS; i++)
        {
            assertEquals(State.TWO_READY, maul.getState());
            tick(MAUL, false, 1000);
        }
        assertEquals(State.OFF, maul.getState());
        assertEquals("2 clicks in 1 tick", maul.describeClicks());
        assertEquals("No spec, bar ended off", maul.describeOutcome());
    }

    @Test
    public void testOnAndOffOnSeparateTicks()
    {
        click(300);
        tick(MAUL, true, 1000);
        click(300);
        tick(MAUL, false, 1000);
        assertEquals(State.TWO_READY, maul.getState());
        assertEquals("2 clicks, 1 tick apart", maul.describeClicks());
    }

    @Test
    public void testEnergyLimitsWhatIsReady()
    {
        cost = 600;
        tick(MAUL, false, 1000);
        click(400, 300);
        tick(MAUL, false, 1000);
        assertEquals(State.ONE_READY, maul.getState());
        tick(MAUL, false, 400);
        assertEquals("1 spec fired", maul.describeOutcome());
        assertEquals(State.OFF, maul.getState());
    }

    @Test
    public void testNotEnoughEnergy()
    {
        maul.reset();
        tick(MAUL, false, 400);
        click(300);
        tick(MAUL, true, 400);
        assertEquals(State.NO_ENERGY, maul.getState());
        assertEquals("No spec, not enough energy", maul.describeOutcome());
    }

    @Test
    public void testTripleClickInOneTick()
    {
        click(500, 400, 300);
        tick(MAUL, false, 0);
        assertEquals("3 clicks in 1 tick", maul.describeClicks());
        assertEquals("2 specs fired", maul.describeOutcome());
        assertEquals(State.OFF, maul.getState());
    }

    @Test
    public void testThirdClickMissesTheTick()
    {
        click(400, 200, 20);
        tick(MAUL, false, 1000);
        assertEquals("2 clicks in 1 tick", maul.describeClicks());
        tick(MAUL, false, 0);
        assertEquals("2 clicks, then 1 a tick later", maul.describeClicks());
        assertEquals("2 specs fired", maul.describeOutcome());
    }

    @Test
    public void testReasonForSplitTripleClick()
    {
        click(200);
        tick(MAUL, false, 500);
        assertEquals("", maul.describeReason());
        click(400, 300);
        tick(MAUL, false, 500);
        assertEquals("1 click, then 2 a tick later", maul.describeClicks());
        assertEquals("1 spec fired", maul.describeOutcome());
        assertEquals("Split across ticks: the first click fired alone", maul.describeReason());
    }

    @Test
    public void testReasonWhenTheSingleDidNotFire()
    {
        click(200);
        tick(MAUL, true, 1000);
        click(400, 300);
        tick(MAUL, true, 1000);
        assertEquals("Split across ticks: a single, then a double click", maul.describeReason());
    }

    @Test
    public void testReasonForDoubleThenSingle()
    {
        click(400, 300);
        tick(MAUL, false, 1000);
        assertEquals("A double click doesn't fire by itself", maul.describeReason());
        click(300);
        tick(MAUL, false, 0);
        assertEquals("Split across ticks: a double, then a single click", maul.describeReason());
    }

    @Test
    public void testNoReasonWhenTripleClickLands()
    {
        click(500, 400, 300);
        tick(MAUL, false, 0);
        assertEquals("", maul.describeReason());
    }

    @Test
    public void testBarStateCorrectsTheDelay()
    {
        // With a slow connection the bar has not flipped yet, so the click is late
        click(200);
        tick(MAUL, false, 1000);
        assertFalse(maul.hasResult());
        tick(MAUL, true, 1000);
        assertEquals("1 click", maul.describeClicks());

        // From then on that delay is known, even when the bar cannot tell
        for (int i = 0; i < 4; i++)
        {
            tick(MAUL, true, 1000);
        }
        click(180, 150);
        tick(MAUL, true, 1000);
        assertEquals("1 click", maul.describeClicks());
        tick(MAUL, true, 1000);
        assertEquals("2 clicks in 1 tick", maul.describeClicks());
    }

    @Test
    public void testRegenerationInTheSameTick()
    {
        tick(MAUL, false, 900);
        click(300);
        tick(MAUL, false, 500);
        assertEquals("1 spec fired", maul.describeOutcome());
    }

    @Test
    public void testClicksInTheTickTheMaulIsEquipped()
    {
        tick(WHIP, false, 1000);
        click(400, 300, 200);
        tick(MAUL, false, 0);
        assertEquals("3 clicks in 1 tick", maul.describeClicks());
        assertEquals("2 specs fired", maul.describeOutcome());
    }

    @Test
    public void testResultStaysBrieflyAfterSwitchingAway()
    {
        click(300);
        tick(WHIP, false, 500);
        assertFalse(maul.isMaulEquipped());
        assertTrue(maul.hasResult());
        assertEquals("1 spec fired", maul.describeOutcome());
        for (int i = 0; i < 10; i++)
        {
            tick(WHIP, false, 500);
        }
        assertFalse(maul.hasResult());
    }

    @Test
    public void testOtherWeaponsAreIgnored()
    {
        tick(WHIP, false, 1000);
        click(300);
        tick(WHIP, true, 1000);
        tick(WHIP, false, 500);
        assertFalse(maul.hasResult());
        assertEquals(State.OFF, maul.getState());
    }

    @Test
    public void testSwitchingWeaponsCancels()
    {
        click(400, 300);
        tick(MAUL, false, 1000);
        tick(WHIP, false, 1000);
        tick(MAUL, false, 1000);
        assertEquals(State.OFF, maul.getState());
    }

    @Test
    public void testFiringLongAfterTheClickBelongsToIt()
    {
        click(300);
        tick(MAUL, true, 1000);
        for (int i = 0; i < 6; i++)
        {
            tick(MAUL, true, 1000);
        }
        assertEquals("No spec, bar left on", maul.describeOutcome());
        tick(MAUL, false, 500);
        assertEquals("1 click", maul.describeClicks());
        assertEquals("1 spec fired", maul.describeOutcome());
    }

    @Test
    public void testMarkers()
    {
        assertEquals(Collections.singletonList(114), SpecBarOverlay.markerOffsets(600, 190));
        assertEquals(Arrays.asList(95, 188), SpecBarOverlay.markerOffsets(500, 190));
        assertEquals(Collections.emptyList(), SpecBarOverlay.markerOffsets(0, 190));
    }
}
