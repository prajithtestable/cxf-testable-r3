package com.testable.accounting.settlement;

import com.testable.accounting.posting.PostingBook;

/** Settlement helpers (imports posting: a package cycle on purpose). */
public final class SettlementBook {
    private SettlementBook() {
    }

    public static double pendingTotal(double[] entries) {
        double negatives = 0;
        for (double e : entries) {
            if (e < 0) {
                negatives += e;
            }
        }
        return Math.round((PostingBook.openingBalance() + negatives) * 100.0) / 100.0;
    }
}
