package com.a2.canteen.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

/** تطبيع أسماء الأصناف ومطابقتها — الاختبارات دي هي اللي بتمنع التكرار. */
class ItemNamesTest {

    private static Item item(long id, String name) {
        return new Item(id, name, 100, 20, 120, 5, true);
    }

    private static List<Item> items() {
        List<Item> list = new ArrayList<>();
        list.add(item(1, "شاي"));
        list.add(item(2, "شاي باللبن"));
        list.add(item(3, "سكر"));
        list.add(item(4, "بسكويت"));
        return list;
    }

    @Test
    void spellingVariantsAreTheSameItem() {
        assertTrue(ItemNames.same("شاى", "شاي"));
        assertTrue(ItemNames.same(" الشاي ", "شاي"));
        assertTrue(ItemNames.same("شَاي", "شاي"));
        assertTrue(ItemNames.same("سكّر", "سكر"));
        assertTrue(ItemNames.same("بسكويت  ", " بسكويت"));
        assertTrue(ItemNames.same("COLA", "cola"));
        assertTrue(ItemNames.same("كولا ٢", "كولا 2"));
        assertFalse(ItemNames.same("شاي", "قهوة"));
    }

    @Test
    void differentWordsStayDifferent() {
        assertFalse(ItemNames.same("شاي باللبن", "شاي"));
        assertFalse(ItemNames.same("سكر", "سكر ناعم"));
    }

    @Test
    void keyIsEmptyForBlankNames() {
        assertEquals("", ItemNames.key(null));
        assertEquals("", ItemNames.key("   "));
    }

    @Test
    void exactFindsTheSameNameIgnoringSpelling() {
        Item found = ItemNames.exact(items(), "الشاى", 0);
        assertEquals(1, found.id);
    }

    @Test
    void exactSkipsTheItemBeingEdited() {
        assertNull(ItemNames.exact(items(), "شاي", 1));
        assertEquals(1, ItemNames.exact(items(), "شاي", 3).id);
    }

    @Test
    void exactReturnsNullWhenTheNameIsNew() {
        assertNull(ItemNames.exact(items(), "نسكافيه", 0));
        assertNull(ItemNames.exact(items(), "   ", 0));
    }

    @Test
    void suggestPutsNamesStartingWithWhatWasTypedFirst() {
        List<Item> out = ItemNames.suggest(items(), "شاي");
        assertEquals(2, out.size());
        assertEquals(1, out.get(0).id);
        assertEquals(2, out.get(1).id);
    }

    @Test
    void suggestFindsNamesThatContainWhatWasTyped() {
        List<Item> out = ItemNames.suggest(items(), "كر");
        assertEquals(1, out.size());
        assertEquals(3, out.get(0).id);
    }

    @Test
    void suggestIgnoresSpellingOfTheQuery() {
        List<Item> out = ItemNames.suggest(items(), "الشاى");
        assertEquals(2, out.size());
    }

    @Test
    void suggestIsEmptyForBlankQuery() {
        assertTrue(ItemNames.suggest(items(), "").isEmpty());
        assertTrue(ItemNames.suggest(items(), "  ").isEmpty());
        assertTrue(ItemNames.suggest(null, "شاي").isEmpty());
    }
}
