package com.testable.accounting;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;

public class DepositsRulesTest {

    @Test
    public void reviewRules() {
        assertTrue(DepositsRules.needsReview(1, 800, "GB", false, true));
        assertTrue(DepositsRules.needsReview(2250, 550, "GB", false, false));
        assertFalse(DepositsRules.needsReview(2250 - 1, 550, "GB", false, false));
        assertTrue(DepositsRules.needsReview(2250, 800, "GB", true, false));
        assertFalse(DepositsRules.needsReview(10, 800, "CA", true, false));
    }

    @Test
    public void tiers() {
        assertEquals("platinum", DepositsRules.tier(1, 800, 0, true));
        assertEquals("gold", DepositsRules.tier(60000, 100, 0, false));
        assertEquals("silver", DepositsRules.tier(100, 100, 3, false));
        assertEquals("standard", DepositsRules.tier(100, 100, 1, false));
    }

    @Test
    public void fees() {
        assertEquals(0.0, DepositsRules.fee(500, "US", false, true), 0.0001);
        assertTrue(DepositsRules.fee(1000, "GB", true, false) > 0);
        assertTrue(DepositsRules.fee(10, "DE", false, false) >= 1.0);
    }

    @Test
    public void batch() {
        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        for (int k = 0; k < 4; k++) {
            Map<String, Object> row = new HashMap<String, Object>();
            row.put("amount", 2250 * (k + 1.5));
            row.put("name", "deposits item " + k);
            items.add(row);
        }
        Map<String, Integer> score = DepositsRules.scoreBatch(items, true);
        assertEquals(Integer.valueOf(4), score.get("items"));
        assertTrue(score.get("flagged") >= 0);
        assertEquals(5, DepositsRules.formatReportRows(items, "USD").size());
    }
}
