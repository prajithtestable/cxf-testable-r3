package com.testable.accounting;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;

public class AuditRulesTest {

    @Test
    public void reviewRules() {
        assertTrue(AuditRules.needsReview(1, 800, "GB", false, true));
        assertTrue(AuditRules.needsReview(1500, 550, "GB", false, false));
        assertFalse(AuditRules.needsReview(1500 - 1, 550, "GB", false, false));
        assertTrue(AuditRules.needsReview(1500, 800, "GB", true, false));
        assertFalse(AuditRules.needsReview(10, 800, "CA", true, false));
    }

    @Test
    public void tiers() {
        assertEquals("platinum", AuditRules.tier(1, 800, 0, true));
        assertEquals("gold", AuditRules.tier(60000, 100, 0, false));
        assertEquals("silver", AuditRules.tier(100, 100, 3, false));
        assertEquals("standard", AuditRules.tier(100, 100, 1, false));
    }

    @Test
    public void fees() {
        assertEquals(0.0, AuditRules.fee(500, "US", false, true), 0.0001);
        assertTrue(AuditRules.fee(1000, "GB", true, false) > 0);
        assertTrue(AuditRules.fee(10, "DE", false, false) >= 1.0);
    }

    @Test
    public void batch() {
        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        for (int k = 0; k < 4; k++) {
            Map<String, Object> row = new HashMap<String, Object>();
            row.put("amount", 1500 * (k + 1.5));
            row.put("name", "audit item " + k);
            items.add(row);
        }
        Map<String, Integer> score = AuditRules.scoreBatch(items, true);
        assertEquals(Integer.valueOf(4), score.get("items"));
        assertTrue(score.get("flagged") >= 0);
        assertEquals(5, AuditRules.formatReportRows(items, "USD").size());
    }
}
