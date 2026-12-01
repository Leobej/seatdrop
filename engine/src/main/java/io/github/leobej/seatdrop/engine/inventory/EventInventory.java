package io.github.leobej.seatdrop.engine.inventory;

import io.github.leobej.seatdrop.engine.inventory.states.*;
import io.github.leobej.seatdrop.engine.venue.SeatId;
import io.github.leobej.seatdrop.engine.venue.Venue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class EventInventory {
    private final Map<SeatId, SeatState> seats = new HashMap<>(); // every seat of the venue
    private final Map<HoldId, Hold> holds = new HashMap<>();      // active holds, by ID
    private final Clock clock;
    private final int maxSeatsPerCustomer;
    private final Duration holdDuration;

    public EventInventory(Venue venue, Clock clock, int maxSeatsPerCustomer, Duration holdDuration) {
        this.clock = clock;
        this.maxSeatsPerCustomer = maxSeatsPerCustomer;
        this.holdDuration = holdDuration;

        venue.getSeats().forEach(seat -> seats.put(seat, new Available()));
    }

    public SeatState stateOf(SeatId seat) {
        SeatState state = seats.get(seat);
        if (state == null) {
            throw new IllegalArgumentException("Unknown seat: " + seat.label());
        }
        if (state instanceof Held h && !clock.instant().isBefore(h.getExpiresAt())) {
            return new Available();
        }
        return state;
    }

    public Hold hold(CustomerId customer, Set<SeatId> requestedSeats) {
        Objects.requireNonNull(customer, "customer");
        Objects.requireNonNull(requestedSeats, "requestedSeats");
        if (requestedSeats.isEmpty()) {
            throw new IllegalArgumentException("seats can't be empty");
        }
        Instant now = clock.instant();

        for (SeatId seat : requestedSeats) {
            SeatState state = seats.get(seat);
            if (state == null) {
                throw new IllegalArgumentException("Unknown seat: " + seat.label());
            }
            if (!isFree(state, now)) {
                throw new IllegalStateException("Seat not available: " + seat.label());
            }
        }

        int alreadyHas = seatsOwnedBy(customer, now);
        if (alreadyHas + requestedSeats.size() > maxSeatsPerCustomer) {
            throw new IllegalStateException("Customer would exceed the limit of " + maxSeatsPerCustomer + " seats");
        }

        Hold hold = new Hold(HoldId.newId(), customer, requestedSeats, now.plus(holdDuration));
        for (SeatId seat : requestedSeats) {
            seats.put(seat, new Held(hold.getId(), customer, hold.getExpiresAt()));
        }
        holds.put(hold.getId(), hold);
        return hold;
    }

    private boolean isFree(SeatState state, Instant now) {
        return switch (state) {
            case Available a -> true;
            case Held h -> !now.isBefore(h.getExpiresAt());
            case Sold s -> false;
        };
    }


    private int seatsOwnedBy(CustomerId customer, Instant now) {
        int count = 0;
        for (SeatState state : seats.values()) {
            if (state instanceof Held h && h.getCustomer().equals(customer) && now.isBefore(h.getExpiresAt())) {
                count++;
            } else if (state instanceof Sold s && s.getCustomer().equals(customer)) {
                count++;
            }
        }
        return count;
    }

    public void release(HoldId holdId) {
        Hold hold = holds.remove(holdId);
        if (hold == null) {
            throw new IllegalArgumentException("Unknown hold: " + holdId);
        }
        for (SeatId seat : hold.getSeats()) {
            if (seats.get(seat) instanceof Held h && h.getHoldId().equals(holdId)) {
                seats.put(seat, new Available());
            }
        }
    }

    public void confirm(HoldId holdId) {
        Hold hold = holds.get(holdId);
        if (hold == null) {
            throw new IllegalArgumentException("Unknown hold: " + holdId);
        }
        if (!clock.instant().isBefore(hold.getExpiresAt())) {
            throw new IllegalStateException("Hold has expired");
        }
        for (SeatId seat : hold.getSeats()) {
            seats.put(seat, new Sold(holdId, hold.getCustomer()));
        }
        holds.remove(holdId);
    }
}
