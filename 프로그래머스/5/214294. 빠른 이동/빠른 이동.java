import java.util.*;

class Solution {
    
    int n;
    List<Integer>[] g;
    int[] idx, low, comp;
    boolean[] onStack;
    Deque<Integer> stack = new ArrayDeque<>();
    int timer = 0, compCnt = 0;

    public int solution(int n, int[][] roads) {
        
        this.n = n;
        g = new ArrayList[n + 1];
        for (int i = 0; i <= n; i++) g[i] = new ArrayList<>();
        for (int[] r : roads) g[r[0]].add(r[1]);

        // 1) Tarjan SCC (정점 500개라 재귀 깊이 문제 없음)
        idx = new int[n + 1]; low = new int[n + 1]; comp = new int[n + 1];
        onStack = new boolean[n + 1];
        Arrays.fill(idx, -1);
        for (int v = 1; v <= n; v++) if (idx[v] == -1) tarjan(v);

        int k = compCnt;
        // Tarjan은 역위상 순서로 SCC 번호를 매김: 번호가 작을수록 하류
        BitSet[] dag = new BitSet[k];
        for (int i = 0; i < k; i++) dag[i] = new BitSet(k);
        for (int[] r : roads) {
            int a = comp[r[0]], b = comp[r[1]];
            if (a != b) dag[a].set(b);
        }

        // 2) 전이 폐쇄: 하류(번호 작은 것)부터 계산
        BitSet[] reach = new BitSet[k];
        for (int c = 0; c < k; c++) {
            reach[c] = new BitSet(k);
            for (int d = dag[c].nextSetBit(0); d >= 0; d = dag[c].nextSetBit(d + 1)) {
                reach[c].set(d);
                reach[c].or(reach[d]);
            }
        }

        // 3) 이분 매칭 (Kuhn)
        int[] matchR = new int[k];
        Arrays.fill(matchR, -1);
        int matching = 0;
        for (int c = 0; c < k; c++) {
            boolean[] seen = new boolean[k];
            if (kuhn(c, reach, matchR, seen)) matching++;
        }

        return k - matching - 1;
    }

    private void tarjan(int v) {
        
        idx[v] = low[v] = timer++;
        stack.push(v);
        onStack[v] = true;
        for (int u : g[v]) {
            if (idx[u] == -1) {
                tarjan(u);
                low[v] = Math.min(low[v], low[u]);
            } else if (onStack[u]) {
                low[v] = Math.min(low[v], idx[u]);
            }
        }
        if (low[v] == idx[v]) {
            while (true) {
                int u = stack.pop();
                onStack[u] = false;
                comp[u] = compCnt;
                if (u == v) break;
            }
            compCnt++;
        }
    }

    private boolean kuhn(int c, BitSet[] reach, int[] matchR, boolean[] seen) {
        
        for (int d = reach[c].nextSetBit(0); d >= 0; d = reach[c].nextSetBit(d + 1)) {
            if (seen[d]) continue;
            seen[d] = true;
            if (matchR[d] == -1 || kuhn(matchR[d], reach, matchR, seen)) {
                matchR[d] = c;
                
                return true;
            }
        }
        
        return false;
    }
}