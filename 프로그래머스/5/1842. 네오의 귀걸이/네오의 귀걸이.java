import java.util.*;

class Solution {
    
    static final long MOD = 1_000_000_007L;

    // 그룹별 Fenwick (모든 그룹을 한 배열에 이어 붙임, 각 그룹 1-indexed)
    long[] bit;
    int[] gStart, gSize;

    // pos: 0-indexed
    void add(int g, int pos, long v) {
        int base = gStart[g], sz = gSize[g];
        for (int i = pos + 1; i <= sz; i += i & -i) bit[base + i] = (bit[base + i] + v) % MOD;
    }
    // 앞 cnt개 합
    long sum(int g, int cnt) {
        
        int base = gStart[g];
        long r = 0;
        for (int i = cnt; i > 0; i -= i & -i) r += bit[base + i];
        
        return r % MOD;
    }
    // [l, r) 에 v 더하기 (차분 Fenwick)
    void rangeAdd(int g, int l, int r, long v) {
        if (l >= r) return;
        add(g, l, v);
        if (r < gSize[g]) add(g, r, (MOD - v) % MOD);
    }

    // 정렬 배열에서 v보다 작은 원소 개수
    static int lower(long[] a, int from, int to, long v) {
        
        int lo = from, hi = to;
        while (lo < hi) { int mid = (lo + hi) >>> 1; if (a[mid] < v) lo = mid + 1; else hi = mid; }
        
        return lo - from;
    }
    // v 이하 원소 개수
    static int upper(long[] a, int from, int to, long v) {
        
        int lo = from, hi = to;
        while (lo < hi) { int mid = (lo + hi) >>> 1; if (a[mid] <= v) lo = mid + 1; else hi = mid; }
        
        return lo - from;
    }

