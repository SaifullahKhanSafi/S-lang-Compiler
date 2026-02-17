package i221334_i221212_C;

import java.io.FileReader;
import java.io.IOException;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // Point this to your test files directory
        String filePath = "tests/test5.lang"; 
        
        System.out.println("==================================================");
        System.out.println("          RUNNING MANUAL SCANNER");
        System.out.println("==================================================");
        
        try {
            ManualScanner manualScanner = new ManualScanner(filePath);
            List<Token> manualTokens = manualScanner.scan();
            
            for (Token token : manualTokens) {
                System.out.println(token);
            }
            
            // Print out the required statistics and symbol table
            manualScanner.printStatistics();
            manualScanner.getSymbolTable().printTable();
            
        } catch (IOException e) {
            System.err.println("Could not read file: " + e.getMessage());
        }

        System.out.println("\n==================================================");
        System.out.println("          RUNNING JFLEX SCANNER");
        System.out.println("==================================================");
        
        try {
            Yylex jflexScanner = new Yylex(new FileReader(filePath));
            Token token;
            while ((token = jflexScanner.yylex()) != null) {
                if (token.getType() == TokenType.EOF) break;
                System.out.println(token);
            }
        } catch (Exception e) {
            System.err.println("JFlex Error: " + e.getMessage());
        }
    }
}
