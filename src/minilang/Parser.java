
package minilang;

import java.util.List;

/**
 * Recursive-descent parser for MiniLang.
 *
 * Group variant:
 * d1 = 8: ^ is right-associative.
 * d2 = 6: % has the same precedence as * and /.
 * Additional operator: xor, between or and and.
 */
public final class Parser {

    private final List<Token> tokens;
    private int pos = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    public static Ast parse(String source) {
        return new Parser(Lexer.tokenize(source)).parseProgram();
    }

    private Token peek() {
        return tokens.get(pos);
    }

    private Token advance() {
        Token token = tokens.get(pos);
        if (!token.kind().equals("EOF")) {
            pos++;
        }
        return token;
    }

    private boolean check(String kind, String value) {
        return peek().is(kind, value);
    }

    private boolean match(String kind, String value) {
        if (check(kind, value)) {
            advance();
            return true;
        }
        return false;
    }

    private Token expect(String kind, String value) {
        if (check(kind, value)) {
            return advance();
        }

        Token token = peek();
        throw MiniLangException.parse(
                token.line(),
                token.col(),
                value != null ? value : kind.toLowerCase()
        );
    }

    private Ast parseProgram() {
        Ast expression = parseExpr();
        expect("EOF", null);
        return expression;
    }

    private Ast parseExpr() {
        return parseLetIf();
    }

    private Ast parseLetIf() {

        if (match("KEYWORD", "let")) {

            if (match("KEYWORD", "fun")) {
                String name = expect("IDENT", null).value();

                expect("OP", "(");
                String parameter = expect("IDENT", null).value();
                expect("OP", ")");
                expect("OP", "=");

                Ast functionBody = parseExpr();

                expect("KEYWORD", "in");

                return new Ast.FunDef(
                        name,
                        parameter,
                        functionBody,
                        parseExpr()
                );
            }

            String name = expect("IDENT", null).value();

            expect("OP", "=");
            Ast value = parseExpr();

            expect("KEYWORD", "in");

            return new Ast.Let(name, value, parseExpr());
        }

        if (match("KEYWORD", "if")) {
            Ast condition = parseExpr();

            expect("KEYWORD", "then");
            Ast thenBranch = parseExpr();

            expect("KEYWORD", "else");
            Ast elseBranch = parseExpr();

            return new Ast.If(condition, thenBranch, elseBranch);
        }

        return parseOr();
    }

    private Ast parseOr() {
        Ast expression = parseXor();

        while (match("KEYWORD", "or")) {
            expression = new Ast.BinOp(
                    "or", expression, parseXor()
            );
        }

        return expression;
    }

    private Ast parseXor() {
        Ast expression = parseAnd();

        while (match("KEYWORD", "xor")) {
            expression = new Ast.BinOp(
                    "xor", expression, parseAnd()
            );
        }

        return expression;
    }

    private Ast parseAnd() {
        Ast expression = parseNot();

        while (match("KEYWORD", "and")) {
            expression = new Ast.BinOp(
                    "and", expression, parseNot()
            );
        }

        return expression;
    }

    private Ast parseNot() {
        if (match("KEYWORD", "not")) {
            return new Ast.Not(parseNot());
        }

        return parseCompare();
    }

    private Ast parseCompare() {
        Ast expression = parseAdd();

        if (match("OP", "<")) {
            return new Ast.BinOp("<", expression, parseAdd());
        }

        if (match("OP", "==")) {
            return new Ast.BinOp("==", expression, parseAdd());
        }

        return expression;
    }

    private Ast parseAdd() {
        Ast expression = parseMul();

        while (true) {
            if (match("OP", "+")) {
                expression = new Ast.BinOp(
                        "+", expression, parseMul()
                );
            } else if (match("OP", "-")) {
                expression = new Ast.BinOp(
                        "-", expression, parseMul()
                );
            } else {
                return expression;
            }
        }
    }

    private Ast parseMul() {
        Ast expression = parseUnary();

        while (true) {
            if (match("OP", "*")) {
                expression = new Ast.BinOp(
                        "*", expression, parseUnary()
                );
            } else if (match("OP", "/")) {
                expression = new Ast.BinOp(
                        "/", expression, parseUnary()
                );
            } else if (match("OP", "%")) {
                expression = new Ast.BinOp(
                        "%", expression, parseUnary()
                );
            } else {
                return expression;
            }
        }
    }

    private Ast parseUnary() {
        if (match("OP", "-")) {
            return new Ast.Neg(parseUnary());
        }

        return parsePower();
    }

    // The recursive right operand makes ^ right-associative.
    private Ast parsePower() {
        Ast expression = parsePrimary();

        if (match("OP", "^")) {
            expression = new Ast.BinOp(
                    "^", expression, parseUnary()
            );
        }

        return expression;
    }

    private Ast parsePrimary() {

        if (check("INT", null)) {
            return new Ast.Num(
                    Integer.parseInt(advance().value())
            );
        }

        if (match("KEYWORD", "true")) {
            return new Ast.Bool(true);
        }

        if (match("KEYWORD", "false")) {
            return new Ast.Bool(false);
        }

        if (check("IDENT", null)) {
            String name = advance().value();

            if (match("OP", "(")) {
                Ast argument = parseExpr();
                expect("OP", ")");
                return new Ast.Call(name, argument);
            }

            return new Ast.Var(name);
        }

        if (match("OP", "(")) {
            Ast expression = parseExpr();
            expect("OP", ")");
            return expression;
        }

        Token token = peek();

        throw MiniLangException.parse(
                token.line(),
                token.col(),
                "expression"
        );
    }
}
