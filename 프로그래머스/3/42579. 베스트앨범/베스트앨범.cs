using System;
using System.Linq;

public class Solution {
    public int[] solution(string[] genres, int[] plays) {
        return Enumerable.Range(0, genres.Length)
            .GroupBy(i => genres[i])                         // 장르별로 묶기
            .OrderByDescending(g => g.Sum(i => plays[i]))    // 1. 총 재생 수가 많은 장르부터
            .SelectMany(g => g
                .OrderByDescending(i => plays[i])            // 2. 재생 수 내림차순
                .ThenBy(i => i)                              // 3. 같으면 고유 번호 오름차순
                .Take(2))                                    // 장르마다 최대 2곡
            .ToArray();
    }
}