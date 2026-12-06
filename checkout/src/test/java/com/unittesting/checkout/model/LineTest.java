package com.unittesting.checkout.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LineTest {

    @Test
    void arronditLePrixAuPoids() {
        Product produit = new Product("123", "Pommes", 199, true);
        Line ligne = new Line(produit, 1, 1250);

        assertThat(ligne.amount()).isEqualTo(249);
    }
}
