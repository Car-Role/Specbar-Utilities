package com.specbar;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Follows the granite maul's special attack: what is prepared now, and what the last clicks did.
 * <p>
 * Turning the bar on prepares one special attack. Turning it off again prepares two for a few
 * ticks. The game does not say when either one fires, so that is read from the energy it costs.
 */
class GraniteMaulTracker
{
    enum State
    {
        OFF, ONE_READY, TWO_READY, NO_ENERGY
    }

    // How long two special attacks stay prepared after the bar is turned off
    static final int DOUBLE_SPEC_TICKS = 3;
    // How long the last result stays relevant after the maul is put away
    private static final int RESULT_TICKS = 10;
    // Energy that can come back in the same tick as a special attack
    private static final int REGENERATION = 100;
    // A click older than this has reached the server
    private static final long MAX_DELAY_MS = 600;

    private int weapon = -1;
    // Energy for one special attack, or 0 when no granite maul is equipped
    private int cost;
    private int energy = -1;
    private boolean armed;
    private int doubleSpecTicksLeft;

    // When each click was made that has not been matched to a game tick yet
    private final Deque<Long> pendingClicks = new ArrayDeque<>();
    // How old a click has to be when a tick arrives to have been part of it. Learned from play.
    private long delayMs = 60;

    // The last series of clicks: how many landed on each tick, and what came of them
    private final List<Integer> clicksPerTick = new ArrayList<>();
    private int specsFired;
    private boolean firstTickFired;
    private int quietTicks;
    private boolean seriesEnded = true;

    void reset()
    {
        weapon = -1;
        cost = 0;
        energy = -1;
        armed = false;
        doubleSpecTicksLeft = 0;
        pendingClicks.clear();
        clearSeries();
        seriesEnded = true;
    }

    /**
     * The player clicked the special attack bar or orb. Clicks count with any weapon, because the
     * maul is often equipped by a click in the same tick.
     */
    void onClick(long now)
    {
        pendingClicks.add(now);
    }

    /**
     * @param newWeapon the equipped weapon
     * @param newCost   the energy its special attack costs if it is a granite maul, otherwise 0
     * @param newArmed  whether the game has the special attack bar turned on
     * @param newEnergy special attack energy, where 1000 is full
     */
    void onTick(int newWeapon, int newCost, boolean newArmed, int newEnergy, long now)
    {
        boolean switched = newWeapon != weapon;
        boolean wasArmed = armed && !switched; // Switching weapons turns the bar off
        int specs = countSpecs(newCost, newEnergy);
        int landed = takeLandedClicks(wasArmed != newArmed, specs, now);

        if (switched || specs > 0)
        {
            doubleSpecTicksLeft = 0;
        }
        else if (doubleSpecTicksLeft > 0)
        {
            doubleSpecTicksLeft--;
        }
        if (specs == 0 && landed >= (wasArmed ? 1 : 2))
        {
            doubleSpecTicksLeft = DOUBLE_SPEC_TICKS;
        }

        // The maul can fire and be put away in the same tick
        if (newCost > 0 || specs > 0)
        {
            recordTick(landed, specs);
        }
        else if (!clicksPerTick.isEmpty() || specsFired > 0)
        {
            quietTicks++;
        }
        if (newCost == 0)
        {
            doubleSpecTicksLeft = 0;
            seriesEnded = true;
        }

        weapon = newWeapon;
        cost = newCost;
        armed = newArmed;
        energy = newEnergy;
    }

    private int countSpecs(int newCost, int newEnergy)
    {
        // Without the maul now, only a maul that was just clicked with can have used the energy
        int usedCost = newCost > 0 ? newCost : !pendingClicks.isEmpty() || !seriesEnded ? cost : 0;
        int used = energy - newEnergy;
        return energy < 0 || used <= 0 || usedCost <= 0 ? 0 : (used + REGENERATION) / usedCost;
    }

    /**
     * Removes the pending clicks that were part of this tick, and returns how many there were.
     * A click made just before the tick arrives was still on its way to the server, so it belongs
     * to the next one. Each click flips the bar, so whether the bar flipped tells odd from even.
     */
    private int takeLandedClicks(boolean flipped, int specs, long now)
    {
        List<Long> clicks = new ArrayList<>(pendingClicks);
        int count = clicks.size();
        int best = count;
        long bestDistance = Long.MAX_VALUE;
        long bestDelay = delayMs;

        for (int landed = 0; landed <= count; landed++)
        {
            // Firing also turns the bar off, so then it says nothing about the clicks
            if (specs == 0 && (landed % 2 == 1) != flipped)
            {
                continue;
            }
            // This many landed if the delay is between the age of the first late click and
            // that of the last click in time
            long min = landed == count ? 0 : now - clicks.get(landed) + 1;
            long max = landed == 0 ? Long.MAX_VALUE : now - clicks.get(landed - 1);
            if (min > MAX_DELAY_MS)
            {
                continue;
            }
            long delay = Math.min(Math.max(delayMs, min), max);
            long distance = Math.abs(delay - delayMs);
            if (distance < bestDistance)
            {
                best = landed;
                bestDistance = distance;
                bestDelay = delay;
            }
        }

        if (specs == 0)
        {
            delayMs = bestDelay;
        }
        for (int i = 0; i < best; i++)
        {
            pendingClicks.remove();
        }
        return best;
    }

