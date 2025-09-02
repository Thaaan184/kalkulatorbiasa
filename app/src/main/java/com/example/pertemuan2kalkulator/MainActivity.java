package com.example.pertemuan2kalkulator;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import java.util.Stack;

public class MainActivity extends AppCompatActivity {

    private EditText display;
    private String input = "";
    private boolean lastNumeric = false;
    private boolean lastDot = false;
    private boolean lastOperator = false;
    private boolean lastBracket = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        display = findViewById(R.id.display);
        setupButtonClickListeners();
    }

    private void setupButtonClickListeners() {
        // Tombol angka
        int[] numberButtonIds = {
                R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4,
                R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9
        };

        for (int id : numberButtonIds) {
            findViewById(id).setOnClickListener(v -> {
                Button button = (Button) v;
                appendToInput(button.getText().toString());
                lastNumeric = true;
                lastDot = false;
                lastOperator = false;
                lastBracket = false;
            });
        }

        // Tombol operator
        findViewById(R.id.btn_add).setOnClickListener(v -> appendOperator("+"));
        findViewById(R.id.btn_subtract).setOnClickListener(v -> appendOperator("-"));
        findViewById(R.id.btn_multiply).setOnClickListener(v -> appendOperator("×"));
        findViewById(R.id.btn_divide).setOnClickListener(v -> appendOperator("÷"));
        findViewById(R.id.btn_percent).setOnClickListener(v -> appendOperator("%"));

        // Tombol khusus
        findViewById(R.id.btn_decimal).setOnClickListener(v -> {
            if (lastNumeric && !lastDot && !lastOperator && !lastBracket) {
                appendToInput(".");
                lastDot = true;
                lastNumeric = false;
            }
        });

        findViewById(R.id.btn_open_bracket).setOnClickListener(v -> {
            if (input.isEmpty() || lastOperator || input.endsWith("(")) {
                appendToInput("(");
                lastBracket = true;
                lastNumeric = false;
                lastDot = false;
                lastOperator = false;
            }
        });

        findViewById(R.id.btn_close_bracket).setOnClickListener(v -> {
            if (lastNumeric || input.endsWith(")")) {
                appendToInput(")");
                lastBracket = true;
                lastNumeric = false;
            }
        });

        findViewById(R.id.btn_clear).setOnClickListener(v -> clearInput());

        findViewById(R.id.btn_backspace).setOnClickListener(v -> {
            if (!input.isEmpty()) {
                char lastChar = input.charAt(input.length() - 1);
                input = input.substring(0, input.length() - 1);

                if (input.isEmpty()) {
                    display.setText("0");
                    resetFlags();
                    return;
                }

                display.setText(input);

                // Update flags berdasarkan karakter terakhir yang dihapus
                if (Character.isDigit(lastChar)) {
                    lastNumeric = true;
                    // Periksa apakah masih ada titik di input yang tersisa
                    String currentNumber = getCurrentNumber();
                    lastDot = currentNumber.contains(".");
                } else if (lastChar == '.') {
                    lastDot = false;
                    lastNumeric = true;
                } else if (isOperator(lastChar)) {
                    lastOperator = false;
                    lastNumeric = true;
                } else if (lastChar == '(' || lastChar == ')') {
                    lastBracket = false;
                    lastNumeric = !input.isEmpty() && Character.isDigit(input.charAt(input.length() - 1));
                }
            } else {
                display.setText("0");
                resetFlags();
            }
        });

        findViewById(R.id.btn_equals).setOnClickListener(v -> calculateResult());
    }

    private String getCurrentNumber() {
        if (input.isEmpty()) return "";

        // Cari angka terakhir dalam input
        int i = input.length() - 1;
        while (i >= 0) {
            char c = input.charAt(i);
            if (!Character.isDigit(c) && c != '.') {
                break;
            }
            i--;
        }

        return input.substring(i + 1);
    }

    private void appendToInput(String value) {
        if (input.equals("0") && !value.equals(".")) {
            input = value;
        } else {
            input += value;
        }
        display.setText(input);
    }

    private void appendOperator(String operator) {
        if (lastNumeric || input.endsWith(")")) {
            appendToInput(operator);
            lastOperator = true;
            lastNumeric = false;
            lastDot = false;
            lastBracket = false;
        }
    }

    private void clearInput() {
        input = "";
        display.setText("0");
        resetFlags();
    }

    private void resetFlags() {
        lastNumeric = false;
        lastDot = false;
        lastOperator = false;
        lastBracket = false;
    }

    private boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '×' || c == '÷' || c == '%';
    }

    private void calculateResult() {
        if (input.isEmpty()) {
            Toast.makeText(this, "Masukkan ekspresi matematika terlebih dahulu", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Ganti simbol dengan yang dikenali oleh parser
            String expression = input.replace("×", "*").replace("÷", "/").replace("%", "/100");

            // Evaluasi ekspresi
            double result = evaluateExpression(expression);

            // Format hasil
            String resultStr;
            if (result == (long) result) {
                resultStr = String.valueOf((long) result);
            } else {
                resultStr = String.valueOf(result);
                // Batasi jumlah digit desimal
                if (resultStr.contains(".") && resultStr.length() > resultStr.indexOf(".") + 6) {
                    resultStr = String.format("%.5f", result).replace(",", ".");
                }
            }

            input = resultStr;
            display.setText(resultStr);
            lastNumeric = true;
            lastDot = resultStr.contains(".");
            lastOperator = false;
            lastBracket = false;

        } catch (Exception e) {
            Toast.makeText(this, "Ekspresi matematika tidak valid", Toast.LENGTH_SHORT).show();
        }
    }

    private double evaluateExpression(String expression) {
        // Implementasi evaluator ekspresi matematika
        return new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < expression.length()) ? expression.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < expression.length()) throw new RuntimeException("Unexpected: " + (char)ch);
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if (eat('+')) x += parseTerm(); // addition
                    else if (eat('-')) x -= parseTerm(); // subtraction
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if (eat('*')) x *= parseFactor(); // multiplication
                    else if (eat('/')) x /= parseFactor(); // division
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return parseFactor(); // unary plus
                if (eat('-')) return -parseFactor(); // unary minus

                double x;
                int startPos = this.pos;
                if (eat('(')) { // parentheses
                    x = parseExpression();
                    eat(')');
                } else if ((ch >= '0' && ch <= '9') || ch == '.') { // numbers
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(expression.substring(startPos, this.pos));
                } else {
                    throw new RuntimeException("Unexpected: " + (char)ch);
                }

                return x;
            }
        }.parse();
    }
}