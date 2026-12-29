package minilang;

import java.util.HashMap;
import java.util.Map;

/**
 * Type checker for MiniLang.
 *
 * env is the inherited attribute: it maps variable names to types.
 * The returned String is the synthesised attribute: the type of the AST node.
 */
public final class TypeChecker {

    public static final String INT = "int";
    public static final String BOOL = "bool";
    public static final String FUN = "int -> int";

    private TypeChecker() {}

    public static String check(Ast node) {
        return typeOf(node, Map.of());
    }

    public static String typeOf(Ast node, Map<String, String> env) {

        // Integer literal
        if (node instanceof Ast.Num) {
            return INT;
        }

        // Boolean literal
        if (node instanceof Ast.Bool) {
            return BOOL;
        }

        // Variable reference
        if (node instanceof Ast.Var var) {
            String type = env.get(var.name());

            if (type == null) {
                throw MiniLangException.type(
                    "undeclared variable '" + var.name() + "'"
                );
            }

            if (FUN.equals(type)) {
                throw MiniLangException.type(
                    "'" + var.name() + "' is a function, not a variable"
                );
            }

            return type;
        }

        // Binary operators
        if (node instanceof Ast.BinOp bin) {
            String leftType = typeOf(bin.left(), env);
            String rightType = typeOf(bin.right(), env);
            String op = bin.op();

            switch (op) {
                // Integer arithmetic, including variant modulo
                case "+", "-", "*", "/", "^", "%" -> {
                    requireType(leftType, INT, op + " left operand");
                    requireType(rightType, INT, op + " right operand");
                    return INT;
                }

                // Integer comparisons
                case "<", "==" -> {
                    requireType(leftType, INT, op + " left operand");
                    requireType(rightType, INT, op + " right operand");
                    return BOOL;
                }

                // Boolean operators, including variant XOR
                case "and", "or", "xor" -> {
                    requireType(leftType, BOOL, op + " left operand");
                    requireType(rightType, BOOL, op + " right operand");
                    return BOOL;
                }

                default -> throw MiniLangException.type(
                    "unknown binary operator '" + op + "'"
                );
            }
        }

        // Boolean negation
        if (node instanceof Ast.Not not) {
            String exprType = typeOf(not.expr(), env);
            requireType(exprType, BOOL, "not operand");
            return BOOL;
        }

        // Unary minus (supported by the supplied AST)
        if (node instanceof Ast.Neg neg) {
            String exprType = typeOf(neg.expr(), env);
            requireType(exprType, INT, "unary minus operand");
            return INT;
        }

        // let x = value in body
        if (node instanceof Ast.Let let) {
            String valueType = typeOf(let.value(), env);

            Map<String, String> bodyEnv = new HashMap<>(env);
            bodyEnv.put(let.name(), valueType);

            return typeOf(let.body(), bodyEnv);
        }

        // if condition then branch else branch
        if (node instanceof Ast.If conditional) {
            String conditionType = typeOf(conditional.cond(), env);
            requireType(conditionType, BOOL, "if condition");

            String thenType = typeOf(conditional.thenBranch(), env);
            String elseType = typeOf(conditional.elseBranch(), env);

            if (!thenType.equals(elseType)) {
                throw MiniLangException.type(
                    "if branches must have the same type (found "
                    + thenType + " and " + elseType + ")"
                );
            }

            return thenType;
        }

        // let fun f(x) = functionBody in rest
        if (node instanceof Ast.FunDef fun) {

            // The function body inherits the surrounding environment.
            // The parameter is always an integer.
            Map<String, String> functionEnv = new HashMap<>(env);
            functionEnv.put(fun.param(), INT);

            String bodyType = typeOf(fun.body(), functionEnv);

            if (!INT.equals(bodyType)) {
                throw MiniLangException.type(
                    "function '" + fun.name()
                    + "' must return int, found " + bodyType
                );
            }

            // The function is available in the rest expression,
            // but is not added to its own body environment (non-recursive).
            Map<String, String> restEnv = new HashMap<>(env);
            restEnv.put(fun.name(), FUN);

            return typeOf(fun.rest(), restEnv);
        }

        // Function application: f(argument)
        if (node instanceof Ast.Call call) {
            String functionType = env.get(call.name());

            if (functionType == null) {
                throw MiniLangException.type(
                    "undeclared function '" + call.name() + "'"
                );
            }

            if (!FUN.equals(functionType)) {
                throw MiniLangException.type(
                    "'" + call.name() + "' is not a function"
                );
            }

            String argumentType = typeOf(call.arg(), env);
            requireType(argumentType, INT, "function argument");

            return INT;
        }

        // Max is present in the starter AST for other variants,
        // but it is not part of this group's assigned variant.
        if (node instanceof Ast.Max) {
            throw MiniLangException.type(
                "max is not supported by this group variant"
            );
        }

        throw MiniLangException.type("unsupported expression");
    }

    private static void requireType(
        String actual,
        String expected,
        String context
    ) {
        if (!expected.equals(actual)) {
            throw MiniLangException.type(
                context + " requires " + expected + ", found " + actual
            );
        }
    }
}