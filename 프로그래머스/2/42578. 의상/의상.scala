object Solution {
    def solution(clothes: Vector[Vector[String]]): Int = {
        clothes.groupBy(_(1))              // 종류별로 묶기
               .values
               .map(_.size + 1)            // 종류마다 (개수 + 1)
               .product - 1
    }
}