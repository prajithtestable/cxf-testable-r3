package com.testable.accounting;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;

public class BillingRulesTest {

    @Test
    public void reviewRules() {
        assertTrue(BillingRules.needsReview(1, 800, "GB", false, true));
        assertTrue(BillingRules.needsReview(1750, 550, "GB", false, false));
        assertFalse(BillingRules.needsReview(1750 - 1, 550, "GB", false, false));
        assertTrue(BillingRules.needsReview(1750, 800, "GB", true, false));
        assertFalse(BillingRules.needsReview(10, 800, "CA", true, false));
    }

    @Test
    public void tiers() {
        assertEquals("platinum", BillingRules.tier(1, 800, 0, true));
        assertEquals("gold", BillingRules.tier(60000, 100, 0, false));
        assertEquals("silver", BillingRules.tier(100, 100, 3, false));
        assertEquals("standard", BillingRules.tier(100, 100, 1, false));
    }

    @Test
    public void fees() {
        assertEquals(0.0, BillingRules.fee(500, "US", false, true), 0.0001);
        assertTrue(BillingRules.fee(1000, "GB", true, false) > 0);
        assertTrue(BillingRules.fee(10, "DE", false, false) >= 1.0);
    }

    @Test
    public void batch() {
        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        for (int k = 0; k < 4; k++) {
            Map<String, Object> row = new HashMap<String, Object>();
            row.put("amount", 1750 * (k + 1.5));
            row.put("name", "billing item " + k);
            items.add(row);
        }
        Map<String, Integer> score = BillingRules.scoreBatch(items, true);
        assertEquals(Integer.valueOf(4), score.get("items"));
        assertTrue(score.get("flagged") >= 0);
        assertEquals(5, BillingRules.formatReportRows(items, "USD").size());
    }
}