    private void recordTick(int landed, int specs)
    {
        if (landed > 0 && (seriesEnded || quietTicks >= DOUBLE_SPEC_TICKS))
        {
            clearSeries();
        }
        if (landed > 0 || !clicksPerTick.isEmpty() && quietTicks < DOUBLE_SPEC_TICKS)
        {
            clicksPerTick.add(landed);
        }
        specsFired += specs;
        firstTickFired |= specs > 0 && landed > 0 && clicksPerTick.size() == 1;
        quietTicks = landed > 0 || specs > 0 ? 0 : quietTicks + 1;
        seriesEnded = false;
    }

    private void clearSeries()
    {
        clicksPerTick.clear();
        specsFired = 0;
        firstTickFired = false;
        quietTicks = 0;
    }

    boolean isMaulEquipped()
    {
        return cost > 0;
    }

    int getCost()
    {
        return cost;
    }

    /**
     * What is prepared now, counting clicks that the server has not answered yet
     */
    State getState()
    {
        if (cost <= 0)
        {
            return State.OFF;
        }

        boolean on = armed;
        boolean doubled = doubleSpecTicksLeft > 0;
        for (int i = 0; i < pendingClicks.size(); i++)
        {
            doubled |= on;
            on = !on;
        }

        int prepared = doubled ? 2 : on ? 1 : 0;
        if (prepared == 0)
        {
            return State.OFF;
        }
        int ready = Math.min(prepared, energy / cost);
        return ready == 0 ? State.NO_ENERGY : ready == 1 ? State.ONE_READY : State.TWO_READY;
    }

    boolean hasResult()
    {
        return (!clicksPerTick.isEmpty() || specsFired > 0) && (cost > 0 || quietTicks < RESULT_TICKS);
    }

    /**
     * @return how the last clicks were spread over game ticks, or an empty string if there were none
     */
    String describeClicks()
    {
        int total = 0;
        int ticks = 0;
        for (int i = 0; i < clicksPerTick.size(); i++)
        {
            total += clicksPerTick.get(i);
            if (clicksPerTick.get(i) > 0)
            {
                ticks = i + 1;
            }
        }

        if (total <= 1)
        {
            return total == 0 ? "" : "1 click";
        }
        if (ticks == 1)
        {
            return total + " clicks in 1 tick";
        }
        if (total == 2)
        {
            return ticks == 2 ? "2 clicks, 1 tick apart" : "2 clicks, " + (ticks - 1) + " ticks apart";
        }
        if (ticks == 2)
        {
            int first = clicksPerTick.get(0);
            return first + (first == 1 ? " click" : " clicks") + ", then " + clicksPerTick.get(1) + " a tick later";
        }
        return total + " clicks over " + ticks + " ticks";
    }

    /**
     * @return why the clicks may not have done what the player expected, or an empty string
     */
    String describeReason()
    {
        int first = clicksPerTick.isEmpty() ? 0 : clicksPerTick.get(0);
        int second = clicksPerTick.size() < 2 ? 0 : clicksPerTick.get(1);
        boolean onlyTwoTicks = clicksPerTick.stream().skip(2).allMatch(clicks -> clicks == 0);
        if (!onlyTwoTicks)
        {
            return "";
        }

        if (first == 2 && second == 0 && specsFired == 0 && (cost <= 0 || energy >= cost))
        {
            return "A double click doesn't fire by itself";
        }
        if (first == 1 && second == 2)
        {
            return firstTickFired
                ? "Split across ticks: the first click fired alone"
                : "Split across ticks: a single, then a double click";
        }
        if (first == 2 && second == 1)
        {
            return "Split across ticks: a double, then a single click";
        }
        return "";
    }

    String describeOutcome()
    {
        if (specsFired > 0)
        {
            return specsFired == 1 ? "1 spec fired" : specsFired + " specs fired";
        }
        if (cost > 0 && energy < cost)
        {
            return "No spec, not enough energy";
        }
        if (cost > 0 && quietTicks < DOUBLE_SPEC_TICKS)
        {
            return "No spec yet";
        }
        return armed && cost > 0 ? "No spec, bar left on" : "No spec, bar ended off";
    }
}
