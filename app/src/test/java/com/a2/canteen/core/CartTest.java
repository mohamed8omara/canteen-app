package com.a2.canteen.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CartTest {

    private Item item(long id, String name, long price, long cost) {
        return new Item(id, name, cost, price - cost, price, 10, true);
    }

    @Test
    void addingTheSameItemTwiceKeepsOneLineWithTwoPieces() {
        Cart cart = new Cart();
        Item chips = item(1, "شيبسي", 1200, 900);
        cart.add(chips);
        cart.add(chips);
        assertEquals(1, cart.kinds());
        assertEquals(2, cart.units());
        assertEquals(2400, cart.total());
        assertEquals(2, cart.qtyOf(1));
    }

    @Test
    void differentItemsMakeDifferentLines() {
        Cart cart = new Cart();
        cart.add(item(1, "شيبسي", 1200, 900));
        cart.add(item(2, "بيبسي", 1000, 750));
        cart.add(item(3, "شاي", 500, 350));
        assertEquals(3, cart.kinds());
        assertEquals(3, cart.units());
        assertEquals(2700, cart.total());
    }

    @Test
    void removingTheLastPieceDropsTheLine() {
        Cart cart = new Cart();
        cart.add(item(1, "شيبسي", 1200, 900));
        cart.add(item(1, "شيبسي", 1200, 900));
        cart.removeOne(1);
        assertEquals(1, cart.qtyOf(1));
        cart.removeOne(1);
        assertEquals(0, cart.qtyOf(1));
        assertTrue(cart.isEmpty());
        assertEquals(0, cart.total());
    }

    @Test
    void removingSomethingNotInTheCartChangesNothing() {
        Cart cart = new Cart();
        cart.add(item(1, "شيبسي", 1200, 900));
        cart.removeOne(99);
        assertEquals(1, cart.units());
        assertFalse(cart.isEmpty());
    }

    @Test
    void theLineKeepsThePriceAndCostItHadWhenItWentIn() {
        Cart cart = new Cart();
        cart.add(item(1, "شيبسي", 1200, 900));
        cart.add(new Item(1, "شيبسي", 1500, 500, 2000, 10, true));
        SaleLine line = cart.lines().get(0);
        assertEquals(1200, line.unitPrice);
        assertEquals(900, line.unitCost);
        assertEquals(2, line.qty);
        assertEquals(600, line.profit());
    }

    @Test
    void clearEmptiesEverything() {
        Cart cart = new Cart();
        cart.add(item(1, "شيبسي", 1200, 900));
        cart.clear();
        assertTrue(cart.isEmpty());
        assertEquals(0, cart.total());
        assertEquals(0, cart.units());
    }
}
