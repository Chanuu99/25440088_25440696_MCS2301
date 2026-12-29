# expect ast: (let x 5 (let y 10 (if (< x y) (+ x y) (- x y))))
let x = 5 in
let y = 10 in
if x < y then x + y else x - y