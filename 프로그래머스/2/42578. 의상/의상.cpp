#include <string>
#include <vector>
#include <unordered_map>

using namespace std;

int solution(vector<vector<string>> clothes) {
    unordered_map<string, int> cnt;
    for (const auto& c : clothes) cnt[c[1]]++;      // c[1]: 의상의 종류

    int answer = 1;
    for (const auto& [kind, k] : cnt) answer *= (k + 1);
    return answer - 1;
}