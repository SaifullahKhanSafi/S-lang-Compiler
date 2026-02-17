# Custom Compiler Lexical Analyzer

## 1. Language Information
* **Language Name:** S-Lang
* **File Extension:** `.lang`

## 2. Keywords
The language includes the following reserved, case-sensitive keywords:
* `start`, `finish`: Program entry and exit points.
* `loop`, `condition`, `else`: Control flow and branching.
* `declare`: Variable declaration.
* `input`, `output`: I/O operations.
* `function`, `return`: Method definitions and returns.
* `break`, `continue`: Loop control.

## 3. Identifier Rules
* Must begin with exactly one Uppercase letter (A-Z).
* Subsequent characters can be lowercase letters (a-z), digits (0-9), or underscores (_).
* Total length cannot exceed 31 characters.
* **Valid Example:** `Count_1`, `Result`
* **Invalid Example:** `count` (lowercase start), `Is_Valid` (multiple uppercase).

## 4. Literal Formats
* **Integer:** Optional sign followed by digits (e.g., `42`, `-10`).
* **Floating-Point:** Optional sign, digits, a decimal, 1 to 6 fractional digits, and an optional exponent (e.g., `3.14159`, `-2.5e2`).
* **Boolean:** Exact match `true` or `false`.
* **String:** Enclosed in double quotes, supports escape sequences `\n`, `\t`, `\r`, `\"`, `\\` (e.g., `"Hello\n"`).
* **Character:** Enclosed in single quotes (e.g., `'A'`, `'\n'`).

## 5. Operator Precedence (Highest to Lowest)
1. `**` (Exponentiation)
2. `*`, `/`, `%` (Multiplicative)
3. `+`, `-` (Additive)
4. `<`, `<=`, `>`, `>=` (Relational)
5. `==`, `!=` (Equality)
6. `&&` (Logical AND)
7. `||` (Logical OR)
8. `=`, `+=`, `-=`, `*=`, `/=` (Assignment)

## 6. Comment Syntax
* **Single-line:** Starts with `##` and ignores everything until a newline.
* **Multi-line:** Starts with `#*` and ends with `*#`. Can span multiple lines.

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