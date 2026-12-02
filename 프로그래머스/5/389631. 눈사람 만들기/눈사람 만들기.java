import java.util.*;

class Solution {
    
    static final long INF = Long.MAX_VALUE / 4;
    int n, m;
    char[][] g;
    int[] dr = {1, -1, 0, 0}, dc = {0, 0, 1, -1};

    boolean ok(int r, int c) { return r >= 0 && r < n && c >= 0 && c < m && g[r][c] != '#'; }

    int degree(int v) {
        int r = v / m, c = v % m, d = 0;
        for (int k = 0; k < 4; k++) if (ok(r + dr[k], c + dc[k])) d++;
        
        return d;
    }

    // src에서 avoid를 거치지 않고 갈 수 있는 칸 표시, 개수 반환 (dist가 null이 아니면 거리 기록)
    int bfs(int src, int avoid, boolean[] mark, int[] dist) {
        int[] q = new int[n * m];
        int h = 0, t = 0;
        q[t++] = src; mark[src] = true;
        if (dist != null) dist[src] = 0;
        while (h < t) {
            int v = q[h++], r = v / m, c = v % m;
            for (int k = 0; k < 4; k++) {
                int nr = r + dr[k], nc = c + dc[k];
                if (!ok(nr, nc)) continue;
                int u = nr * m + nc;
                if (u == avoid || mark[u]) continue;
                mark[u] = true;
                if (dist != null) dist[u] = dist[v] + 1;
                q[t++] = u;
            }
        }
        
        return t;
    }

    // {alpha, beta}: b를 지나지 않고 a가 가질 수 있는 최대 크기 alpha,
    // a가 b를 추월하려면 b가 가져야 하는 최소 크기 beta
    long[] gate(int a, int b, int N) {
        boolean[] inR = new boolean[n * m];
        int alpha = bfs(a, b, inR, null);
        // b가 단절점이 아님
        if (alpha == N - 1) return new long[]{alpha, INF};

        int br = b / m, bc = b % m, cntIn = 0;
        for (int k = 0; k < 4; k++) {
            int nr = br + dr[k], nc = bc + dc[k];
            if (ok(nr, nc) && inR[nr * m + nc]) cntIn++;
        }
        if (cntIn >= 2) return new long[]{alpha, 1};
        for (int v = 0; v < n * m; v++)
            // a 쪽에서 비켜설 수 있음
            if (inR[v] && degree(v) > 2) return new long[]{alpha, 1};

        // b 쪽 일자 통로를 따라가며 갈림길 찾기
        int prev = -1, cur = b, dist = 0;
        while (true) {
            int cr = cur / m, cc = cur % m, fwCnt = 0, fw = -1;
            for (int k = 0; k < 4; k++) {
                int nr = cr + dr[k], nc = cc + dc[k];
                if (!ok(nr, nc)) continue;
                int u = nr * m + nc;
                if (inR[u] || u == prev || u == b) continue;
                fwCnt++; fw = u;
            }
            if (fwCnt >= 2) return new long[]{alpha, dist + 2};
            if (fwCnt == 0) return new long[]{alpha, INF};
            prev = cur; cur = fw; dist++;
        }
    }

    public long solution(String[] grid) {
        
        n = grid.length; m = grid[0].length();
        g = new char[n][];
        for (int i = 0; i < n; i++) g[i] = grid[i].toCharArray();

        int a = -1, b = -1;
        for (int i = 0; i < n; i++)
            for (int j = 0; j < m; j++)
                if (g[i][j] == 'o') { if (a == -1) a = i * m + j; else b = i * m + j; }

        int[] dist = new int[n * m];
        // 같은 영역의 칸 수
        int N = bfs(a, -1, new boolean[n * m], dist);
        // 최단 경로 칸 수
        long Tmin = dist[b] + 1;

        long[] ga = gate(a, b, N), gb = gate(b, a, N);
        long aA = ga[0], bB = ga[1], aB = gb[0], bA = gb[1];

        long answer = 0;
        for (long h = 1; h <= N / 2; h++) {
            // B가 머리(크기 h)일 때 A(몸통)의 크기 구간
            long l1 = Math.max(1, Tmin - h), h1 = N - h;
            if (h < bB) h1 = Math.min(h1, aA);
            if (h > aB) l1 = Math.max(l1, bA);
            // A가 머리(크기 h)일 때 B(몸통)의 크기 구간
            long l2 = Math.max(1, Tmin - h), h2 = N - h;
            if (h < bA) h2 = Math.min(h2, aB);
            if (h > aA) l2 = Math.max(l2, bB);

            // 몸통 ≥ 머리
            l1 = Math.max(l1, h); l2 = Math.max(l2, h);
            boolean v1 = l1 <= h1, v2 = l2 <= h2;
            if (v1 && v2) {
                long overlap = Math.max(0, Math.min(h1, h2) - Math.max(l1, l2) + 1);
                answer += (h1 - l1 + 1) + (h2 - l2 + 1) - overlap;
            } else if (v1) answer += h1 - l1 + 1;
            else if (v2) answer += h2 - l2 + 1;
        }
        
        return answer;
    }
}