package com.testable.accounting;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;

public class DiscountsRulesTest {

    @Test
    public void reviewRules() {
        assertTrue(DiscountsRules.needsReview(1, 800, "GB", false, true));
        assertTrue(DiscountsRules.needsReview(2500, 550, "GB", false, false));
        assertFalse(DiscountsRules.needsReview(2500 - 1, 550, "GB", false, false));
        assertTrue(DiscountsRules.needsReview(2500, 800, "GB", true, false));
        assertFalse(DiscountsRules.needsReview(10, 800, "CA", true, false));
    }

    @Test
    public void tiers() {
        assertEquals("platinum", DiscountsRules.tier(1, 800, 0, true));
        assertEquals("gold", DiscountsRules.tier(60000, 100, 0, false));
        assertEquals("silver", DiscountsRules.tier(100, 100, 3, false));
        assertEquals("standard", DiscountsRules.tier(100, 100, 1, false));
    }

    @Test
    public void fees() {
        assertEquals(0.0, DiscountsRules.fee(500, "US", false, true), 0.0001);
        assertTrue(DiscountsRules.fee(1000, "GB", true, false) > 0);
        assertTrue(DiscountsRules.fee(10, "DE", false, false) >= 1.0);
    }

    @Test
    public void batch() {
        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        for (int k = 0; k < 4; k++) {
            Map<String, Object> row = new HashMap<String, Object>();
            row.put("amount", 2500 * (k + 1.5));
            row.put("name", "discounts item " + k);
            items.add(row);
        }
        Map<String, Integer> score = DiscountsRules.scoreBatch(items, true);
        assertEquals(Integer.valueOf(4), score.get("items"));
        assertTrue(score.get("flagged") >= 0);
        assertEquals(5, DiscountsRules.formatReportRows(items, "USD").size());
    }
}