    public int[] solution(int n, int[][] point, int[][] query) {
        
        long[] x = new long[n], y = new long[n], k = new long[n], u = new long[n];
        for (int i = 0; i < n; i++) {
            x[i] = point[i][0]; y[i] = point[i][1]; k[i] = point[i][2];
            u[i] = x[i] - y[i];
        }
        int S = 0, E = 0;
        for (int i = 0; i < n; i++) {
            if (x[i] < x[S]) S = i;
            if (x[i] > x[E]) E = i;
        }

        // x 오름차순 순서
        Integer[] ordObj = new Integer[n];
        for (int i = 0; i < n; i++) ordObj[i] = i;
        Arrays.sort(ordObj, (a, b) -> Long.compare(x[a], x[b]));
        int[] ord = new int[n];
        for (int i = 0; i < n; i++) ord[i] = ordObj[i];

        // u 값으로 그룹 나누기, 그룹 내부는 x 오름차순
        HashMap<Long, Integer> gid = new HashMap<>();
        int[] grp = new int[n];
        int G = 0;
        for (int i : ord) {
            Integer g = gid.get(u[i]);
            if (g == null) { g = G++; gid.put(u[i], g); }
            grp[i] = g;
        }
        gSize = new int[G];
        int[] pos = new int[n];
        for (int i : ord) pos[i] = gSize[grp[i]]++;
        gStart = new int[G];
        int tot = 0;
        for (int g = 0; g < G; g++) { gStart[g] = tot; tot += gSize[g] + 1; }
        long[] gx = new long[n];                  // 그룹별로 이어 붙인 x (정렬됨)
        int[] xStart = new int[G];
        { int acc = 0; for (int g = 0; g < G; g++) { xStart[g] = acc; acc += gSize[g]; } }
        for (int i = 0; i < n; i++) gx[xStart[grp[i]] + pos[i]] = x[i];

        // 1) 앞쪽 DP f: S에서 i까지 오는 경우의 수
        bit = new long[tot + 1];
        long[] f = new long[n];
        for (int j : ord) {
            if (j == S) f[j] = 1;
            else f[j] = rangeSumF(u[j] - k[j], x[j] - k[j], x[j], gid, gx, xStart);
            add(grp[j], pos[j], f[j]);
        }

        // 2) 뒤쪽 DP g: i에서 E까지 가는 경우의 수
        bit = new long[tot + 1];
        long[] gg = new long[n];
        for (int t = n - 1; t >= 0; t--) {
            int j = ord[t];
            if (j == E) gg[j] = 1;
            else gg[j] = sum(grp[j], pos[j] + 1);
            if (k[j] > 0 && gg[j] != 0) {
                Integer c = gid.get(u[j] - k[j]);
                if (c != null) {
                    int from = xStart[c], to = from + gSize[c];
                    int l = upper(gx, from, to, x[j] - k[j]);   // x > x_j - k_j
                    int r = lower(gx, from, to, x[j]);           // x < x_j
                    rangeAdd(c, l, r, gg[j]);
                }
            }
        }
        long total = f[E];

        // 3) 점 추가용: w = u - k 로 그룹, 구간 (x - k, x)에 g를 둠
        HashMap<Long, Integer> wid = new HashMap<>();
        List<Integer> withK = new ArrayList<>();
        for (int i = 0; i < n; i++) if (k[i] > 0) withK.add(i);
        int W = 0;
        int[] wg = new int[n];
        for (int i : withK) {
            Integer g = wid.get(u[i] - k[i]);
            if (g == null) { g = W++; wid.put(u[i] - k[i], g); }
            wg[i] = g;
        }
        int[] wCnt = new int[W + 1];
        for (int i : withK) wCnt[wg[i] + 1]++;
        for (int g = 0; g < W; g++) wCnt[g + 1] += wCnt[g];
        int M = withK.size();
        long[][] As = new long[M][], Bs = new long[M][];
        int[] fillA = Arrays.copyOf(wCnt, W);
        for (int i : withK) {
            int p = fillA[wg[i]]++;
            As[p] = new long[]{x[i] - k[i], gg[i]};
            Bs[p] = new long[]{x[i], gg[i]};
        }
        long[] aKey = new long[M], aPre = new long[M + W], bKey = new long[M], bPre = new long[M + W];
        for (int g = 0; g < W; g++) {
            int s = wCnt[g], e = wCnt[g + 1];
            Arrays.sort(As, s, e, (p, q) -> Long.compare(p[0], q[0]));
            Arrays.sort(Bs, s, e, (p, q) -> Long.compare(p[0], q[0]));
            int ps = s + g;                        // 접두합 배열 시작 (길이 e-s+1)
            aPre[ps] = 0; bPre[ps] = 0;
            for (int t = s; t < e; t++) {
                aKey[t] = As[t][0]; bKey[t] = Bs[t][0];
                aPre[ps + (t - s) + 1] = (aPre[ps + (t - s)] + As[t][1]) % MOD;
                bPre[ps + (t - s) + 1] = (bPre[ps + (t - s)] + Bs[t][1]) % MOD;
            }
        }

        HashMap<Long, Integer> byX = new HashMap<>();
        for (int i = 0; i < n; i++) byX.put(x[i], i);

        // f 접두합 조회용 (그룹별 정적 접두합)
        long[] fPre = new long[n + G];
        for (int g = 0; g < G; g++) fPre[xStart[g] + g] = 0;
        long[] fByPos = new long[n];
        for (int i = 0; i < n; i++) fByPos[xStart[grp[i]] + pos[i]] = f[i];
        for (int g = 0; g < G; g++) {
            int ps = xStart[g] + g;
            for (int t = 0; t < gSize[g]; t++) fPre[ps + t + 1] = (fPre[ps + t] + fByPos[xStart[g] + t]) % MOD;
        }

        int[] answer = new int[query.length + 1];
        answer[0] = (int) total;
        for (int qi = 0; qi < query.length; qi++) {
            int[] q = query[qi];
            long res;
            if (q[0] == 1) {
                int p = byX.get((long) q[1]);
                if (p == S || p == E) res = 0;
                else res = ((total - f[p] * gg[p]) % MOD + MOD) % MOD;
            } else {
                long qx = q[1], qy = q[2], qk = q[3], qu = qx - qy;
                // 들어오는 쪽: 그룹 qu - qk, x ∈ (qx - qk, qx)
                long in = 0;
                if (qk > 0) {
                    Integer c = gid.get(qu - qk);
                    if (c != null) {
                        int from = xStart[c], to = from + gSize[c], ps = from + c;
                        int l = upper(gx, from, to, qx - qk), r = lower(gx, from, to, qx);
                        if (l < r) in = (fPre[ps + r] - fPre[ps + l] + MOD) % MOD;
                    }
                }
                // 나가는 쪽: w = qu 인 j 중 x_j - k_j < qx < x_j
                long out = 0;
                Integer c = wid.get(qu);
                if (c != null && in != 0) {
                    int s = wCnt[c], e = wCnt[c + 1], ps = s + c;
                    int ca = lower(aKey, s, e, qx);       // a < qx
                    int cb = lower(bKey, s, e, qx);       // b < qx
                    out = (aPre[ps + ca] - bPre[ps + cb] + MOD) % MOD;
                }
                res = (total + in * out) % MOD;
            }
            answer[qi + 1] = (int) res;
        }
        
        return answer;
    }

    long rangeSumF(long key, long lo, long hi, HashMap<Long, Integer> gid, long[] gx, int[] xStart) {
        
        if (hi - lo <= 0) return 0;                 // k <= 0
        Integer c = gid.get(key);
        if (c == null) return 0;
        int from = xStart[c], to = from + gSize[c];
        int l = upper(gx, from, to, lo), r = lower(gx, from, to, hi);
        if (l >= r) return 0;
        
        return (sum(c, r) - sum(c, l) + MOD) % MOD;
    }
}