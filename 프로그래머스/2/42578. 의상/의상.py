from collections import Counter
from math import prod

def solution(clothes):
    cnt = Counter(kind for _, kind in clothes)   # 종류별 의상 개수
    return prod(k + 1 for k in cnt.values()) - 1