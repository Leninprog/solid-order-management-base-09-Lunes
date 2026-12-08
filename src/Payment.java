public abstract class Payment {
    // Contract: for a non-negative amount, return what is collected now,
    // a value between 0 and amountCents. Deferring (returning 0) is valid.
    public abstract long pay(long amountCents);
}
