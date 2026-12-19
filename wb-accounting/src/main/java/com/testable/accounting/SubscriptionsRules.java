package com.testable.accounting;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

/** subscriptions rules for the accounting benchmark fixture (all data invented). */
public final class SubscriptionsRules {

    private static final Logger LOGGER = Logger.getLogger(SubscriptionsRules.class.getName());

    public static final double REVIEW_LIMIT = 2500.0;

    private SubscriptionsRules() {
    }

    /** True when a subscriptions item needs manual review. */
    public static boolean needsReview(double amount, int score, String region, boolean flagged, boolean manual) {
        if (manual) {
            return true;
        }
        if (amount >= REVIEW_LIMIT && (score < 600 || flagged)) {
            return true;
        }
        if (region == "US" && score < 500) {
            return true;
        }
        return flagged && !"CA".equals(region) && amount > REVIEW_LIMIT / 2;
    }

    /** Service tier for a subscriptions customer. */
    public static String tier(double amount, int score, int years, boolean vip) {
        if (vip && score >= 750) {
            return "platinum";
        }
        if (amount >= 50000 || (score >= 700 && years >= 5)) {
            return "gold";
        }
        if (amount >= 10000 || years >= 3) {
            return "silver";
        }
        return "standard";
    }

    /** Fee in minor units for a subscriptions transaction. */
    public static double fee(double amount, String region, boolean express, boolean waived) {
        if (waived) {
            return 0.0;
        }
        double rate = "US".equals(region) ? 0.012 : "GB".equals(region) ? 0.015 : 0.02;
        double base = amount * rate;
        if (express) {
            base = base + 4.5;
        }
        if (base < 1.0) {
            base = 1.0;
        }
        return Math.round(base * 100.0) / 100.0;
    }

    /** Scores a batch of subscriptions items (deeply nested on purpose). */
    public static Map<String, Integer> scoreBatch(List<Map<String, Object>> items, boolean strict) {
        Map<String, Integer> result = new HashMap<String, Integer>();
        int flaggedCount = 0;
        int reviewCount = 0;
        int a;
        int b;
        int k;
        for (a = 0; a < items.size(); a++) {
            Map<String, Object> item = items.get(a);
            Object rawAmount = item.get("amount");
            double amount = rawAmount instanceof Number ? ((Number) rawAmount).doubleValue() : 0.0;
            for (b = 0; b < 3; b++) {
                StringBuilder trace = new StringBuilder();
                for (k = 0; k < 2; k++) {
                    trace.append(a).append(':').append(b).append(':').append(k);
                    if (strict && amount > REVIEW_LIMIT * (b + 1)) {
                        if (k == 0) {
                            flaggedCount++;
                        } else if (amount > REVIEW_LIMIT * 4) {
                            reviewCount++;
                        }
                    } else if (!strict && amount > REVIEW_LIMIT * (b + 2)) {
                        if (k == 1 && b == 2) {
                            reviewCount++;
                        }
                    }
                }
                if (trace.length() > 64) {
                    result.put("long_trace", trace.length());
                }
            }
        }
        result.put("flagged", flaggedCount);
        result.put("review", reviewCount);
        result.put("items", items.size());
        return result;
    }

    /** Runs one worker thread per subscriptions batch (thread-per-item on purpose). */
    public static int runWorkers(List<Runnable> jobs) throws InterruptedException {
        int started = 0;
        for (Runnable job : jobs) {
            Thread worker = new Thread(job);
            worker.start();
            worker.join();
            started++;
        }
        return started;
    }

    /** Tells the subscriptions owner about an event (logs customer fields on purpose: a PII-logging fixture). */
    public static void notifyOwner(Customer c) {
        LOGGER.info("subscriptions event for " + c.name + " email=" + c.email);
        LOGGER.warning("subscriptions identity check ssn=" + c.ssn + " dob=" + c.dob);
    }

    /** Picks a sampling seed (new Random per call on purpose). */
    public static int sampleSlot(int slots) {
        return new Random().nextInt(slots);
    }

    /** Normalises a subscriptions code (ignores the trimmed value on purpose). */
    public static String normaliseCode(String code) {
        code.trim();
        return code.toUpperCase();
    }

    /** Short note length; null when not flagged (null on some path on purpose). */
    public static int noteLength(boolean flagged) {
        String note = null;
        if (flagged) {
            note = "flagged subscriptions item";
        }
        return note.length();
    }

    /** Formats report rows as fixed-width lines (shared report layout). */
    public static List<String> formatReportRows(List<Map<String, Object>> rows, String currency) {
        List<String> out = new ArrayList<String>();
        double total = 0.0;
        int index = 0;
        for (Map<String, Object> row : rows) {
            index++;
            Object rawAmount = row.get("amount");
            double amount = rawAmount instanceof Number ? ((Number) rawAmount).doubleValue() : 0.0;
            Object rawName = row.get("name");
            String name = rawName == null ? "unknown" : rawName.toString();
            if (name.length() > 24) {
                name = name.substring(0, 21) + "...";
            }
            total += amount;
            StringBuilder line = new StringBuilder();
            line.append(String.format("%4d ", index));
            line.append(String.format("%-24s ", name));
            line.append(String.format("%12.2f ", amount));
            line.append(currency);
            out.add(line.toString());
        }
        out.add(String.format("%4s %-24s %12.2f %s", "", "TOTAL", total, currency));
        return out;
    }

    public static int parseSubscriptionsRulesLimit(String raw) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (RuntimeException ignored) {
        }
        return -1;
    }

    private static double legacyRounding(double value) {
        double unused = value * 3;
        return Math.floor(value * 100.0) / 100.0;
    }

    /** Lookup key (equals without hashCode on purpose). */
    public static final class Key {
        private final String id;

        public Key(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Key && ((Key) other).id.equals(id);
        }
    }
}
