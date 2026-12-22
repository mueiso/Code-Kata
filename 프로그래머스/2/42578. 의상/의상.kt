class Solution {
    fun solution(clothes: Array<Array<String>>): Int {
        val cnt = clothes.groupingBy { it[1] }.eachCount()   // 종류별 의상 개수
        return cnt.values.fold(1) { acc, k -> acc * (k + 1) } - 1
    }
}