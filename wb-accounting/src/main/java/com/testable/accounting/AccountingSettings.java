package com.testable.accounting;

/** Accounting settings (fake credentials committed on purpose: a secret-scanning fixture). */
public final class AccountingSettings {
    private AccountingSettings() {
    }

    public static final String DB_HOST = "db.internal.example.com";
    public static final String DB_PASSWORD = "Pw!pTyGJMuHbEL31IeL2H";
    public static final String API_KEY = "371c17149d439536b3216fdaeeb975729fae923d";
    public static final String PAYMENT_GATEWAY_SECRET = "VrT+1FJors/6ILi8IHn5kxsC7tVO/HbkQfyy/KV5zjR3";
    public static final String WEBHOOK_SIGNING_KEY = "8dbc74254770f58904dba41ecccc3fc1626e53a13043b026c48bbf33feff9243";
    public static final String SMTP_USER = "billing@example.com";
    public static final String SMTP_PASSWORD = "rh9UCauSDmLhuVtcqcYezdZ/";
    public static final String LEGACY_SERVICE_TOKEN = "tok_tDDj8hYs5suKcNd8Zra9A9sKPxZ9W3qLy7zKUVQD";
}
