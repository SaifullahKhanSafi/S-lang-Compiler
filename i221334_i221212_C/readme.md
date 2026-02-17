# S-Lang Lexical Analyzer

This project contains a complete Lexical Analyzer (Scanner) for a custom programming language, "S-Lang". It features both a hand-coded manual DFA scanner and an automated scanner generated using JFlex.

## 1. Language Information
* **Language Name:** S-Lang
* **File Extension:** `.lang`

## 2. Keyword List and Meanings
S-Lang utilizes the following reserved, case-sensitive keywords:

| Keyword | Meaning / Function |
| :--- | :--- |
| `start` | Marks the entry point of the main program block. |
| `finish` | Marks the exit point of the main program block. |
| `declare` | Used to define and initialize variables. |
| `condition` | Initiates an `if` control flow statement. |
| `else` | The fallback block for a `condition` statement. |
| `loop` | Initiates a standard `while` iteration loop. |
| `break` | Exits the current loop immediately. |
| `continue` | Skips the current iteration and jumps to the next loop evaluation. |
| `function` | Declares a reusable block of code/method. |
| `return` | Returns a value from a function to the caller. |
| `input` | Reads standard input from the user. |
| `output` | Writes standard output to the console. |

## 3. Identifier Rules
Identifiers in S-Lang must strictly adhere to the following rules:
* Must begin with **exactly one** uppercase English letter (`A-Z`).
* Subsequent characters can only be lowercase letters (`a-z`), digits (`0-9`), or underscores (`_`).
* The maximum length of an identifier is 31 characters.

**Valid Examples:**
* `Count_1`
* `Total_sum`
* `Result`

**Invalid Examples:**
* `count` (Starts with a lowercase letter)
* `IsValid` (Contains a second uppercase letter)
* `1st_place` (Starts with a digit)

## 4. Literal Formats
* **Integer Literals:** An optional sign (`+` or `-`) followed by one or more digits. 
  * *Example:* `42`, `-10`, `+0`
* **Floating-Point Literals:** An optional sign, digits, a decimal point `.`, exactly 1 to 6 fractional digits, and an optional exponent part (`e` or `E`).
  * *Example:* `3.14159`, `-2.5e2`, `0.00`
* **Boolean Literals:** Exact string match for true or false values.
  * *Example:* `true`, `false`
* **String Literals:** Text enclosed in double quotes. Supports escape sequences (`\n`, `\t`, `\r`, `\"`, `\\`).
  * *Example:* `"Hello, Lexer!\n"`
* **Character Literals:** A single character or escape sequence enclosed in single quotes.
  * *Example:* `'A'`, `'\n'`

## 5. Operator List and Precedence
Operators are listed from highest (1) to lowest (9) precedence:

1. **Exponentiation:** `**`
2. **Multiplicative:** `*`, `/`, `%`
3. **Additive:** `+`, `-`
4. **Relational:** `<`, `<=`, `>`, `>=`
5. **Equality:** `==`, `!=`
6. **Logical AND:** `&&`
7. **Logical OR:** `||`
8. **Assignment:** `=`, `+=`, `-=`, `*=`, `/=`
9. **Unary Increment/Decrement:** `++`, `--`

## 6. Comment Syntax
The scanner correctly identifies and filters out comments before tokenization.
* **Single-line Comments:** Begin with `##` and ignore all text until the end of the line.
* **Multi-line Comments:** Enclosed within `#*` and `*#`. Can safely span across multiple lines and ignore internal operators/symbols.

## 7. Sample Programs
Please refer to the `tests/` directory for sample code:
1. `test1.lang`: Demonstrates all valid tokens, functions, and variable declarations.
2. `test2.lang`: Demonstrates complex mathematical and relational operator logic.
3. `test3.lang`: Demonstrates string and character escape sequence handling.

## 8. Compilation and Execution Instructions
1. Open terminal and navigate to the project root directory.
2. Ensure you have Java (JDK 8+) installed.
3. Compile all files in the package: `javac -d bin src/ccassign/*.java`
4. Run the main execution file: `java -cp bin ccassign.Main`
*(Alternatively, simply import the folder into Eclipse IDE, set the `src/` folder as a Source Folder, and run `Main.java` as a Java Application).*

## 9. Team Members
* Saifullah Khan (Roll Number: 22i-1334)
* Zaryab Ahmad (Roll Number: 22i-1212)