def solution(clothes)
    cnt = Hash.new(0)
    clothes.each { |_, kind| cnt[kind] += 1 }        # 종류별 의상 개수
    cnt.values.reduce(1) { |acc, k| acc * (k + 1) } - 1
end