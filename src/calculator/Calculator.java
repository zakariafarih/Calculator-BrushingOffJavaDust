package calculator;

import java.util.Scanner;

/*
This app is my way to have the loop controller logic
the responsibilities of the class Calculator, is basically :
Read line -> ignore blank line -> handle /commands (including unknown) ->
send assignments to AssignmentProcessor -> send expressions to ExpressionEvaluator
-> print results/errors
 */
public class Calculator {
    private final Scanner scanner = new Scanner(System.in);
    private final VariableStore variableStore = new VariableStore();
    private final AssignmentProcessor assignmentProcessor = new AssignmentProcessor(variableStore);
    private final ExpressionEvaluator expressionEvaluator = new ExpressionEvaluator(variableStore);

    public void run() {
        label:
        while(true) {
            String input = scanner.nextLine().trim();

            switch (input) {
                case "":
                    continue;
                case "/exit":
                    System.out.println("Bye!");
                    break label;
                case "/help":
                    printHelp();
                    continue;
            }

            if(input.startsWith("/")) {
                System.out.println("Unknown command");
                continue;
            }

            try {
                if(input.contains("=")) {
                    assignmentProcessor.process(input);
                } else {
                    CalcNumber result = expressionEvaluator.evaluate(input);
                    System.out.println(result);
                }
            } catch (CalculatorException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private void printHelp() {
        System.out.println("The program calculates expressions with variables.");
    }

}
