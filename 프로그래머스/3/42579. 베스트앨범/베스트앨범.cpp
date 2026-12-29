#include <string>
#include <vector>
#include <unordered_map>
#include <algorithm>

using namespace std;

vector<int> solution(vector<string> genres, vector<int> plays) {
    unordered_map<string, int> total;                    // 장르별 총 재생 수
    unordered_map<string, vector<pair<int, int>>> songs; // 장르별 (재생 수, 고유 번호)
    for (int i = 0; i < (int)genres.size(); i++) {
        total[genres[i]] += plays[i];
        songs[genres[i]].push_back({plays[i], i});
    }

    // 1. 총 재생 수가 많은 장르부터
    vector<string> order;
    for (const auto& [g, t] : total) order.push_back(g);
    sort(order.begin(), order.end(), [&](const string& a, const string& b) {
        return total[a] > total[b];
    });

    vector<int> answer;
    for (const string& g : order) {
        auto& list = songs[g];
        // 2. 재생 수 내림차순, 3. 같으면 고유 번호 오름차순
        sort(list.begin(), list.end(), [](const pair<int, int>& a, const pair<int, int>& b) {
            if (a.first != b.first) return a.first > b.first;
            return a.second < b.second;
        });
        for (int k = 0; k < min(2, (int)list.size()); k++) answer.push_back(list[k].second);
    }
    return answer;
}