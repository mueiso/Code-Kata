from collections import Counter

def solution(participant, completion):
    left = Counter(participant) - Counter(completion)
    return next(iter(left))