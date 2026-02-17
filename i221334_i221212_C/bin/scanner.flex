package i221334_i221212_C;

import java.io.*;

%%

/* ----------------- Options and Declarations ----------------- */
%class Yylex
%type Token
%line
%column
%unicode

/* ----------------- Macro Definitions ----------------- */
WhiteSpace = [ \t\r\n]+

/* Comments */
SingleLineComment = "##" [^\n]*
/* Multi-line comment regex adapted for JFlex syntax from the assignment */
MultiLineComment = "#*" ([^*] | \*+ [^#*])* \*+ "#"

/* Keywords and Booleans */
Keyword = "start"|"finish"|"loop"|"condition"|"declare"|"output"|"input"|"function"|"return"|"break"|"continue"|"else"
Boolean = "true"|"false"

/* Identifiers */
Identifier = [A-Z][a-z0-9_]{0,30}

/* Literals */
Digit = [0-9]
Integer = [+-]? {Digit}+
Float = [+-]? {Digit}+ \. {Digit}{1,6} ([eE] [+-]? {Digit}+)?

/* Strings and Chars (handling escapes) */
StringLiteral = \"([^\"\\]|\\[\"\\ntr])*\"
CharLiteral = '([^'\\]|\\['\\ntr])'

/* Operators */
MultiOperator = "**"|"=="|"!="|"<="|">="|"&&"|"||"|"++"|"--"|"+="|"-="|"*="|"/="
SingleOperator = [+\-*/%<>=!]

/* Punctuators */
Punctuator = [(){}\[\];,:]

%%

/* ----------------- Lexical Rules ----------------- */
<YYINITIAL> {
  
  /* Priority 1 & 2: Comments (Ignored/Skipped) */
  {MultiLineComment}   { /* Skip */ }
  {SingleLineComment}  { /* Skip */ }
  
  /* Whitespace */
  {WhiteSpace}         { /* Skip */ }

  /* Priority 3: Multi-character operators */
  {MultiOperator}      { return new Token(TokenType.OPERATOR, yytext(), yyline + 1, yycolumn + 1); }

  /* Priority 4 & 5: Keywords and Booleans */
  {Keyword}            { return new Token(TokenType.KEYWORD, yytext(), yyline + 1, yycolumn + 1); }
  {Boolean}            { return new Token(TokenType.BOOLEAN_LITERAL, yytext(), yyline + 1, yycolumn + 1); }

  /* Priority 6: Identifiers */
  {Identifier}         { return new Token(TokenType.IDENTIFIER, yytext(), yyline + 1, yycolumn + 1); }

  /* Priority 7 & 8: Floating-point and Integer literals */
  /* JFlex automatically applies the longest-match principle here */
  {Float}              { return new Token(TokenType.FLOAT_LITERAL, yytext(), yyline + 1, yycolumn + 1); }
  {Integer}            { return new Token(TokenType.INTEGER_LITERAL, yytext(), yyline + 1, yycolumn + 1); }

  /* Priority 9: String and Character literals */
  {StringLiteral}      { return new Token(TokenType.STRING_LITERAL, yytext(), yyline + 1, yycolumn + 1); }
  {CharLiteral}        { return new Token(TokenType.CHAR_LITERAL, yytext(), yyline + 1, yycolumn + 1); }

  /* Priority 10: Single-character operators */
  {SingleOperator}     { return new Token(TokenType.OPERATOR, yytext(), yyline + 1, yycolumn + 1); }

  /* Priority 11: Punctuators */
  {Punctuator}         { return new Token(TokenType.PUNCTUATOR, yytext(), yyline + 1, yycolumn + 1); }

  /* Error Handling: If no pattern matches, catch the invalid character */
  [^]                  { return new Token(TokenType.ERROR, yytext(), yyline + 1, yycolumn + 1); }
}