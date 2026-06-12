package calculator;

import java.math.BigInteger;

public class CalcNumber {
    private static final BigInteger LONG_MIN = BigInteger.valueOf(Long.MIN_VALUE);
    private static final BigInteger LONG_MAX = BigInteger.valueOf(Long.MAX_VALUE);

    private final boolean big;
    private final long smallValue;
    private final BigInteger bigValue;

    private CalcNumber(long smallValue) {
        this.big = false;
        this.smallValue = smallValue;
        this.bigValue = null;
    }

    private CalcNumber(BigInteger bigValue) {
        this.big = true;
        this.smallValue = 0L;
        this.bigValue = bigValue;
    }

    public static CalcNumber of(long value) {
        return new CalcNumber(value);
    }

    public static CalcNumber parse(String value) {
        try {
            return new CalcNumber(Long.parseLong(value));
        } catch (NumberFormatException e) {
            return fromBigInteger(new BigInteger(value));
        }
    }

    private static CalcNumber fromBigInteger(BigInteger value) {
        if (fitsInLong(value)) {
            return new CalcNumber(value.longValue());
        }
        return new CalcNumber(value);
    }

    private static boolean fitsInLong(BigInteger value) {
        return value.compareTo(LONG_MIN) >= 0 && value.compareTo(LONG_MAX) <= 0;
    }

    private BigInteger asBigInteger() {
        return big ? bigValue : BigInteger.valueOf(smallValue);
    }

    public boolean isZero() {
        return big ? bigValue.equals(BigInteger.ZERO) : smallValue == 0L;
    }

    public CalcNumber add(CalcNumber other) {
        if (!this.big && !other.big) {
            try {
                return new CalcNumber(Math.addExact(this.smallValue, other.smallValue));
            } catch (ArithmeticException e) {
                return fromBigInteger(this.asBigInteger().add(other.asBigInteger()));
            }
        }
        return fromBigInteger(this.asBigInteger().add(other.asBigInteger()));
    }

    public CalcNumber subtract(CalcNumber other) {
        if (!this.big && !other.big) {
            try {
                return new CalcNumber(Math.subtractExact(this.smallValue, other.smallValue));
            } catch (ArithmeticException overflow) {
                return fromBigInteger(this.asBigInteger().subtract(other.asBigInteger()));
            }
        }

        return fromBigInteger(this.asBigInteger().subtract(other.asBigInteger()));
    }

    public CalcNumber multiply(CalcNumber other) {
        if (!this.big && !other.big) {
            try {
                return new CalcNumber(Math.multiplyExact(this.smallValue, other.smallValue));
            } catch (ArithmeticException overflow) {
                return fromBigInteger(this.asBigInteger().multiply(other.asBigInteger()));
            }
        }

        return fromBigInteger(this.asBigInteger().multiply(other.asBigInteger()));
    }

    public CalcNumber divide(CalcNumber other) {
        if (other.isZero()) {
            throw new CalculatorException("Invalid expression");
        }

        if (!this.big && !other.big) {
            // Special case: Long.MIN_VALUE / -1 overflows in primitive long arithmetic.
            if (this.smallValue == Long.MIN_VALUE && other.smallValue == -1L) {
                return fromBigInteger(this.asBigInteger().divide(other.asBigInteger()));
            }

            return new CalcNumber(this.smallValue / other.smallValue);
        }

        return fromBigInteger(this.asBigInteger().divide(other.asBigInteger()));
    }

    public CalcNumber power(CalcNumber exponent) {
        BigInteger exponentValue = exponent.asBigInteger();

        if (exponentValue.signum() < 0) {
            throw new CalculatorException("Invalid expression");
        }

        int exponentAsInt;

        try {
            exponentAsInt = exponentValue.intValueExact();
        } catch (ArithmeticException e) {
            throw new CalculatorException("Invalid expression");
        }

        return fromBigInteger(this.asBigInteger().pow(exponentAsInt));
    }

    @Override
    public String toString() {
        return big ? bigValue.toString() : Long.toString(smallValue);
    }
}
