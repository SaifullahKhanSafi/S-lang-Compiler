package i221334_i221212_C;

import java.util.ArrayList;
import java.util.List;

public class ErrorHandler {

    // Inner class to structure the exact output format required
    public static class LexicalError {
        String errorType;
        int line;
        int column;
        String lexeme;
        String reason;

        public LexicalError(String errorType, int line, int column, String lexeme, String reason) {
            this.errorType = errorType;
            this.line = line;
            this.column = column;
            this.lexeme = lexeme;
            this.reason = reason;
        }

        @Override
        public String toString() {
            // Required Format: Error type, line, column, lexeme, reason
            return String.format("Type: %-15s | Line: %-4d | Col: %-4d | Lexeme: %-10s | Reason: %s", 
                    errorType, line, column, "'" + lexeme + "'", reason);
        }
    }

    private List<LexicalError> errors;

    public ErrorHandler() {
        this.errors = new ArrayList<>();
    }

    // Method to register a new error
    public void reportError(String errorType, int line, int column, String lexeme, String reason) {
        errors.add(new LexicalError(errorType, line, column, lexeme, reason));
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    // Output all detected errors
    public void printErrors() {
        if (errors.isEmpty()) {
            System.out.println("\nNo lexical errors found! Scanner completed successfully.");
            return;
        }
        
        System.out.println("\n=== Lexical Errors Detected (" + errors.size() + ") ===");
        for (LexicalError error : errors) {
            System.out.println(error);
        }
    }
}
