package com.unittesting.checkout.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

class CheckoutTest {

    @Test
    void accepteCouponPourDixEurosPile() {
        Product produit = new Product("123", "Article", 1000, false);
        Checkout caisse = new Checkout(code -> Optional.of(produit), List.of(), null, null, null,
                Clock.systemUTC());
        caisse.scan("123");

        Coupon coupon = new Coupon("PROMO", 200, 1000, LocalDate.now().plusDays(10));

        assertThat(caisse.applyCoupon(coupon)).isTrue();
    }

    @Test
    void accepteCouponLeJourDeSonExpiration() {
        Product produit = new Product("123", "Article", 1000, false);
        Checkout caisse = new Checkout(code -> Optional.of(produit), List.of(), null, null, null,
                Clock.systemUTC());
        caisse.scan("123");

        Coupon coupon = new Coupon("PROMO", 200, 0, LocalDate.now());

        assertThat(caisse.applyCoupon(coupon)).isTrue();
    }

    @Test
    void totalNeDevientPasNegatif() {
        Product produit = new Product("123", "Article", 500, false);
        Checkout caisse = new Checkout(code -> Optional.of(produit), List.of(), null, null, null,
                Clock.systemUTC());
        caisse.scan("123");
        caisse.applyCoupon(new Coupon("PROMO", 800, 0, LocalDate.now().plusDays(10)));

        assertThat(caisse.total()).isZero();
    }

    @Test
    void donneDeuxPointsPourUnEuroCinquante() {
        Product produit = new Product("123", "Article", 150, false);
        Checkout caisse = new Checkout(code -> Optional.of(produit), List.of(), null, null, null,
                Clock.systemUTC());
        caisse.scan("123");

        assertThat(caisse.pointsEarned()).isEqualTo(2);
    }

    @Test
    void calculeLesPointsApresReduction() {
        Product produit = new Product("123", "Article", 1000, false);
        Checkout caisse = new Checkout(code -> Optional.of(produit), List.of(), null, null, null,
                Clock.systemUTC());
        caisse.scan("123");
        caisse.applyCoupon(new Coupon("PROMO", 500, 0, LocalDate.now().plusDays(10)));

        assertThat(caisse.pointsEarned()).isEqualTo(5);
    }

    @Test
    void regroupeUnArticleMemeSiUnAutreArticleEstScanneEntreLesDeux() {
        Product yaourt = new Product("Y", "Yaourt", 100, false);
        Product lait = new Product("L", "Lait", 200, false);
        Checkout caisse = new Checkout(code -> code.equals("Y") ? Optional.of(yaourt) : Optional.of(lait),
                List.of(), null, null, null, Clock.systemUTC());

        caisse.scan("Y");
        caisse.scan("L");
        caisse.scan("Y");

        assertThat(caisse.lines()).hasSize(2);
        assertThat(caisse.lines().get(0).quantity()).isEqualTo(2);
    }

    @Test
    void debiteLeTotalEtImprimeApresUnPaiementAccepte() {
        Product produit = new Product("123", "Article", 1000, false);
        TerminalFaux terminal = new TerminalFaux(true);
        ImprimanteFausse imprimante = new ImprimanteFausse();
        Checkout caisse = new Checkout(code -> Optional.of(produit), List.of(), null, terminal,
                imprimante, Clock.systemUTC());
        caisse.scan("123");

        assertThat(caisse.pay()).isTrue();
        assertThat(terminal.montant).isEqualTo(1000);
        assertThat(imprimante.recu).isNotNull();
    }

    private static class TerminalFaux implements PaymentTerminal {
        private final boolean accepte;
        private int montant;

        private TerminalFaux(boolean accepte) { this.accepte = accepte; }

        @Override
        public boolean charge(int cents) {
            montant = cents;
            return accepte;
        }
    }

    private static class ImprimanteFausse implements ReceiptPrinter {
        private Receipt recu;

        @Override
        public void print(Receipt receipt) { recu = receipt; }
    }
}
