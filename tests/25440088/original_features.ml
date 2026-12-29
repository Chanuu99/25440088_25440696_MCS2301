# Core-language test: let, comparison, conditional, addition and subtraction.
# expect ast: (let x 5 (let y 10 (if (< x y) (+ x y) (- x y))))
# expect check: OK
# expect static: 15
# expect dynamic: 15
let x = 5 in
let y = 10 in
if x < y then x + y else x - y
