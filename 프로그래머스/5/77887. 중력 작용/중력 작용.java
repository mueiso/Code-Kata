import java.util.*;

class Solution {
    
    // 암시적 트립 (배열 기반)
    int[] L, R, sz, pri;
    long[] val, sum;
    Random rnd = new Random(12345);

    int newNode(int id, long v) {
        L[id] = R[id] = 0; sz[id] = 1; pri[id] = rnd.nextInt(); val[id] = v; sum[id] = v;
        return id;
    }
    void pull(int t) {
        sz[t] = 1 + sz[L[t]] + sz[R[t]];
        sum[t] = val[t] + sum[L[t]] + sum[R[t]];
    }
    int merge(int a, int b) {
        if (a == 0) return b;
        if (b == 0) return a;
        if (pri[a] > pri[b]) { R[a] = merge(R[a], b); pull(a); return a; }
        else { L[b] = merge(a, L[b]); pull(b); return b; }
    }
    // 앞 k개 / 나머지로 분리
    int sa, sb;
    void split(int t, int k) {
        if (t == 0) { sa = sb = 0; return; }
        if (sz[L[t]] >= k) {
            split(L[t], k);
            L[t] = sb; pull(t); sb = t;
        } else {
            split(R[t], k - sz[L[t]] - 1);
            R[t] = sa; pull(t); sa = t;
        }
    }

    public long[] solution(int[] values, int[][] edges, int[][] queries) {
        
        int n = values.length;
        List<Integer>[] adj = new ArrayList[n + 1];
        for (int i = 0; i <= n; i++) adj[i] = new ArrayList<>();
        for (int[] e : edges) { adj[e[0]].add(e[1]); adj[e[1]].add(e[0]); }

        // 부모, BFS 순서, 서브트리 크기, heavy 자식
        int[] par = new int[n + 1], order = new int[n], size = new int[n + 1], heavy = new int[n + 1];
        boolean[] seen = new boolean[n + 1];
        int h = 0, t = 0;
        order[t++] = 1; seen[1] = true;
        while (h < t) {
            int v = order[h++];
            for (int c : adj[v]) if (!seen[c]) { seen[c] = true; par[c] = v; order[t++] = c; }
        }
        for (int i = n - 1; i >= 0; i--) {
            int v = order[i];
            size[v] += 1;
            if (v != 1) {
                size[par[v]] += size[v];
                if (heavy[par[v]] == 0 || size[v] > size[heavy[par[v]]]) heavy[par[v]] = v;
            }
        }

        // heavy 자식을 먼저 방문하는 DFS 순서: 서브트리와 heavy 체인이 모두 연속 구간
        int[] pos = new int[n + 1], head = new int[n + 1];
        int[] stack = new int[n];
        int sp = 0, cur = 0;
        stack[sp++] = 1; head[1] = 1;
        while (sp > 0) {
            int v = stack[--sp];
            pos[v] = cur++;
            for (int c : adj[v]) {
                if (c == par[v] || c == heavy[v]) continue;
                head[c] = c;
                stack[sp++] = c;
            }
            if (heavy[v] != 0) { head[heavy[v]] = head[v]; stack[sp++] = heavy[v]; }
        }

        // 위치 순서대로 트립 생성
        L = new int[n + 1]; R = new int[n + 1]; sz = new int[n + 1]; pri = new int[n + 1];
        val = new long[n + 1]; sum = new long[n + 1];
        long[] byPos = new long[n];
        for (int v = 1; v <= n; v++) byPos[pos[v]] = values[v - 1];
        int root = 0;
        for (int i = 0; i < n; i++) root = merge(root, newNode(i + 1, byPos[i]));

        List<Long> res = new ArrayList<>();
        int[] segL = new int[n], segR = new int[n];
        for (int[] q : queries) {
            int u = q[0];
            if (q[1] == -1) {
                split(root, pos[u]);
                int a = sa, rest = sb;
                split(rest, size[u]);
                res.add(sum[sa]);
                root = merge(a, merge(sa, sb));
            } else {
                // 루트→u 경로를 heavy 체인 구간들로 (아래→위로 모은 뒤 위→아래로 처리)
                int k = 0, x = u;
                while (x != 0) {
                    segL[k] = pos[head[x]]; segR[k] = pos[x]; k++;
                    x = par[head[x]];
                }
                long carry = q[1];
                for (int i = k - 1; i >= 0; i--) {
                    int l = segL[i], r = segR[i];
                    split(root, l);
                    int a = sa, rest = sb;
                    split(rest, r - l);              // [l, r-1] / [r..]
                    int mid = sa; rest = sb;
                    split(rest, 1);                  // [r] / [r+1..]
                    int last = sa, c = sb;
                    long popped = val[last];
                    val[last] = carry; pull(last);
                    root = merge(merge(a, merge(last, mid)), c);
                    carry = popped;
                }
            }
        }
        long[] answer = new long[res.size()];
        for (int i = 0; i < answer.length; i++) answer[i] = res.get(i);
        
        return answer;
    }
}