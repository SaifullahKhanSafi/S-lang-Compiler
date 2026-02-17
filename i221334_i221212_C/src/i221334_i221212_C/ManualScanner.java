package i221334_i221212_C;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class ManualScanner {
    private String sourceCode;
    private int position;
    private int currentLine;
    private int currentColumn;
    private ErrorHandler errorHandler;
    
    // Statistics Trackers
    private int totalTokensCount;
    private int linesProcessed;
    private int commentsRemovedCount;
    private int[] tokenTypeCounts; // Array matching TokenType enum size

    private SymbolTable symbolTable;
    private List<Token> tokens;

    public ManualScanner(String filePath) throws IOException {
        this.sourceCode = readFile(filePath);
        this.position = 0;
        this.currentLine = 1;
        this.currentColumn = 1;
        
        this.errorHandler = new ErrorHandler();
        
        this.totalTokensCount = 0;
        this.commentsRemovedCount = 0;
        this.tokenTypeCounts = new int[TokenType.values().length];
        
        this.symbolTable = new SymbolTable();
        this.tokens = new ArrayList<>();
    }

    private String readFile(String filePath) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
                linesProcessed++;
            }
        }
        return sb.toString();
    }

    // Main entry point for scanning
    public List<Token> scan() {
        while (position < sourceCode.length()) {
            char currentChar = sourceCode.charAt(position);

            // Pre-processing: Handle Whitespace
            if (Character.isWhitespace(currentChar)) {
                handleWhitespace(currentChar);
                continue;
            }

            // TODO: Implement DFA branching logic here
            // Checking patterns in exact priority order (Comments -> Ops -> Keywords -> etc.)
            Token nextToken = getNextToken();
            
            if (nextToken != null) {
                // Error Recovery: If it's an error, log it but DO NOT add it to the valid tokens list.
                // The loop automatically continues to the next character/token!
                if (nextToken.getType() == TokenType.ERROR) {
                    categorizeAndReportError(nextToken);
                } else {
                    tokens.add(nextToken);
                    totalTokensCount++;
                    tokenTypeCounts[nextToken.getType().ordinal()]++;
                    
                    if (nextToken.getType() == TokenType.IDENTIFIER) {
                        symbolTable.insert(nextToken.getLexeme(), "IDENTIFIER", nextToken.getLine());
                    }
                }
            }
        }
        return tokens;
    }

    private void handleWhitespace(char c) {
        if (c == '\n') {
            currentLine++;
            currentColumn = 1;
        } else {
            currentColumn++;
        }
        position++;
    }
    
    // ... Methods for getNextToken() and individual DFA recognizers go here
    
    private Token getNextToken() {
        if (position >= sourceCode.length()) {
            return new Token(TokenType.EOF, "", currentLine, currentColumn);
        }

        // Priority 1 & 2: Comments (Filtered out, but we need to parse them to skip them)
        if (matchMultiLineComment()) return null; // Returning null tells scan() to continue without adding a token
        if (matchSingleLineComment()) return null;

        // Priority 3: Multi-character operators
        Token token = matchMultiCharOperator();
        if (token != null) return token;

        // Priority 4, 5 & 6: Keywords, Booleans, and Identifiers
        // Because they all start with letters, we parse the word first, then categorize it.
        token = matchWordTokens(); 
        if (token != null) return token;

        // Priority 7 & 8: Floating-point and Integer literals
        token = matchNumberLiterals();
        if (token != null) return token;

        // Priority 9: String and Character literals
        token = matchStringOrCharLiteral();
        if (token != null) return token;

        // Priority 10: Single-character operators
        token = matchSingleCharOperator();
        if (token != null) return token;

        // Priority 11: Punctuators
        token = matchPunctuator();
        if (token != null) return token;

        // If nothing matched, it's an error (e.g., an illegal character like @)
        char invalidChar = sourceCode.charAt(position);
        Token errorToken = new Token(TokenType.ERROR, String.valueOf(invalidChar), currentLine, currentColumn);
        position++;
        currentColumn++;
        return errorToken;
    }
    
    private boolean matchSingleLineComment() {
        if (position + 1 < sourceCode.length() && 
            sourceCode.charAt(position) == '#' && sourceCode.charAt(position + 1) == '#') {
            
            position += 2; // Skip '##'
            currentColumn += 2;
            
            // State 2: Loop until newline
            while (position < sourceCode.length() && sourceCode.charAt(position) != '\n') {
                position++;
                currentColumn++;
            }
            commentsRemovedCount++;
            return true;
        }
        return false;
    }

    private boolean matchMultiLineComment() {
        if (position + 1 < sourceCode.length() && 
            sourceCode.charAt(position) == '#' && sourceCode.charAt(position + 1) == '*') {
            
            int startLine = currentLine;
            position += 2;
            currentColumn += 2;
            
            // Loop until we find '*#'
            while (position + 1 < sourceCode.length()) {
                if (sourceCode.charAt(position) == '\n') {
                    currentLine++;
                    currentColumn = 1;
                    position++;
                } else if (sourceCode.charAt(position) == '*' && sourceCode.charAt(position + 1) == '#') {
                    position += 2;
                    currentColumn += 2;
                    commentsRemovedCount++;
                    return true; 
                } else {
                    position++;
                    currentColumn++;
                }
            }
            // If we exit the loop, the comment is unclosed (Error Handling Phase 3)
            System.err.println("Error: Unclosed multi-line comment starting at line " + startLine);
            return true; 
        }
        return false;
    }
    
    private Token matchMultiCharOperator() {
        if (position + 1 >= sourceCode.length()) return null;

        String twoChars = sourceCode.substring(position, position + 2);
        String[] multiOps = {"**", "==", "!=", "<=", ">=", "&&", "||", "++", "--", "+=", "-=", "*=", "/="};

        for (String op : multiOps) {
            if (twoChars.equals(op)) {
                Token t = new Token(TokenType.OPERATOR, op, currentLine, currentColumn);
                position += 2;
                currentColumn += 2;
                return t;
            }
        }
        return null;
    }
    
    private Token matchWordTokens() {
        char c = sourceCode.charAt(position);
        
        // Words must start with a letter (Identifier rules and Keywords both require this)
        if (!Character.isLetter(c)) return null;

        int startPos = position;
        int startCol = currentColumn;

        // Consume all subsequent letters, digits, and underscores (longest match)
        while (position < sourceCode.length()) {
            char nextChar = sourceCode.charAt(position);
            if (Character.isLetterOrDigit(nextChar) || nextChar == '_') {
                position++;
                currentColumn++;
            } else {
                break;
            }
        }

        String word = sourceCode.substring(startPos, position);

        // Priority 4: Check exact Keyword matches
        String[] keywords = {"start", "finish", "loop", "condition", "declare", 
                             "output", "input", "function", "return", "break", 
                             "continue", "else"};
        for (String kw : keywords) {
            if (word.equals(kw)) {
                return new Token(TokenType.KEYWORD, word, currentLine, startCol);
            }
        }

        // Priority 5: Check Boolean Literals (case-sensitive)
        if (word.equals("true") || word.equals("false")) {
            return new Token(TokenType.BOOLEAN_LITERAL, word, currentLine, startCol);
        }

        // Priority 6: Check Identifiers 
        // Must start with Uppercase, followed by lowercase/digit/_, max 31 characters total.
        if (word.matches("[A-Z][a-z0-9_]{0,30}")) {
            return new Token(TokenType.IDENTIFIER, word, currentLine, startCol);
        }

        // If it reaches here, it's an invalid identifier (e.g., starts with lowercase but isn't a keyword)
        return new Token(TokenType.ERROR, word, currentLine, startCol); 
    }
    
    private Token matchNumberLiterals() {
        if (position >= sourceCode.length()) return null;

        char c = sourceCode.charAt(position);
        boolean hasSign = (c == '+' || c == '-');
        
        int tempPos = position;
        if (hasSign) tempPos++; // Look ahead past the sign
        
        // A valid number MUST have a digit either immediately, or immediately after a sign
        if (tempPos >= sourceCode.length() || !Character.isDigit(sourceCode.charAt(tempPos))) {
            return null; 
        }

        int startPos = position;
        int startCol = currentColumn;
        
        // Sync position up with our lookahead
        position = tempPos;
        currentColumn += (hasSign ? 1 : 0);

        // Consume the integer portion
        while (position < sourceCode.length() && Character.isDigit(sourceCode.charAt(position))) {
            position++;
            currentColumn++;
        }

        boolean isFloat = false;

        // Check for decimal point indicating a Floating-Point Literal
        if (position < sourceCode.length() && sourceCode.charAt(position) == '.') {
            // Must have a digit after the dot
            if (position + 1 < sourceCode.length() && Character.isDigit(sourceCode.charAt(position + 1))) {
                isFloat = true;
                position++; // Consume '.'
                currentColumn++;
                
                int decimalCount = 0;
                // Consume fractional digits
                while (position < sourceCode.length() && Character.isDigit(sourceCode.charAt(position))) {
                    position++;
                    currentColumn++;
                    decimalCount++;
                }
                
                // Enforce the {1,6} constraint explicitly
                if (decimalCount > 6) {
                    return new Token(TokenType.ERROR, sourceCode.substring(startPos, position), currentLine, startCol);
                }

                // Check for optional Exponent part (e or E)
                if (position < sourceCode.length() && (sourceCode.charAt(position) == 'e' || sourceCode.charAt(position) == 'E')) {
                    int expPos = position + 1;
                    
                    // Exponent can have an optional sign
                    if (expPos < sourceCode.length() && (sourceCode.charAt(expPos) == '+' || sourceCode.charAt(expPos) == '-')) {
                        expPos++;
                    }
                    
                    // Exponent must be followed by digits
                    if (expPos < sourceCode.length() && Character.isDigit(sourceCode.charAt(expPos))) {
                        // Calculate column offset before changing position
                        currentColumn += (expPos - position);
                        position = expPos; 
                        
                        while (position < sourceCode.length() && Character.isDigit(sourceCode.charAt(position))) {
                            position++;
                            currentColumn++;
                        }
                    }
                }
            }
        }

        String lexeme = sourceCode.substring(startPos, position);
        if (isFloat) {
            return new Token(TokenType.FLOAT_LITERAL, lexeme, currentLine, startCol);
        } else {
            return new Token(TokenType.INTEGER_LITERAL, lexeme, currentLine, startCol);
        }
    }
    
    private Token matchStringOrCharLiteral() {
        if (position >= sourceCode.length()) return null;
        char c = sourceCode.charAt(position);
        
        // --- String Literals ---
        if (c == '"') {
            int startPos = position;
            int startLine = currentLine;
            int startCol = currentColumn;
            
            position++;
            currentColumn++;
            boolean isClosed = false;
            
            while (position < sourceCode.length()) {
                char nextChar = sourceCode.charAt(position);
                
                // Handle Escape Sequences (e.g., \", \\, \n)
                if (nextChar == '\\') {
                    position += 2;
                    currentColumn += 2;
                    continue;
                }
                // Track newlines if the string spans multiple lines
                if (nextChar == '\n') {
                    currentLine++;
                    currentColumn = 1;
                    position++;
                    continue;
                }
                // Closing quote found
                if (nextChar == '"') {
                    position++;
                    currentColumn++;
                    isClosed = true;
                    break;
                }
                
                position++;
                currentColumn++;
            }
            
            String lexeme = sourceCode.substring(startPos, position);
            if (!isClosed) {
                // Error: Unterminated string
                return new Token(TokenType.ERROR, lexeme, startLine, startCol);
            }
            return new Token(TokenType.STRING_LITERAL, lexeme, startLine, startCol);
        } 
        
        // --- Character Literals ---
        else if (c == '\'') {
            int startPos = position;
            int startCol = currentColumn;
            
            position++;
            currentColumn++;
            
            // Check for escape sequence
            if (position < sourceCode.length() && sourceCode.charAt(position) == '\\') {
                position += 2;
                currentColumn += 2;
            } else {
                position++;
                currentColumn++;
            }
            
            // Check for closing quote
            if (position < sourceCode.length() && sourceCode.charAt(position) == '\'') {
                position++;
                currentColumn++;
                String lexeme = sourceCode.substring(startPos, position);
                return new Token(TokenType.CHAR_LITERAL, lexeme, currentLine, startCol);
            } else {
                // Error: Malformed character literal. Skip until we find a closing quote or whitespace.
                while (position < sourceCode.length() && sourceCode.charAt(position) != '\'' && !Character.isWhitespace(sourceCode.charAt(position))) {
                    position++;
                    currentColumn++;
                }
                if (position < sourceCode.length() && sourceCode.charAt(position) == '\'') {
                    position++;
                    currentColumn++;
                }
                return new Token(TokenType.ERROR, sourceCode.substring(startPos, position), currentLine, startCol);
            }
        }
        
        return null;
    }
    
    private Token matchSingleCharOperator() {
        if (position >= sourceCode.length()) return null;
        char c = sourceCode.charAt(position);
        
        // String containing all valid single-char operators
        String singleOps = "+-*/%<>!=";
        
        if (singleOps.indexOf(c) != -1) {
            Token t = new Token(TokenType.OPERATOR, String.valueOf(c), currentLine, currentColumn);
            position++;
            currentColumn++;
            return t;
        }
        
        return null;
    }
    
    private Token matchPunctuator() {
        if (position >= sourceCode.length()) return null;
        char c = sourceCode.charAt(position);
        
        // String containing all valid punctuators
        String punctuators = "(){}[],;:";
        
        if (punctuators.indexOf(c) != -1) {
            Token t = new Token(TokenType.PUNCTUATOR, String.valueOf(c), currentLine, currentColumn);
            position++;
            currentColumn++;
            return t;
        }
        
        return null;
    }
    
    private void categorizeAndReportError(Token errorToken) {
        String lexeme = errorToken.getLexeme();
        int line = errorToken.getLine();
        int col = errorToken.getColumn();
        
        if (lexeme.matches("[A-Za-z].*")) {
            errorHandler.reportError("Invalid Identifier", line, col, lexeme, "Exceeds length limits or contains invalid characters.");
        } else if (lexeme.startsWith("\"") || lexeme.startsWith("'")) {
            errorHandler.reportError("Malformed Literal", line, col, lexeme, "Unterminated string or character literal.");
        } else if (Character.isDigit(lexeme.charAt(0))) {
            errorHandler.reportError("Malformed Literal", line, col, lexeme, "Exceeds decimal limits or invalid format.");
        } else {
            errorHandler.reportError("Invalid Character", line, col, lexeme, "Character not recognized in language grammar.");
        }
    }
    
    public SymbolTable getSymbolTable() { return symbolTable; }
    
    public void printStatistics() {
        System.out.println("\n--- Scanner Statistics ---");
        System.out.println("Total Tokens Found: " + totalTokensCount);
        System.out.println("Lines Processed: " + linesProcessed);
        System.out.println("Comments Removed: " + commentsRemovedCount);
        errorHandler.printErrors();
    }
    
    
}
