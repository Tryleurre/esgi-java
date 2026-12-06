package com.unittesting.parking.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.ZoneId;
import java.time.ZonedDateTime;

import org.junit.jupiter.api.Test;

class TariffTest {

    private static final ZoneId PARIS = ZoneId.of("Europe/Paris");

    @Test
    void quinzeMinutesSontGratuites() {
        ZonedDateTime entree = ZonedDateTime.of(2026, 12, 6, 10, 0, 0, 0, PARIS);
        assertThat(new Tariff().price(entree, entree.plusMinutes(15))).isZero();
    }

    @Test
    void uneHeurePileCouteUneHeure() {
        ZonedDateTime entree = ZonedDateTime.of(2026, 12, 6, 10, 0, 0, 0, PARIS);
        assertThat(new Tariff().price(entree, entree.plusHours(1))).isEqualTo(240);
    }

    @Test
    void uneHeureQuiCommenceLaNuitUtiliseLeTarifDeNuit() {
        ZonedDateTime entree = ZonedDateTime.of(2026, 12, 6, 20, 0, 0, 0, PARIS);
        assertThat(new Tariff().price(entree, entree.plusHours(1))).isEqualTo(100);
    }

    @Test
    void leTarifChangeQuandUneHeureCommenceApresVingtHeures() {
        ZonedDateTime entree = ZonedDateTime.of(2026, 12, 6, 19, 30, 0, 0, PARIS);
        assertThat(new Tariff().price(entree, entree.plusHours(2))).isEqualTo(340);
    }

    @Test
    void lePlafondEstAppliquePourChaquePeriodeDeVingtQuatreHeures() {
        ZonedDateTime entree = ZonedDateTime.of(2026, 12, 6, 8, 0, 0, 0, PARIS);
        assertThat(new Tariff().price(entree, entree.plusDays(2))).isEqualTo(3600);
    }

    @Test
    void utiliseLaDureeReelleLorsDuChangementDheure() {
        ZonedDateTime entree = ZonedDateTime.of(2026, 3, 29, 1, 30, 0, 0, PARIS);
        ZonedDateTime sortie = ZonedDateTime.of(2026, 3, 29, 4, 30, 0, 0, PARIS);
        assertThat(new Tariff().price(entree, sortie)).isEqualTo(200);
    }
}
