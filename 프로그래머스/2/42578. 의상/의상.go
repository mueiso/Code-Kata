func solution(clothes [][]string) int {
    cnt := make(map[string]int)
    for _, c := range clothes {
        cnt[c[1]]++                 // c[1]: 의상의 종류
    }

    answer := 1
    for _, k := range cnt {
        answer *= k + 1
    }
    return answer - 1
}