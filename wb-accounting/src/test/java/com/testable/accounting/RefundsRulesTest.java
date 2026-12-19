package com.testable.accounting;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;

public class RefundsRulesTest {

    @Test
    public void reviewRules() {
        assertTrue(RefundsRules.needsReview(1, 800, "GB", false, true));
        assertTrue(RefundsRules.needsReview(1250, 550, "GB", false, false));
        assertFalse(RefundsRules.needsReview(1250 - 1, 550, "GB", false, false));
        assertTrue(RefundsRules.needsReview(1250, 800, "GB", true, false));
        assertFalse(RefundsRules.needsReview(10, 800, "CA", true, false));
    }

    @Test
    public void tiers() {
        assertEquals("platinum", RefundsRules.tier(1, 800, 0, true));
        assertEquals("gold", RefundsRules.tier(60000, 100, 0, false));
        assertEquals("silver", RefundsRules.tier(100, 100, 3, false));
        assertEquals("standard", RefundsRules.tier(100, 100, 1, false));
    }

    @Test
    public void fees() {
        assertEquals(0.0, RefundsRules.fee(500, "US", false, true), 0.0001);
        assertTrue(RefundsRules.fee(1000, "GB", true, false) > 0);
        assertTrue(RefundsRules.fee(10, "DE", false, false) >= 1.0);
    }

    @Test
    public void batch() {
        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        for (int k = 0; k < 4; k++) {
            Map<String, Object> row = new HashMap<String, Object>();
            row.put("amount", 1250 * (k + 1.5));
            row.put("name", "refunds item " + k);
            items.add(row);
        }
        Map<String, Integer> score = RefundsRules.scoreBatch(items, true);
        assertEquals(Integer.valueOf(4), score.get("items"));
        assertTrue(score.get("flagged") >= 0);
        assertEquals(5, RefundsRules.formatReportRows(items, "USD").size());
    }
}
