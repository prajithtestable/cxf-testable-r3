package com.testable.accounting.posting;

import com.testable.accounting.settlement.SettlementBook;

/** Posting helpers (imports settlement, which imports posting: a package cycle on purpose). */
public final class PostingBook {
    private PostingBook() {
    }

    public static double openingBalance() {
        return 1250.0;
    }

    public static double postEntries(double[] entries) {
        double total = 0;
        for (double e : entries) {
            total += e;
        }
        return total + SettlementBook.pendingTotal(entries);
    }
}
