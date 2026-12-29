package minilang;
import java.util.HashMap;
import java.util.Map;
public final class Interpreter {
    private Interpreter() {}
    /*
     * Internal function value.
     *
     * Static scope: closure stores the environment where the function
     * was defined.
     *
     * Dynamic scope: closure is null; the caller's environment is used.
     */
    private record FunctionValue(
        String param,
        Ast body,
        Map<String, Object> closure
    ) {}
    public static Object evaluate(
        Ast node,
        Map<String, Object> env,
        String scope
    ) {
        if (!"static".equals(scope) && !"dynamic".equals(scope)) {
            throw MiniLangException.runtime("unknown scope '" + scope + "'");
        }
        // Integer literal
        if (node instanceof Ast.Num num) {
            return num.value();
        }
        // Boolean literal
        if (node instanceof Ast.Bool bool) {
            return bool.value();
        }
        // Variable lookup
        if (node instanceof Ast.Var var) {
            if (!env.containsKey(var.name())) {
                throw MiniLangException.runtime(
                    "undefined variable '" + var.name() + "'"
                );
            }
            Object value = env.get(var.name());
            if (value instanceof FunctionValue) {
                throw MiniLangException.runtime(
                    "'" + var.name() + "' is a function, not a variable"
                );
            }
            return value;
        }
        // Binary operations
        if (node instanceof Ast.BinOp bin) {
            String op = bin.op();
            // Short-circuit Boolean operations
            if (op.equals("and")) {
                boolean left = requireBoolean(
                    evaluate(bin.left(), env, scope), "and"
                );
                if (!left) return false;
                return requireBoolean(
                    evaluate(bin.right(), env, scope), "and"
                );
            }
            if (op.equals("or")) {
                boolean left = requireBoolean(
                    evaluate(bin.left(), env, scope), "or"
                );
                if (left) return true;
                return requireBoolean(
                    evaluate(bin.right(), env, scope), "or"
                );
            }
            Object leftValue = evaluate(bin.left(), env, scope);
            Object rightValue = evaluate(bin.right(), env, scope);
            switch (op) {
                case "+":
                    return requireInt(leftValue, op) +
                           requireInt(rightValue, op);
                case "-":
                    return requireInt(leftValue, op) -
                           requireInt(rightValue, op);
                case "*":
                    return requireInt(leftValue, op) *
                           requireInt(rightValue, op);
                case "/": {
                    int left = requireInt(leftValue, op);
                    int right = requireInt(rightValue, op);
                    if (right == 0) {
                        throw MiniLangException.runtime("division by zero");
                    }
                    return left / right;
                }
                case "%": {
                    int left = requireInt(leftValue, op);
                    int right = requireInt(rightValue, op);
                    if (right == 0) {
                        throw MiniLangException.runtime("modulo by zero");
                    }
                    return left % right;
                }
                case "^": {
                    int base = requireInt(leftValue, op);
                    int exponent = requireInt(rightValue, op);
                    if (exponent < 0) {
                        throw MiniLangException.runtime(
                            "negative exponent"
                        );
                    }
                    int result = 1;
                    for (int i = 0; i < exponent; i++) {
                        result *= base;
                    }
                    return result;
                }
                case "<":
                    return requireInt(leftValue, op) <
                           requireInt(rightValue, op);
                case "==":
                    return requireInt(leftValue, op) ==
                           requireInt(rightValue, op);
                case "xor":
                    return requireBoolean(leftValue, op) ^
                           requireBoolean(rightValue, op);
                default:
                    throw MiniLangException.runtime(
                        "unknown operator '" + op + "'"
                    );
            }
        }
        // Boolean NOT
        if (node instanceof Ast.Not not) {
            return !requireBoolean(
                evaluate(not.expr(), env, scope), "not"
            );
        }
        // Unary minus
        if (node instanceof Ast.Neg neg) {
            return -requireInt(
                evaluate(neg.expr(), env, scope), "unary minus"
            );
        }
        // Let expression
        if (node instanceof Ast.Let let) {
            Object value = evaluate(let.value(), env, scope);
            Map<String, Object> newEnv = new HashMap<>(env);
            newEnv.put(let.name(), value);
            return evaluate(let.body(), newEnv, scope);
        }
        // If expression
        if (node instanceof Ast.If conditional) {
            boolean condition = requireBoolean(
                evaluate(conditional.cond(), env, scope), "if condition"
            );
            if (condition) {
                return evaluate(
                    conditional.thenBranch(), env, scope
                );
            }
            return evaluate(
                conditional.elseBranch(), env, scope
            );
        }
        // Function definition
        if (node instanceof Ast.FunDef fun) {
            Map<String, Object> closure = null;
            if ("static".equals(scope)) {
                // Capture the defining environment.
                closure = new HashMap<>(env);
            }
            FunctionValue function = new FunctionValue(
                fun.param(),
                fun.body(),
                closure
            );
            Map<String, Object> newEnv = new HashMap<>(env);
            newEnv.put(fun.name(), function);
            return evaluate(fun.rest(), newEnv, scope);
        }
        // Function application
        if (node instanceof Ast.Call call) {
            Object functionObject = env.get(call.name());
            if (!(functionObject instanceof FunctionValue function)) {
                throw MiniLangException.runtime(
                    "undefined function '" + call.name() + "'"
                );
            }
            // Evaluate argument in the caller's environment.
            Object argument = evaluate(call.arg(), env, scope);
            Map<String, Object> callEnv;
            if ("static".equals(scope)) {
                // Start with the function's defining environment.
                callEnv = new HashMap<>(function.closure());
            } else {
                // Start with the caller's current environment.
                callEnv = new HashMap<>(env);
            }
            // Bind the function parameter.
            callEnv.put(function.param(), argument);
            return evaluate(function.body(), callEnv, scope);
        }
        // Unsupported construct for this group variant.
        if (node instanceof Ast.Max) {
            throw MiniLangException.runtime(
                "max is not supported by this group variant"
            );
        }
        throw MiniLangException.runtime("unsupported expression");
    }
    private static int requireInt(Object value, String context) {
        if (!(value instanceof Integer)) {
            throw MiniLangException.runtime(
                context + " requires an integer"
            );
        }
        return (Integer) value;
    }
    private static boolean requireBoolean(
        Object value,
        String context
    ) {
        if (!(value instanceof Boolean)) {
            throw MiniLangException.runtime(
                context + " requires a Boolean"
            );
        }
        return (Boolean) value;
    }
    /** Print values as required: 7, true or false. */
    public static String formatValue(Object value) {
        return String.valueOf(value);
    }
}
 