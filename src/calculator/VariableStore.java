package calculator;

import java.util.HashMap;
import java.util.Map;

public class VariableStore {
    private final Map<String, CalcNumber> variables = new HashMap<>();

    public void set(String name, CalcNumber value) {
        variables.put(name, value);
    }

    public CalcNumber get(String name) {
        if (!variables.containsKey(name)) {
            throw new CalculatorException("Unknown variable");
        }

        return variables.get(name);
    }

    public boolean exists(String name) {
        return variables.containsKey(name);
    }
}