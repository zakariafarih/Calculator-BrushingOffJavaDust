package calculator;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public class ExpressionEvaluator {
    private final VariableStore variableStore;
    private final Tokenizer tokenizer = new Tokenizer();

    public ExpressionEvaluator(VariableStore variableStore) {
        this.variableStore = variableStore;
    }

    public CalcNumber evaluate(String expression) {
        List<Token> tokens = tokenizer.tokenize(expression);
        return evaluateTokens(tokens);
    }

    private CalcNumber evaluateTokens(List<Token> tokens) {
        Deque<CalcNumber> values = new ArrayDeque<>();
        Deque<Token> operators = new ArrayDeque<>();

        for (Token token : tokens) {
            switch (token.getType()) {
                case NUMBER -> values.push(CalcNumber.parse(token.getValue()));

                case VARIABLE -> values.push(variableStore.get(token.getValue()));

                case LEFT_PAREN -> operators.push(token);

                case RIGHT_PAREN -> {
                    while (!operators.isEmpty() && operators.peek().getType() != TokenType.LEFT_PAREN) {
                        applyTopOperation(values, operators);
                    }

                    if (operators.isEmpty()) {
                        throw new CalculatorException("Invalid expression");
                    }

                    operators.pop();
                }

                case OPERATOR -> {
                    Operation currentOperation = Operation.from(token.getValue());

                    while (!operators.isEmpty()
                            && operators.peek().getType() == TokenType.OPERATOR
                            && Operation.from(operators.peek().getValue()).precedence() >= currentOperation.precedence()) {
                        applyTopOperation(values, operators);
                    }

                    operators.push(token);
                }
            }
        }

        while (!operators.isEmpty()) {
            if (operators.peek().getType() == TokenType.LEFT_PAREN) {
                throw new CalculatorException("Invalid expression");
            }

            applyTopOperation(values, operators);
        }

        if (values.size() != 1) {
            throw new CalculatorException("Invalid expression");
        }

        return values.pop();
    }

    private void applyTopOperation(Deque<CalcNumber> values, Deque<Token> operators) {
        if (values.size() < 2) {
            throw new CalculatorException("Invalid expression");
        }

        CalcNumber right = values.pop();
        CalcNumber left = values.pop();

        Operation operation = Operation.from(operators.pop().getValue());
        values.push(operation.apply(left, right));
    }
}