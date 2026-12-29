# XOR is between or and and, and is left-associative.
# expect ast: (or true (xor false (and true false)))
# expect check: OK
# expect static: true
# expect dynamic: true
true or false xor true and false
