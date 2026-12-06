package com.unittesting.parking.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class CarParkTest {

    @Test
    void unParkingCompletNeGenerePasDeTicket() {
        Fixture fixture = new Fixture(1);
        fixture.parking.enter();
        fixture.entree.ouvertures = 0;

        assertThat(fixture.parking.enter()).isEmpty();
        assertThat(fixture.entree.ouvertures).isZero();
        assertThat(fixture.imprimante.tickets).hasSize(1);
    }

    @Test
    void laSortieLibereUnePlace() {
        Fixture fixture = new Fixture(1);
        Ticket ticket = fixture.parking.enter().orElseThrow();

        assertThat(fixture.parking.exit(ticket)).isTrue();
        assertThat(fixture.parking.freeSpaces()).isEqualTo(1);
    }

    @Test
    void lesNumerosDeTicketNeSontPasReutilises() {
        Fixture fixture = new Fixture(1);
        Ticket premier = fixture.parking.enter().orElseThrow();
        fixture.parking.exit(premier);

        Ticket second = fixture.parking.enter().orElseThrow();

        assertThat(second.number()).isEqualTo(2);
    }

    private static class Fixture {
        private final BarrierFausse entree = new BarrierFausse();
        private final ImprimanteFausse imprimante = new ImprimanteFausse();
        private final CarPark parking;

        private Fixture(int capacity) {
            Clock clock = Clock.fixed(Instant.parse("2026-12-06T09:00:00Z"), ZoneId.of("Europe/Paris"));
            parking = new CarPark(capacity, clock, new Tariff(), entree, new BarrierFausse(),
                    imprimante, cents -> true);
        }
    }

    private static class BarrierFausse implements Barrier {
        private int ouvertures;

        @Override
        public void open() { ouvertures++; }
    }

    private static class ImprimanteFausse implements TicketPrinter {
        private final List<Ticket> tickets = new ArrayList<>();

        @Override
        public void print(Ticket ticket) { tickets.add(ticket); }
    }
}
