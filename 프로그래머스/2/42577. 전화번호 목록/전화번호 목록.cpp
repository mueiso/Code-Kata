#include <string>
#include <vector>
#include <algorithm>

using namespace std;

bool solution(vector<string> phone_book) {
    sort(phone_book.begin(), phone_book.end());
    for (size_t i = 0; i + 1 < phone_book.size(); i++) {
        const string& a = phone_book[i];
        const string& b = phone_book[i + 1];
        if (b.compare(0, a.size(), a) == 0) return false;   // b가 a로 시작
    }
    return true;
}