# MCS2301 – MiniLang Group Assignment

## 1. Group Members

| Member | Full Name | Index Number | Email |
|---|---|---|---|
| Member 1 | [Full Name] | 25440088 |wdctharushika@gmail.com |
| Member 2 | [Full Name] | 25440696 | maleeshashavindi@gmail.com |

## 2. Group Variant

The group variant is determined using the last digits of the two student index numbers.

| Rule | Index Number | Digit | Variant |
|---|---|---|---|
| d1 | 25440088 | 8 | Right-associative exponentiation (`^`) |
| d2 | 25440696 | 6 | Modulo (`%`) with the same precedence and associativity as `*` and `/` |

### Additional Constructs

**Construct A – Exclusive OR (`xor`)**
- Operates on Boolean operands and returns a Boolean result.
- Precedence is between `or` and `and`.
- Left-associative.

**Construct B – Modulo (`%`)**
- Operates on integer operands and returns an integer result.
- Has the same precedence and left-associativity as multiplication (`*`) and division (`/`).
- The remainder has the sign of the first operand.

## 3.Video

**Unlisted YouTube Video:** [https://youtu.be/TkiQmjuMpdA]

## 4. Technologies and Requirements

- Java 17 or later
- Python 3.10 or later for the automated test runner
- Java JAR packaging
- Hand-written recursive-descent parser
- No external parser generators or parsing libraries

## 5. Project Structure

```text
25440088_25440696_MCS2301/
│
├── src/
│   └── minilang/
│       ├── Main.java
│       ├── Lexer.java
│       ├── Parser.java
│       ├── Ast.java
│       ├── TypeChecker.java
│       ├── Interpreter.java
│       └── MiniLangException.java
│
├── tests/
│   ├── 25440088/
│   │   ├── modulo.ml
│   │   ├── original_features.ml
│   │   ├── parse_error_missing_operand.ml
│   │   ├── parse_error_missing_parenthesis.ml
│   │   ├── power.ml
│   │   └── xor.ml
│   │
│   ├── 25440696/
│   │   ├── 09_scope_x.ml
│   │   ├── 10_scope_base.ml
│   │   ├── 11_type_error_if.ml
│   │   ├── 12_type_error_function.ml
│   │   ├── 15_runtime_error_modulo_zero.ml
│   │   ├── 16_runtime_error_division_zero.ml
│   │   ├── 17_runtime_error_negative_exponent.ml
│   │   └── 18_modulo_negative_left_operand.ml
│   │
│   └── public/
│       ├── 01_arithmetic.ml
│       ├── 02_let_if.ml
│       ├── 03_scoping.ml
│       ├── 04_type_error.ml
│       └── 05_parse_error.ml
│
├── grammar.ebnf
├── parse_tree.txt
├── variant.txt
├── build.sh
├── minilang.jar
├── run_tests.py
├── results.txt
└── README.md
```

## 6. Building the Project

Ensure that Java 17 or later is installed.

From the project root directory, execute:

```bash
bash build.sh
```

This compiles the Java source files and generates the executable `minilang.jar` file.

## 7. Running MiniLang Programs

The application supports three main operations: AST generation, type checking and program execution.

### 7.1 AST Generation

```bash
java -jar minilang.jar ast tests/25440088/power.ml
```

### 7.2 Type Checking

```bash
java -jar minilang.jar check tests/25440088/power.ml
```

### 7.3 Program Execution

Static scoping:

```bash
java -jar minilang.jar run tests/25440696/09_scope_x.ml --scope=static
```

Dynamic scoping:

```bash
java -jar minilang.jar run tests/25440696/09_scope_x.ml --scope=dynamic
```

## 8. Automated Testing

The project includes an automated test runner that executes test programs and compares actual outputs against the expected outputs specified in the test files.

### Run All Tests

```bash
python run_tests.py
```

### Run Member 1 Tests

```bash
python run_tests.py tests/25440088
```

### Run Member 2 Tests

```bash
python run_tests.py tests/25440696
```

### Run Public Tests

```bash
python run_tests.py tests/public
```

The test runner generates `results.txt`, containing actual outputs and pass/fail results.

The latest verified development test result was **61/61 passed**.

## 9. Individual Test Commands

The following commands reproduce the applicable test stages for each test program.

### 9.1 Member 1 Tests – 25440088

**modulo.ml**

```bash
java -jar minilang.jar ast tests/25440088/modulo.ml
java -jar minilang.jar check tests/25440088/modulo.ml
java -jar minilang.jar run tests/25440088/modulo.ml --scope=static
java -jar minilang.jar run tests/25440088/modulo.ml --scope=dynamic
```

**original_features.ml**

```bash
java -jar minilang.jar ast tests/25440088/original_features.ml
java -jar minilang.jar check tests/25440088/original_features.ml
java -jar minilang.jar run tests/25440088/original_features.ml --scope=static
java -jar minilang.jar run tests/25440088/original_features.ml --scope=dynamic
```

**parse_error_missing_operand.ml**

```bash
java -jar minilang.jar ast tests/25440088/parse_error_missing_operand.ml
```

**parse_error_missing_parenthesis.ml**

```bash
java -jar minilang.jar ast tests/25440088/parse_error_missing_parenthesis.ml
```

**power.ml**

```bash
java -jar minilang.jar ast tests/25440088/power.ml
java -jar minilang.jar check tests/25440088/power.ml
java -jar minilang.jar run tests/25440088/power.ml --scope=static
java -jar minilang.jar run tests/25440088/power.ml --scope=dynamic
```

**xor.ml**

```bash
java -jar minilang.jar ast tests/25440088/xor.ml
java -jar minilang.jar check tests/25440088/xor.ml
java -jar minilang.jar run tests/25440088/xor.ml --scope=static
java -jar minilang.jar run tests/25440088/xor.ml --scope=dynamic
```

### 9.2 Member 2 Tests – 25440696

**09_scope_x.ml**

```bash
java -jar minilang.jar ast tests/25440696/09_scope_x.ml
java -jar minilang.jar check tests/25440696/09_scope_x.ml
java -jar minilang.jar run tests/25440696/09_scope_x.ml --scope=static
java -jar minilang.jar run tests/25440696/09_scope_x.ml --scope=dynamic
```

**10_scope_base.ml**

```bash
java -jar minilang.jar ast tests/25440696/10_scope_base.ml
java -jar minilang.jar check tests/25440696/10_scope_base.ml
java -jar minilang.jar run tests/25440696/10_scope_base.ml --scope=static
java -jar minilang.jar run tests/25440696/10_scope_base.ml --scope=dynamic
```

**11_type_error_if.ml**

```bash
java -jar minilang.jar ast tests/25440696/11_type_error_if.ml
java -jar minilang.jar check tests/25440696/11_type_error_if.ml
```

**12_type_error_function.ml**

```bash
java -jar minilang.jar ast tests/25440696/12_type_error_function.ml
java -jar minilang.jar check tests/25440696/12_type_error_function.ml
```

**15_runtime_error_modulo_zero.ml**

```bash
java -jar minilang.jar ast tests/25440696/15_runtime_error_modulo_zero.ml
java -jar minilang.jar check tests/25440696/15_runtime_error_modulo_zero.ml
java -jar minilang.jar run tests/25440696/15_runtime_error_modulo_zero.ml --scope=static
java -jar minilang.jar run tests/25440696/15_runtime_error_modulo_zero.ml --scope=dynamic
```

**16_runtime_error_division_zero.ml**

```bash
java -jar minilang.jar ast tests/25440696/16_runtime_error_division_zero.ml
java -jar minilang.jar check tests/25440696/16_runtime_error_division_zero.ml
java -jar minilang.jar run tests/25440696/16_runtime_error_division_zero.ml --scope=static
java -jar minilang.jar run tests/25440696/16_runtime_error_division_zero.ml --scope=dynamic
```

**17_runtime_error_negative_exponent.ml**

```bash
java -jar minilang.jar ast tests/25440696/17_runtime_error_negative_exponent.ml
java -jar minilang.jar check tests/25440696/17_runtime_error_negative_exponent.ml
java -jar minilang.jar run tests/25440696/17_runtime_error_negative_exponent.ml --scope=static
java -jar minilang.jar run tests/25440696/17_runtime_error_negative_exponent.ml --scope=dynamic
```

**18_modulo_negative_left_operand.ml**

```bash
java -jar minilang.jar ast tests/25440696/18_modulo_negative_left_operand.ml
java -jar minilang.jar check tests/25440696/18_modulo_negative_left_operand.ml
java -jar minilang.jar run tests/25440696/18_modulo_negative_left_operand.ml --scope=static
java -jar minilang.jar run tests/25440696/18_modulo_negative_left_operand.ml --scope=dynamic
```

### 9.3 Public Tests

**01_arithmetic.ml**

```bash
java -jar minilang.jar ast tests/public/01_arithmetic.ml
java -jar minilang.jar check tests/public/01_arithmetic.ml
java -jar minilang.jar run tests/public/01_arithmetic.ml --scope=static
java -jar minilang.jar run tests/public/01_arithmetic.ml --scope=dynamic
```

**02_let_if.ml**

```bash
java -jar minilang.jar ast tests/public/02_let_if.ml
java -jar minilang.jar check tests/public/02_let_if.ml
java -jar minilang.jar run tests/public/02_let_if.ml --scope=static
java -jar minilang.jar run tests/public/02_let_if.ml --scope=dynamic
```

**03_scoping.ml**

```bash
java -jar minilang.jar ast tests/public/03_scoping.ml
java -jar minilang.jar check tests/public/03_scoping.ml
java -jar minilang.jar run tests/public/03_scoping.ml --scope=static
java -jar minilang.jar run tests/public/03_scoping.ml --scope=dynamic
```

**04_type_error.ml**

```bash
java -jar minilang.jar ast tests/public/04_type_error.ml
java -jar minilang.jar check tests/public/04_type_error.ml
```

**05_parse_error.ml**

```bash
java -jar minilang.jar ast tests/public/05_parse_error.ml
```

## 10. Implemented Language Features

### Core Language

- Integer and Boolean literals
- Variables and let bindings
- Arithmetic operators: `+`, `-`, `*`, `/`, `^`
- Comparison operators: `<`, `==`
- Boolean operators: `and`, `or`, `not`
- Conditional expressions: `if ... then ... else ...`
- Function definitions and function applications
- Static and dynamic scoping

### Group-Specific Features

- Exclusive OR (`xor`)
- Modulo (`%`)
- Right-associative exponentiation (`^`)

### Error Handling

The implementation provides formatted error messages for:

- Syntax errors
- Type errors
- Division by zero
- Modulo by zero
- Negative exponentiation



