import java.util.*;

class Solution {
    static final long BIG = 4_000_000_000L;
    long[] xs; int K;
    int[] cnt; long[] cl, cs;
    long J0;

    public long solution(int n, int m, int[][] tests) {
        long total = 0;
        for (int p = 0; p <= 1; p++) total += solveParity(n, m, tests, p);
        return total;
    }

    long rs(long a, long b) { return (a + b) * (b - a + 1) / 2; }   // a..b 정수 합

    long solveParity(long n, long m, int[][] tests, int p) {
        long ilo = -BIG, ihi = BIG, jlo = -BIG, jhi = BIG;
        List<long[]> sq = new ArrayList<>();
        for (int[] t : tests) {
            long ux = t[0] + t[1], vx = t[0] - t[1], d = t[2];
            long a1 = Math.floorDiv(ux - d - p + 1, 2), a2 = Math.floorDiv(ux + d - p, 2);
            long b1 = Math.floorDiv(vx - d - p + 1, 2), b2 = Math.floorDiv(vx + d - p, 2);
            if (t[3] == 1) {
                ilo = Math.max(ilo, a1); ihi = Math.min(ihi, a2);
                jlo = Math.max(jlo, b1); jhi = Math.min(jhi, b2);
            } else if (a1 <= a2 && b1 <= b2) {
                sq.add(new long[]{a1, a2, b1, b2});
            }
        }
        long I0 = Math.max(0, ilo), I1 = Math.min(Math.floorDiv(n + m - p, 2), ihi);
        if (I0 > I1) return 0;

        // j 좌표 압축
        J0 = -(m + 2);
        long J1 = n + 2;
        long[] tmp = new long[2 * sq.size() + 2];
        int tc = 0;
        tmp[tc++] = J0; tmp[tc++] = J1 + 1;
        for (long[] s : sq) {
            tmp[tc++] = Math.max(J0, Math.min(J1 + 1, s[2]));
            tmp[tc++] = Math.max(J0, Math.min(J1 + 1, s[3] + 1));
        }
        Arrays.sort(tmp, 0, tc);
        int u = 0;
        for (int i = 0; i < tc; i++) if (u == 0 || tmp[i] != tmp[u - 1]) tmp[u++] = tmp[i];
        xs = Arrays.copyOf(tmp, u);
        K = xs.length - 1;
        cnt = new int[4 * K]; cl = new long[4 * K]; cs = new long[4 * K];

        // lo / hi 후보 일차식 {기울기, 상수}
        long[][] loT = {{0, jlo}, {-1, -p}, {1, -m}};
        long[][] hiT = {{0, jhi}, {1, 0}, {-1, n - p}};

        TreeSet<Long> pts = new TreeSet<>();
        pts.add(I0); pts.add(I1 + 1);
        for (long[][] T : new long[][][]{loT, hiT}) {
            for (int a = 0; a < 3; a++) for (int b = a + 1; b < 3; b++) {
                long da = T[a][0] - T[b][0];
                if (da == 0) continue;
                long v = Math.floorDiv(T[b][1] - T[a][1], da);
                for (long c = v - 1; c <= v + 1; c++) if (c > I0 && c <= I1) pts.add(c);
            }
        }

        // 이벤트: 시작 a1, 끝 a2+1
        int S = sq.size();
        long[][] add = sq.toArray(new long[0][]);
        long[][] rem = sq.toArray(new long[0][]);
        Arrays.sort(add, (x, y) -> Long.compare(x[0], y[0]));
        Arrays.sort(rem, (x, y) -> Long.compare(x[1], y[1]));
        for (long[] s : sq) if (s[0] > I0 && s[0] <= I1) pts.add(s[0]);
        for (long[] s : sq) if (s[1] + 1 > I0 && s[1] + 1 <= I1) pts.add(s[1] + 1);

        int pa = 0, pr = 0;
        long result = 0;
        Long[] P = pts.toArray(new Long[0]);
        for (int k = 0; k + 1 < P.length; k++) {
            long s = P[k], t = P[k + 1] - 1;
            // s 이하에서 시작하는 사각형 추가, s 이하에서 끝나는(a2+1 ≤ s) 사각형 제거
            while (pa < S && add[pa][0] <= s) { upd(1, 0, K - 1, add[pa][2], add[pa][3], 1); pa++; }
            while (pr < S && rem[pr][1] + 1 <= s) { upd(1, 0, K - 1, rem[pr][2], rem[pr][3], -1); pr++; }
            if (s > t) continue;

            long[] A = pick(loT, s, t, true), C = pick(hiT, s, t, false);
            long a = A[0], b = A[1], c = C[0], e = C[1];
            long s2 = s, t2 = t;
            long da = a - c;
            if (da == 0) { if (b > e) continue; }
            else if (da > 0) t2 = Math.min(t2, Math.floorDiv(e - b, da));
            else s2 = Math.max(s2, -Math.floorDiv(-(e - b), da) );
            if (s2 > t2) continue;
            result += sumOver(c, e, s2, t2) - sumOver(a, b - 1, s2, t2);
        }
        return result;
    }

