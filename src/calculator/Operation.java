package calculator;

public enum Operation {
    PLUS("+", 1, Associativity.LEFT),
    MINUS("-", 1, Associativity.LEFT),
    MULTIPLY("*", 2, Associativity.LEFT),
    DIVIDE("/", 2, Associativity.LEFT),

    // Power has the highest precedence and is right-associative
    POWER("^", 3, Associativity.RIGHT);

    private final String symbol;
    private final int precedence;
    private final Associativity associativity;

    Operation(String symbol, int precedence, Associativity associativity) {
        this.symbol = symbol;
        this.precedence = precedence;
        this.associativity = associativity;
    }

    public int precedence() {
        return precedence;
    }

    public Associativity associativity() {
        return associativity;
    }

    public CalcNumber apply(CalcNumber left, CalcNumber right) {
        return switch (this) {
            case PLUS -> left.add(right);
            case MINUS -> left.subtract(right);
            case MULTIPLY -> left.multiply(right);
            case DIVIDE -> left.divide(right);
            case POWER -> left.power(right);
        };
    }

    public static Operation from(String symbol) {
        return switch (symbol) {
            case "+" -> PLUS;
            case "-" -> MINUS;
            case "*" -> MULTIPLY;
            case "/" -> DIVIDE;
            case "^" -> POWER;
            default -> throw new CalculatorException("Invalid expression");
        };
    }

    public String getSymbol() {
        return symbol;
    }
}