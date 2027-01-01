package io.github.brainage04.brainage_combat.protocol;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.scores.Team;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public enum RaceBoatCollision {
    ;

    public static final @NotNull String TEAM_PREFIX = "bm_";

    public static boolean passesThrough(final @NotNull Entity boat, final @NotNull Entity other) {
        final Team own = raceTeam(boat);
        if (own == null) {
            return false;
        }
        final Entity root = other.getRootVehicle();
        if (!(root instanceof AbstractBoat) || !sameMatch(own, raceTeam(root))) {
            return false;
        }
        return root == other || sameMatch(own, raceTeam(other));
    }

    private static @Nullable Team raceTeam(final @NotNull Entity entity) {
        final Team team = entity.getTeam();
        return team != null && matchEnd(team.getName()) > 0 ? team : null;
    }

    private static boolean sameMatch(final @NotNull Team own, final @Nullable Team other) {
        if (other == null) {
            return false;
        }
        final String a = own.getName();
        final String b = other.getName();
        final int end = matchEnd(a);
        return end == matchEnd(b) && a.regionMatches(0, b, 0, end);
    }

    private static int matchEnd(final @NotNull String name) {
        final int start = TEAM_PREFIX.length();
        final int end = name.lastIndexOf('_');
        if (!name.startsWith(TEAM_PREFIX)
                || !digits(name, start, end)
                || !digits(name, end + 1, name.length())) {
            return -1;
        }
        return end;
    }

    private static boolean digits(final @NotNull String name, final int from, final int to) {
        if (from >= to) {
            return false;
        }
        for (int i = from; i < to; i++) {
            final char c = name.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }
}
