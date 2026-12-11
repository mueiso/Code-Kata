#include <vector>
#include <unordered_set>
#include <algorithm>
using namespace std;

int solution(vector<int> nums)
{
    unordered_set<int> kinds(nums.begin(), nums.end());
    return min((int)kinds.size(), (int)nums.size() / 2);
}