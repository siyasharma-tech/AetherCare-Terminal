import java.util.Scanner;

/** Small helper around Scanner so every menu reads input the same way. */
class ConsoleInput {
    private final Scanner scanner = new Scanner(System.in);

    String ask(String label) {
        System.out.print(label + ": ");
        return scanner.nextLine().trim();
    }

    String askRequired(String label, int max) throws InvalidInputException {
        String value = ask(label);
        Validator.requireText(value, label, max);
        return value;
    }

    int askNumber(String label, int min, int max) throws InvalidInputException {
        return Validator.parseInt(ask(label), label, min, max);
    }

    void close() {
        scanner.close();
    }
}
