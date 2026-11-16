package br.com.segredinhos.access;

public final class PinPolicy {
    private PinPolicy() { }

    public static boolean isValid(String pin) {
        if (pin == null || !pin.matches("[0-9]{8}")) return false;
        boolean identical = true;
        boolean ascending = true;
        boolean descending = true;
        for (int index = 1; index < pin.length(); index++) {
            int previous = pin.charAt(index - 1) - '0';
            int current = pin.charAt(index) - '0';
            identical &= current == previous;
            ascending &= current == (previous + 1) % 10;
            descending &= current == (previous + 9) % 10;
        }
        return !identical && !ascending && !descending;
    }
}
