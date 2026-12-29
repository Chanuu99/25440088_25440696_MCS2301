# expect ast: (fun inc n (+ n 1) (call inc true))
# expect check: TYPE ERROR

let fun inc(n) = n + 1 in inc(true)