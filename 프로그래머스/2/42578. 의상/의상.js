function solution(clothes) {
    const cnt = new Map();
    for (const [, kind] of clothes) {                // [의상의 이름, 의상의 종류]
        cnt.set(kind, (cnt.get(kind) || 0) + 1);
    }

    let answer = 1;
    for (const k of cnt.values()) answer *= k + 1;
    return answer - 1;
}