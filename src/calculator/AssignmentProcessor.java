package calculator;

public class AssignmentProcessor {
    private final VariableStore variableStore;

    public AssignmentProcessor(VariableStore variableStore) {
        this.variableStore = variableStore;
    }

    public void process(String input) {
        String[] parts = input.split("=", -1);

        if (parts.length != 2) {
            throw new CalculatorException("Invalid assignment");
        }

        String left = parts[0].trim();
        String right = parts[1].trim();

        if (!left.matches("[a-zA-Z]+")) {
            throw new CalculatorException("Invalid identifier");
        }

        if (right.matches("[+-]?\\d+")) {
            variableStore.set(left, CalcNumber.parse(right));
            return;
        }

        if (right.matches("[a-zA-Z]+")) {
            variableStore.set(left, variableStore.get(right));
            return;
        }

        throw new CalculatorException("Invalid assignment");
    }
}