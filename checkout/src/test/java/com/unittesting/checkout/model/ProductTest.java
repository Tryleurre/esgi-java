package com.unittesting.checkout.model;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class ProductTest {

    @Test
    void refuseUnPrixNul() {
        assertThatThrownBy(() -> new Product("123", "Article", 0, false))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
