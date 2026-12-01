import java.util.*;

class Solution {
    
    int[] parent, size, owner;
    int bucketCnt = 0;

    int newBucket(int own, int sz) {
        parent[bucketCnt] = bucketCnt;
        size[bucketCnt] = sz;
        owner[bucketCnt] = own;
        return bucketCnt++;
    }

    int find(int x) {
        int r = x;
        while (parent[r] != r) r = parent[r];
        while (parent[x] != r) { int nx = parent[x]; parent[x] = r; x = nx; }
        return r;
    }

    public String[] solution(String s, String[] query) {
        
        int n = s.length(), q = query.length;
        int maxB = 26 * (q + 2);
        parent = new int[maxB]; size = new int[maxB]; owner = new int[maxB];

        // 알파벳별 위치 목록과, 각 위치의 (알파벳, 인덱스)
        int[] letterCnt = new int[26];
        for (int i = 0; i < n; i++) letterCnt[s.charAt(i) - 'a']++;
        int[][] P = new int[26][];
        for (int c = 0; c < 26; c++) P[c] = new int[letterCnt[c]];
        int[] idxIn = new int[n + 1], fill = new int[26];
        for (int i = 1; i <= n; i++) {
            int c = s.charAt(i - 1) - 'a';
            idxIn[i] = fill[c];
            P[c][fill[c]++] = i;
        }

        // 문자열별 알파벳 버킷 (루트 아닐 수도 있으니 사용 시 find)
        int maxStr = q + 2;
        int[] strBucket = new int[maxStr * 26];
        Arrays.fill(strBucket, -1);
        int strCnt = 1;                                   // 0번 문자열 = 초기 문자열

        // 알파벳별 덩어리: P 인덱스 시작 → 버킷
        TreeMap<Integer, Integer>[] runs = new TreeMap[26];
        for (int c = 0; c < 26; c++) {
            runs[c] = new TreeMap<>();
            if (letterCnt[c] > 0) {
                int b = newBucket(0, letterCnt[c]);
                strBucket[c] = b;
                runs[c].put(0, b);
            }
        }

        List<String> res = new ArrayList<>();
        for (String qs : query) {
            String[] tk = qs.split(" ");
            int type = Integer.parseInt(tk[0]);

            if (type == 1) {
                int x = Integer.parseInt(tk[1]), y = Integer.parseInt(tk[2]);
                res.add(stringOf(x, s, idxIn, runs) == stringOf(y, s, idxIn, runs) ? "YES" : "NO");

            } else if (type == 2) {
                int x = Integer.parseInt(tk[1]);
                int src = stringOf(x, s, idxIn, runs);
                int dst = strCnt++;
                boolean[] seen = new boolean[26];
                for (char ch : tk[2].toCharArray()) {
                    int c = ch - 'a';
                    if (seen[c]) continue;
                    seen[c] = true;
                    int b = strBucket[src * 26 + c];
                    if (b == -1) continue;
                    b = find(b);
                    owner[b] = dst;
                    strBucket[dst * 26 + c] = b;
                    strBucket[src * 26 + c] = -1;
                }

            } else if (type == 3) {
                int x = Integer.parseInt(tk[1]), y = Integer.parseInt(tk[2]);
                int dst = strCnt++;
                boolean[] seen = new boolean[26];
                for (char ch : tk[3].toCharArray()) {
                    int c = ch - 'a';
                    if (seen[c]) continue;
                    seen[c] = true;
                    int l = lowerBound(P[c], x), r = lowerBound(P[c], y + 1) - 1;
                    if (l > r) continue;
                    int nb = newBucket(dst, r - l + 1);
                    assign(runs[c], l, r, nb, letterCnt[c]);
                    strBucket[dst * 26 + c] = nb;
                }

            } else if (type == 4) {
                int x = Integer.parseInt(tk[1]), y = Integer.parseInt(tk[2]);
                int A = stringOf(x, s, idxIn, runs), B = stringOf(y, s, idxIn, runs);
                if (A == B) continue;
                int keep = Math.min(A, B), gone = Math.max(A, B);
                for (int c = 0; c < 26; c++) {
                    int bg = strBucket[gone * 26 + c];
                    if (bg == -1) continue;
                    bg = find(bg);
                    int bk = strBucket[keep * 26 + c];
                    if (bk == -1) {
                        owner[bg] = keep;
                        strBucket[keep * 26 + c] = bg;
                    } else {
                        bk = find(bk);
                        if (size[bk] < size[bg]) { int t = bk; bk = bg; bg = t; }
                        parent[bg] = bk;
                        size[bk] += size[bg];
                        owner[bk] = keep;
                        strBucket[keep * 26 + c] = bk;
                    }
                    strBucket[gone * 26 + c] = -1;
                }

            } else {                                      // type 5
                for (int st = 0; st < strCnt; st++) {
                    StringBuilder sb = new StringBuilder();
                    for (int c = 0; c < 26; c++) {
                        int b = strBucket[st * 26 + c];
                        if (b == -1) continue;
                        int sz = size[find(b)];
                        if (sz == 0) continue;
                        if (sb.length() > 0) sb.append(' ');
                        sb.append((char) ('a' + c)).append(' ').append(sz);
                    }
                    if (sb.length() > 0) res.add(sb.toString());
                }
            }
        }
        return res.toArray(new String[0]);
    }

    // 문자 번호 x가 속한 문자열 번호
    int stringOf(int x, String s, int[] idxIn, TreeMap<Integer, Integer>[] runs) {
        int c = s.charAt(x - 1) - 'a';
        int b = runs[c].floorEntry(idxIn[x]).getValue();
        return owner[find(b)];
    }

    /* runs의 P 인덱스 [l, r]를 버킷 nb로 덮어쓰기 (원래 버킷 크기 차감) */
    void assign(TreeMap<Integer, Integer> map, int l, int r, int nb, int total) {
        
        split(map, l);
        if (r + 1 < total) split(map, r + 1);
        Integer k = map.ceilingKey(l);
        while (k != null && k <= r) {
            Integer nk = map.higherKey(k);
            int end = (nk == null) ? total - 1 : nk - 1;   // 이 덩어리는 [k, end]
            int b = find(map.get(k));
            size[b] -= (end - k + 1);
            map.remove(k);
            k = nk;
        }
        map.put(l, nb);
    }

    /* pos에서 덩어리를 나눔 */
    void split(TreeMap<Integer, Integer> map, int pos) {
        
        Map.Entry<Integer, Integer> e = map.floorEntry(pos);
        if (e.getKey() == pos) return;
        map.put(pos, e.getValue());
    }

    int lowerBound(int[] arr, int v) {
        int lo = 0, hi = arr.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (arr[mid] < v) lo = mid + 1; else hi = mid;
        }
        
        return lo;
    }
}