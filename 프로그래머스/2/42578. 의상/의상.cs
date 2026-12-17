using System;
using System.Collections.Generic;

public class Solution {
    public int solution(string[,] clothes) {
        var cnt = new Dictionary<string, int>();
        for (int i = 0; i < clothes.GetLength(0); i++) {
            string kind = clothes[i, 1];                 // [의상의 이름, 의상의 종류]
            cnt[kind] = cnt.TryGetValue(kind, out int k) ? k + 1 : 1;
        }

        int answer = 1;
        foreach (int k in cnt.Values) answer *= (k + 1);
        return answer - 1;
    }
}