    // [s, t] 양 끝에서 모두 max(또는 min)를 이루는 항
    long[] pick(long[][] T, long s, long t, boolean isMax) {
        long vs = isMax ? Long.MIN_VALUE : Long.MAX_VALUE, vt = vs;
        for (long[] x : T) {
            long a = x[0] * s + x[1], b = x[0] * t + x[1];
            if (isMax) { vs = Math.max(vs, a); vt = Math.max(vt, b); }
            else { vs = Math.min(vs, a); vt = Math.min(vt, b); }
        }
        for (long[] x : T) if (x[0] * s + x[1] == vs && x[0] * t + x[1] == vt) return x;
        return T[0];
    }

    // Σ_{i=s..t} U(sl*i + c)
    long sumOver(long sl, long c, long s, long t) {
        if (sl == 0) return (t - s + 1) * U(c);
        if (sl == 1) return sumU(s + c, t + c);
        return sumU(-t + c, -s + c);
    }

    // 안 덮인 j 중 J0 ~ x 범위의 개수
    long U(long x) {
        if (x < J0) return 0;
        qLen = 0; qSum = 0;
        query(1, 0, K - 1, J0, x);
        return (x - J0 + 1) - qLen;
    }

    long sumU(long x1, long x2) {
        if (x2 < x1) return 0;
        long u0 = U(x1 - 1);
        qLen = 0; qSum = 0;
        query(1, 0, K - 1, x1, x2);
        long uc = (x2 - x1 + 1) - qLen;
        long us = rs(x1, x2) - qSum;
        return (x2 - x1 + 1) * u0 + (x2 + 1) * uc - us;
    }

    void pull(int nd, int l, int r) {
        if (cnt[nd] > 0) { cl[nd] = xs[r + 1] - xs[l]; cs[nd] = rs(xs[l], xs[r + 1] - 1); }
        else if (l == r) { cl[nd] = 0; cs[nd] = 0; }
        else { cl[nd] = cl[2 * nd] + cl[2 * nd + 1]; cs[nd] = cs[2 * nd] + cs[2 * nd + 1]; }
    }

    void upd(int nd, int l, int r, long a, long b, int v) {
        if (b < xs[l] || a > xs[r + 1] - 1) return;
        if (a <= xs[l] && xs[r + 1] - 1 <= b) { cnt[nd] += v; pull(nd, l, r); return; }
        int mid = (l + r) / 2;
        upd(2 * nd, l, mid, a, b, v);
        upd(2 * nd + 1, mid + 1, r, a, b, v);
        pull(nd, l, r);
    }

    long qLen, qSum;

    void query(int nd, int l, int r, long a, long b) {
        long lo = Math.max(a, xs[l]), hi = Math.min(b, xs[r + 1] - 1);
        if (lo > hi) return;
        if (cnt[nd] > 0) { qLen += hi - lo + 1; qSum += rs(lo, hi); return; }
        if (a <= xs[l] && xs[r + 1] - 1 <= b) { qLen += cl[nd]; qSum += cs[nd]; return; }
        if (l == r) return;
        int mid = (l + r) / 2;
        query(2 * nd, l, mid, a, b);
        query(2 * nd + 1, mid + 1, r, a, b);
    }
}