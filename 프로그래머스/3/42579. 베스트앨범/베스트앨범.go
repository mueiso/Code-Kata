import "sort"

func solution(genres []string, plays []int) []int {
    total := make(map[string]int)     // 장르별 총 재생 수
    songs := make(map[string][]int)   // 장르별 고유 번호 목록
    for i, g := range genres {
        total[g] += plays[i]
        songs[g] = append(songs[g], i)
    }

    // 1. 총 재생 수가 많은 장르부터
    order := make([]string, 0, len(total))
    for g := range total {
        order = append(order, g)
    }
    sort.Slice(order, func(a, b int) bool { return total[order[a]] > total[order[b]] })

    answer := []int{}
    for _, g := range order {
        list := songs[g]
        // 2. 재생 수 내림차순, 3. 같으면 고유 번호 오름차순
        sort.Slice(list, func(a, b int) bool {
            if plays[list[a]] != plays[list[b]] {
                return plays[list[a]] > plays[list[b]]
            }
            return list[a] < list[b]
        })
        if len(list) > 2 {
            list = list[:2]
        }
        answer = append(answer, list...)
    }
    return answer
}