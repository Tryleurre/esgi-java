package com.unittesting.parking.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.time.temporal.ChronoUnit;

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

    @Test
    void leMontantDuEstLeTarifMoinsCeQuiEstDejaPaye() {
        Fixture fixture = new Fixture(1);
        Ticket ticket = fixture.parking.enter().orElseThrow();
        fixture.clock.avancer(2, ChronoUnit.HOURS);
        fixture.parking.pay(ticket);
        fixture.clock.avancer(30, ChronoUnit.MINUTES);

        assertThat(fixture.parking.amountDue(ticket)).isEqualTo(240);
    }

    @Test
    void unPaiementRefuseNeMarquePasLeTicketCommePaye() {
        Fixture fixture = new Fixture(1);
        Ticket ticket = fixture.parking.enter().orElseThrow();
        fixture.clock.avancer(2, ChronoUnit.HOURS);
        fixture.terminal.accepte = false;

        assertThat(fixture.parking.pay(ticket)).isFalse();
        assertThat(ticket.isPaid()).isFalse();
    }

    private static class Fixture {
        private final TestClock clock = new TestClock();
        private final BarrierFausse entree = new BarrierFausse();
        private final ImprimanteFausse imprimante = new ImprimanteFausse();
        private final TerminalFaux terminal = new TerminalFaux(true);
        private final CarPark parking;

        private Fixture(int capacity) {
            parking = new CarPark(capacity, clock, new Tariff(), entree, new BarrierFausse(),
                    imprimante, terminal);
        }
    }

    private static class TestClock extends Clock {
        private Instant instant = Instant.parse("2026-12-06T09:00:00Z");

        private void avancer(long amount, ChronoUnit unit) { instant = instant.plus(amount, unit); }

        @Override
        public ZoneId getZone() { return ZoneId.of("Europe/Paris"); }

        @Override
        public Clock withZone(ZoneId zone) { return this; }

        @Override
        public Instant instant() { return instant; }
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

    private static class TerminalFaux implements PaymentTerminal {
        private boolean accepte;

        private TerminalFaux(boolean accepte) { this.accepte = accepte; }

        @Override
        public boolean charge(int cents) { return accepte; }
    }
}
