package de.thm.efridge.common;

/** Entry point for checking the shared module independently. */
public final class CommonApplication {
    private CommonApplication() {
    }

    public static void main(String[] args) {
        System.out.println("[Common] eFridge: shared module ready (Java " + Runtime.version() + ")");
    }
}
