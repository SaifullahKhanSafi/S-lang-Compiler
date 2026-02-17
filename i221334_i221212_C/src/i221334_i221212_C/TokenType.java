package i221334_i221212_C;

public enum TokenType {
    KEYWORD,
    IDENTIFIER,
    INTEGER_LITERAL,
    FLOAT_LITERAL,
    STRING_LITERAL,
    CHAR_LITERAL,
    BOOLEAN_LITERAL,
    OPERATOR,
    PUNCTUATOR,
    COMMENT, // Will be filtered out but good to track for stats
    ERROR,
    EOF // End of File
}