function solution(genres, plays) {
    const total = new Map();   // 장르별 총 재생 수
    const songs = new Map();   // 장르별 고유 번호 목록
    genres.forEach((g, i) => {
        total.set(g, (total.get(g) || 0) + plays[i]);
        if (!songs.has(g)) songs.set(g, []);
        songs.get(g).push(i);
    });

    return [...total.keys()]
        .sort((a, b) => total.get(b) - total.get(a))        // 1. 총 재생 수가 많은 장르부터
        .flatMap(g => songs.get(g)
            .sort((a, b) => plays[b] - plays[a] || a - b)   // 2. 재생 수 내림차순, 3. 같으면 번호 오름차순
            .slice(0, 2));                                  // 장르마다 최대 2곡
}