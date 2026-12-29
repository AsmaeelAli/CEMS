package com.cems.server.common;

// The system user that owns the site wallet. Neither value passes the registration rules,
// so no real person can ever register with them.
public final class SiteWallet {

    public static final String OWNER_EMAIL = "site-wallet";
    public static final String OWNER_PHONE = "SITE-WALLET";

    private SiteWallet() {
    }
}
