# Sid - Calculator

A modern, high-performance desktop graphical calculator developed in Java 17 using Swing and custom 2D anti-aliased rendering. The application features Standard and Scientific computation modes, real-time expression evaluation, interactive keyboard feedback, persistent calculation history, and theme switching.

---

## Overview

Sid - Calculator is designed to provide an intuitive, responsive, and aesthetically pleasing calculation experience. It implements Dijkstra's Shunting-Yard algorithm to parse and evaluate mathematical expressions with strict operator precedence, floating-point precision correction, and robust error handling.

---

## Features

### Core Capabilities
- **High-Contrast User Interface**: Clean default light mode and dark mode theme toggle with custom-rendered, anti-aliased UI components.
- **Interactive Keyboard Synchronization**: Pressing physical keyboard keys triggers real-time visual feedback on corresponding GUI buttons.
- **Dual Computation Modes**:
  - **Standard Mode**: Basic arithmetic (`+`, `-`, `×`, `÷`), modulo (`%`), powers (`x²`, `x³`), roots (`√`), reciprocals (`1/x`), balanced parentheses, sign inversion (`±`), and deletion (`DEL`, `C`).
  - **Scientific Mode**: Trigonometry (`sin`, `cos`, `tan`), inverse trigonometry (`asin`, `acos`, `atan`), hyperbolic functions (`sinh`, `cosh`, `tanh`), logarithms (`log10`, `ln`, `log2`), exponentiation (`x^y`), cube roots (`cbrt`), absolute values (`abs`), factorials (`n!`), constants (`π`, `e`), and degree/radian toggle (`DEG`/`RAD`).
- **Calculation History**: Dedicated collapsible history sidebar tracking past equations with timestamps and click-to-restore functionality.
- **Memory Operations**: Support for Memory Clear (`MC`), Memory Recall (`MR`), Memory Addition (`M+`), and Memory Store (`MS`).
- **High-Precision Arithmetic**: Expression parsing engine mitigates IEEE-754 precision artifacts (e.g., `0.1 + 0.2 = 0.3`).
- **Clipboard Integration**: Click any result to copy it to the system clipboard, with keyboard shortcuts for copy (`Ctrl+C`) and paste (`Ctrl+V`).

---

## Project Structure

```
Sid-Calculator/
├── src/
│   └── com/
│       └── calculator/
│           ├── Main.java                  # Application entry point & rendering initialization
│           ├── engine/
│           │   ├── ExpressionParser.java  # Shunting-Yard expression evaluator
│           │   ├── ScientificMath.java    # Mathematical functions and precision formatters
│           │   └── Token.java             # Token definitions for lexical analysis
│           ├── model/
│           │   ├── CalculationHistory.java# History state management
│           │   └── HistoryItem.java       # Calculation record model
│           ├── ui/
│           │   ├── CalculatorFrame.java   # Main application window & event dispatching
│           │   ├── DisplayPanel.java      # Dual-line expression and result display
│           │   ├── HistoryPanel.java      # Collapsible calculation history sidebar
│           │   ├── KeypadPanel.java       # Button grid layout and key mapping
│           │   ├── Theme.java             # Color palettes, typography, and theme state
│           │   └── components/
│           │       └── ModernButton.java  # Custom anti-aliased button component
│           └── test/
│               └── ParserTest.java        # Comprehensive automated test suite
├── bin/                                   # Compiled bytecode output directory
├── build_and_run.bat                      # Build and launch automation script
├── make_jar.bat                           # Standalone JAR packaging script
├── Sid-Calculator.jar                     # Standalone executable JAR binary
├── .gitignore                             # Git ignore rules
└── README.md                              # Project documentation
```

---

## Keyboard Shortcuts

| Key Combination | Action |
| --- | --- |
| `0` - `9` | Input Digits |
| `.` | Decimal Point |
| `+`, `-`, `*`, `/` | Arithmetic Operators |
| `%` | Modulo Operator |
| `^` | Exponentiation |
| `(`, `)` | Balanced Parentheses |
| `!` | Factorial |
| `Enter` / `=` | Evaluate Expression |
| `Backspace` | Delete Last Character (`DEL`) |
| `Escape` | Clear All (`C`) |
| `Ctrl + C` | Copy Result to Clipboard |
| `Ctrl + V` | Paste Expression from Clipboard |
| `Ctrl + H` | Toggle History Sidebar |
| `Ctrl + S` | Switch between Standard and Scientific Modes |
| `Ctrl + T` | Toggle Light and Dark Themes |

---

## Build and Execution

### Prerequisites
- Java Development Kit (JDK) 17 or higher
- Windows / macOS / Linux

### Method 1: Run the Precompiled Executable JAR
```bash
java -jar Sid-Calculator.jar
```
*(On Windows, you can also double-click `Sid-Calculator.jar` directly).*

### Method 2: Compile and Run via Batch Script (Windows)
```cmd
build_and_run.bat
```

### Method 3: Compile and Run via Command Line
```bash
# 1. Create the binary output directory
mkdir bin

# 2. Compile source files
javac -encoding UTF-8 -d bin src/com/calculator/engine/*.java src/com/calculator/model/*.java src/com/calculator/ui/components/*.java src/com/calculator/ui/*.java src/com/calculator/Main.java src/com/calculator/test/*.java

# 3. Launch the application
java -cp bin com.calculator.Main
```

### Method 4: Package into a Standalone Executable JAR
```cmd
make_jar.bat
```

---

## Verification & Automated Testing

The calculation engine includes a comprehensive test suite covering arithmetic precedence, associativity, scientific functions, radian/degree conversions, precision formatting, and syntax/arithmetic exceptions.

To execute the test suite:
```bash
java -cp bin com.calculator.test.ParserTest
```

---

## License

This project is licensed under the MIT License.
