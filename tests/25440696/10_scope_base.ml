# expect ast: (let base 2 (fun calc n (* n base) (let base 9 (call calc 3))))
# expect check: OK
# expect static: 6
# expect dynamic: 27

let base = 2 in
let fun calc(n) = n * base in
let base = 9 in
calc(3)