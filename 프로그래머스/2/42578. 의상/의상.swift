import Foundation

func solution(_ clothes:[[String]]) -> Int {
    var cnt = [String: Int]()
    for c in clothes {
        cnt[c[1], default: 0] += 1          // c[1]: 의상의 종류
    }
    return cnt.values.reduce(1) { $0 * ($1 + 1) } - 1
}