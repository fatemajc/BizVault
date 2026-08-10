// InvalidTransactionException.java
// ইনপুটে ভুল থাকলে (যেমন মাইনাস সংখ্যা বা ফাঁকা ঘর) এটি হ্যান্ডেল করবে

public class InvalidTransactionException extends Exception {
    public InvalidTransactionException(String message) {
        super(message);
    }
}