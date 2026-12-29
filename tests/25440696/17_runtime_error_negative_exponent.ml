# A negative exponent is a run-time error in both scoping modes.
# expect ast: (^ 2 (- 0 1))
# expect check: OK
# expect static: RUNTIME ERROR: negative exponent
# expect dynamic: RUNTIME ERROR: negative exponent
2 ^ (0 - 1)
