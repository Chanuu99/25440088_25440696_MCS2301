# expect ast: (let x 2 (fun f n (* n x) (let x 7 (call f 3))))
# expect check: OK
# expect static: 6
# expect dynamic: 21
let x = 2 in
let fun f(n) = n * x in
let x = 7 in
f(3)
 