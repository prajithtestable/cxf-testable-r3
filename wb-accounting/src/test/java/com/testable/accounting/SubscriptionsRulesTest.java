package com.testable.accounting;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;

public class SubscriptionsRulesTest {

    @Test
    public void reviewRules() {
        assertTrue(SubscriptionsRules.needsReview(1, 800, "GB", false, true));
        assertTrue(SubscriptionsRules.needsReview(2500, 550, "GB", false, false));
        assertFalse(SubscriptionsRules.needsReview(2500 - 1, 550, "GB", false, false));
        assertTrue(SubscriptionsRules.needsReview(2500, 800, "GB", true, false));
        assertFalse(SubscriptionsRules.needsReview(10, 800, "CA", true, false));
    }

    @Test
    public void tiers() {
        assertEquals("platinum", SubscriptionsRules.tier(1, 800, 0, true));
        assertEquals("gold", SubscriptionsRules.tier(60000, 100, 0, false));
        assertEquals("silver", SubscriptionsRules.tier(100, 100, 3, false));
        assertEquals("standard", SubscriptionsRules.tier(100, 100, 1, false));
    }

    @Test
    public void fees() {
        assertEquals(0.0, SubscriptionsRules.fee(500, "US", false, true), 0.0001);
        assertTrue(SubscriptionsRules.fee(1000, "GB", true, false) > 0);
        assertTrue(SubscriptionsRules.fee(10, "DE", false, false) >= 1.0);
    }

    @Test
    public void batch() {
        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        for (int k = 0; k < 4; k++) {
            Map<String, Object> row = new HashMap<String, Object>();
            row.put("amount", 2500 * (k + 1.5));
            row.put("name", "subscriptions item " + k);
            items.add(row);
        }
        Map<String, Integer> score = SubscriptionsRules.scoreBatch(items, true);
        assertEquals(Integer.valueOf(4), score.get("items"));
        assertTrue(score.get("flagged") >= 0);
        assertEquals(5, SubscriptionsRules.formatReportRows(items, "USD").size());
    }
}
