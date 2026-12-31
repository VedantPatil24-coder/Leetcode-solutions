class Solution {
    private void solution(int[] nums, int i, List<Integer> curr, List<List<Integer>> res) {
        if (i == nums.length) {
            res.add(new ArrayList<>(curr));
            return;
        }

        //include in nums[i]
        curr.add(nums[i]);
        solution(nums, i+1, curr, res);
        curr.remove(curr.size()-1); //undo

        //exclude nums[i]
        solution(nums, i+1, curr, res);
    }

    public List<List<Integer>> subsets(int[] nums) {
        List<List<Integer>> res = new ArrayList<>();
        List<Integer> curr = new ArrayList<>();

        solution(nums, 0, curr, res);
        return res;
    }
}
