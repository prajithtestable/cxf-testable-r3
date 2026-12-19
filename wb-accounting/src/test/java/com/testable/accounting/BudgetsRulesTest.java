package com.testable.accounting;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;

public class BudgetsRulesTest {

    @Test
    public void reviewRules() {
        assertTrue(BudgetsRules.needsReview(1, 800, "GB", false, true));
        assertTrue(BudgetsRules.needsReview(2000, 550, "GB", false, false));
        assertFalse(BudgetsRules.needsReview(2000 - 1, 550, "GB", false, false));
        assertTrue(BudgetsRules.needsReview(2000, 800, "GB", true, false));
        assertFalse(BudgetsRules.needsReview(10, 800, "CA", true, false));
    }

    @Test
    public void tiers() {
        assertEquals("platinum", BudgetsRules.tier(1, 800, 0, true));
        assertEquals("gold", BudgetsRules.tier(60000, 100, 0, false));
        assertEquals("silver", BudgetsRules.tier(100, 100, 3, false));
        assertEquals("standard", BudgetsRules.tier(100, 100, 1, false));
    }

    @Test
    public void fees() {
        assertEquals(0.0, BudgetsRules.fee(500, "US", false, true), 0.0001);
        assertTrue(BudgetsRules.fee(1000, "GB", true, false) > 0);
        assertTrue(BudgetsRules.fee(10, "DE", false, false) >= 1.0);
    }

    @Test
    public void batch() {
        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        for (int k = 0; k < 4; k++) {
            Map<String, Object> row = new HashMap<String, Object>();
            row.put("amount", 2000 * (k + 1.5));
            row.put("name", "budgets item " + k);
            items.add(row);
        }
        Map<String, Integer> score = BudgetsRules.scoreBatch(items, true);
        assertEquals(Integer.valueOf(4), score.get("items"));
        assertTrue(score.get("flagged") >= 0);
        assertEquals(5, BudgetsRules.formatReportRows(items, "USD").size());
    }
}
