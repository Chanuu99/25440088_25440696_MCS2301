# Division by zero is a run-time error in both scoping modes.
# expect ast: (/ 7 0)
# expect check: OK
# expect static: RUNTIME ERROR: division by zero
# expect dynamic: RUNTIME ERROR: division by zero
7 / 0
