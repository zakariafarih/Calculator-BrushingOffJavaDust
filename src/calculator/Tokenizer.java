package calculator;


import java.util.ArrayList;
import java.util.List;

public class Tokenizer {
    public List<Token> tokenize(String input) {
        List<Token> tokens = new ArrayList<>();

        int i = 0;
        boolean expectingValue = true;
        while (i < input.length()) {
            char current = input.charAt(i);
            if (Character.isWhitespace(current)) {
                i++;
                continue;
            }
            if(Character.isDigit(current)) {
                int start = i;

                while(i < input.length() && Character.isDigit(input.charAt(i))) {
                    i++;
                }

                tokens.add(new Token(TokenType.NUMBER, input.substring(start, i)));
                expectingValue = false;
                continue;
            }

            if(Character.isLetter(current)) {
                int start = i;
                while(i < input.length() && Character.isLetter(input.charAt(i))) {
                    i++;
                }
                tokens.add(new Token(TokenType.VARIABLE, input.substring(start, i)));
                expectingValue = false;
                continue;
            }

            if (current=='(') {
                tokens.add(new Token(TokenType.LEFT_PAREN, "("));
                expectingValue = true;
                i++;
                continue;
            }

            if (current==')') {
                tokens.add(new Token(TokenType.RIGHT_PAREN, ")"));
                expectingValue = false;
                i++;
                continue;
            }

            if (current == '*' || current == '/' || current == '^') {
                if (expectingValue) {
                    throw new CalculatorException("Invalid expression");
                }
                tokens.add(new Token(TokenType.OPERATOR, String.valueOf(current)));
                expectingValue = true;
                i++;
                continue;
            }
            if(current == '+' || current == '-') {
                int start = i;
                while (i < input.length() && (input.charAt(i) == '+' || input.charAt(i) == '-')) {
                    i++;
                }
                String sequence = input.substring(start, i);
                String normalizedOperator = normalizePlusMinus(sequence);

                if(expectingValue) {
                    int nextIndex = skipWhitespaces(input, i);

                    if (nextIndex < input.length() && Character.isDigit(input.charAt(nextIndex))) {
                        int numberStart = nextIndex;

                        while (nextIndex < input.length() && Character.isDigit(input.charAt(nextIndex))) {
                            nextIndex++;
                        }

                        String number = input.substring(numberStart, nextIndex);

                        if(normalizedOperator.equals("-")) {
                            number = "-" + number;
                        }

                        tokens.add(new Token(TokenType.NUMBER, number));
                        expectingValue = false;
                        i = nextIndex;
                        continue;
                    }

                    if (nextIndex < input.length() && Character.isLetter(input.charAt(nextIndex))) {
                        if(normalizedOperator.equals("-")) {
                            tokens.add(new Token(TokenType.NUMBER, "0"));
                            tokens.add(new Token(TokenType.OPERATOR, "-"));
                        }
                        i = nextIndex;
                        continue;
                    }

                    if(nextIndex < input.length() && input.charAt(nextIndex) == '(') {
                        if(normalizedOperator.equals("-")) {
                            tokens.add(new Token(TokenType.NUMBER, "0"));
                            tokens.add(new Token(TokenType.OPERATOR, "-"));
                        }
                        i = nextIndex;
                        continue;
                    }
                    throw new CalculatorException("Invalid expression");
                }

                tokens.add(new Token(TokenType.OPERATOR, normalizedOperator));
                expectingValue = true;
                continue;
            }
            throw new CalculatorException("Invalid expression");
        }
        return tokens;
    }

    private String normalizePlusMinus(String sequence) {
        long minusCount = sequence.chars().filter(c -> c == '-').count();
        return minusCount % 2 == 0 ? "+" : "-";
    }

    private int skipWhitespaces(String input, int index) {
        while (index < input.length() && Character.isWhitespace(input.charAt(index))) {
            index++;
        }

        return index;
    }
}
