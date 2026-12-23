
package minilang;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Lexer for MiniLang.
 *
 * Comments start with '#' and continue to the end of the line.
 * Recognises integer literals, identifiers, keywords, operators
 * and punctuation.
 *
 * Group variant:
 * - xor: Boolean exclusive OR keyword.
 * - ^: Power operator.
 * - %: Modulo operator.
 */
public final class Lexer {

    // Core MiniLang keywords.
    static final Set<String> KEYWORDS = Set.of(
            "let", "in", "fun", "if", "then", "else",
            "true", "false", "and", "or", "not"
    );

    // Additional keyword for this group's variant.
    static final Set<String> VARIANT_KEYWORDS = Set.of("xor");

    // Operators are checked longest first.
    static final String[] OPERATORS = {
            "<=", "==", "!=",
            "+", "-", "*", "/", "^", "%",
            "<", "=",
            "(", ")", ","
    };

    private Lexer() {
        // Utility class; prevent object creation.
    }

    // Check whether a character is an ASCII digit.
    private static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    // Check whether a character is an ASCII letter.
    private static boolean isLetter(char c) {
        return (c >= 'a' && c <= 'z')
                || (c >= 'A' && c <= 'Z');
    }

    /**
     * Converts MiniLang source code into a list of tokens.
     *
     * @param src source program
     * @return list of tokens ending with EOF
     */
    public static List<Token> tokenize(String src) {

        List<Token> tokens = new ArrayList<>();

        int i = 0;
        int line = 1;
        int col = 1;
        int n = src.length();

        while (i < n) {

            char ch = src.charAt(i);

            // Handle new lines.
            if (ch == '\n') {
                i++;
                line++;
                col = 1;
                continue;
            }

            // Ignore spaces, tabs and carriage returns.
            if (ch == ' ' || ch == '\t' || ch == '\r') {
                i++;
                col++;
                continue;
            }

            // Ignore comments beginning with #.
            if (ch == '#') {
                while (i < n && src.charAt(i) != '\n') {
                    i++;
                    col++;
                }
                continue;
            }

            int startCol = col;

            // Recognise integer literals.
            if (isDigit(ch)) {

                int j = i;

                while (j < n && isDigit(src.charAt(j))) {
                    j++;
                }

                String number = src.substring(i, j);

                tokens.add(new Token(
                        "INT",
                        number,
                        line,
                        startCol
                ));

                col += j - i;
                i = j;

                continue;
            }

            // Recognise identifiers and keywords.
            if (isLetter(ch)) {

                int j = i;

                while (j < n &&
                        (isLetter(src.charAt(j))
                                || isDigit(src.charAt(j))
                                || src.charAt(j) == '_')) {
                    j++;
                }

                String word = src.substring(i, j);

                String kind;

                if (KEYWORDS.contains(word)
                        || VARIANT_KEYWORDS.contains(word)) {
                    kind = "KEYWORD";
                } else {
                    kind = "IDENT";
                }

                tokens.add(new Token(
                        kind,
                        word,
                        line,
                        startCol
                ));

                col += j - i;
                i = j;

                continue;
            }

            // Recognise operators and punctuation.
            boolean matched = false;

            for (String op : OPERATORS) {

                if (src.startsWith(op, i)) {

                    tokens.add(new Token(
                            "OP",
                            op,
                            line,
                            startCol
                    ));

                    i += op.length();
                    col += op.length();

                    matched = true;
                    break;
                }
            }

            // Report an invalid character.
            if (!matched) {

                throw MiniLangException.parse(
                        line,
                        col,
                        "a valid token, found '" + ch + "'"
                );
            }
        }

        // Add the end-of-file token.
        tokens.add(new Token(
                "EOF",
                "",
                line,
                col
        ));

        return tokens;
    }
}
