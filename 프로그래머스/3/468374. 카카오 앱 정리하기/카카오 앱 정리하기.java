import java.util.*;

class Solution {
    int n, m, K;
    int[] x, y, size;                  // 앱별 왼쪽 위 (열 x, 행 y)와 크기
    boolean[] outside;                 // 반대편으로 넘어가는 중이라 판에서 잠시 빠진 앱
    ArrayDeque<Integer> outQueue = new ArrayDeque<>();
    int[] dx = {0, 1, 0, -1, 0}, dy = {0, 0, 1, 0, -1};   // 1:오른쪽 2:아래 3:왼쪽 4:위

    static boolean overlap(int x1, int y1, int w1, int h1, int x2, int y2, int w2, int h2) {
        return x1 < x2 + w2 && x2 < x1 + w1 && y1 < y2 + h2 && y2 < y1 + h1;
    }

    // start 앱들에서 시작해 같이 밀리는 앱을 모두 모은 뒤, 한꺼번에 한 칸 이동.
    // 판 밖으로 나가는 앱은 움직이지 않고 outside로 빼서 outQueue에 넣음.
    void bfs(List<Integer> start, int d) {
        ArrayDeque<Integer> q = new ArrayDeque<>(start);
        boolean[] visited = new boolean[K + 1];
        for (int s : start) visited[s] = true;
        List<Integer> ready = new ArrayList<>();
        while (!q.isEmpty()) {
            int id = q.poll(), s = size[id];
            int nx = x[id] + dx[d], ny = y[id] + dy[d];
            if (nx < 0 || nx + s > m || ny < 0 || ny + s > n) {
                outside[id] = true;
                outQueue.add(id);
                continue;
            }
            ready.add(id);
            for (int o = 1; o <= K; o++) {
                if (size[o] == 0 || visited[o] || outside[o]) continue;
                if (overlap(nx, ny, s, s, x[o], y[o], size[o], size[o])) {
                    visited[o] = true;
                    q.add(o);
                }
            }
        }
        for (int id : ready) { x[id] += dx[d]; y[id] += dy[d]; }
    }

    // 넘어간 앱을 반대편 끝에 놓고, 경계 쪽 줄부터 한 줄씩 들여보내며 그 줄의 앱들을 민다.
    void spawn(int d) {
        while (!outQueue.isEmpty()) {
            int id = outQueue.poll(), s = size[id];
            if (d == 1) x[id] = 0;
            else if (d == 2) y[id] = 0;
            else if (d == 3) x[id] = m - s;
            else y[id] = n - s;

            for (int step = 0; step < s; step++) {
                int lx, ly, w, h;
                if (d == 1) { lx = x[id] + step; ly = y[id]; w = 1; h = s; }
                else if (d == 2) { lx = x[id]; ly = y[id] + step; w = s; h = 1; }
                else if (d == 3) { lx = x[id] + s - 1 - step; ly = y[id]; w = 1; h = s; }
                else { lx = x[id]; ly = y[id] + s - 1 - step; w = s; h = 1; }

                List<Integer> start = new ArrayList<>();
                for (int o = 1; o <= K; o++) {
                    if (o == id || size[o] == 0 || outside[o]) continue;
                    if (overlap(lx, ly, w, h, x[o], y[o], size[o], size[o])) start.add(o);
                }
                if (!start.isEmpty()) bfs(start, d);
            }
            outside[id] = false;
        }
    }

    public int[][] solution(int[][] board, int[][] commands) {
        n = board.length; m = board[0].length;
        K = 0;
        for (int[] row : board) for (int v : row) K = Math.max(K, v);
        x = new int[K + 1]; y = new int[K + 1]; size = new int[K + 1];
        outside = new boolean[K + 1];
        boolean[] seen = new boolean[K + 1];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < m; j++) {
                int id = board[i][j];
                if (id == 0) continue;
                if (!seen[id]) { seen[id] = true; x[id] = j; y[id] = i; }
                if (i == y[id]) size[id]++;
            }

        for (int[] cmd : commands) {
            bfs(Collections.singletonList(cmd[0]), cmd[1]);
            spawn(cmd[1]);
        }

        int[][] answer = new int[n][m];
        for (int id = 1; id <= K; id++) {
            if (size[id] == 0) continue;
            for (int i = 0; i < size[id]; i++)
                for (int j = 0; j < size[id]; j++) answer[y[id] + i][x[id] + j] = id;
        }
        return answer;
    }
}