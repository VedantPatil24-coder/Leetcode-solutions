# Leetcode-solutions
All the solutions of the leetcode solutions I have solved yet (With proper notes)

## LC 443 - String Compression

The solution uses two pointers to compress consecutive duplicate characters **in-place**. One pointer scans the original array to find groups of identical characters, while the other writes the compressed result back into the same array.

### Approach

- Use `i` to scan through the array and identify consecutive groups of the same character.
- Store the current character in `currChar`.
- Use `count` to count how many times `currChar` appears consecutively.
- Use `k` as the write pointer to store the compressed result.
- Write the character at `chars[k]`.
- If `count > 1`, convert the count to a string and write each digit into the array.
- Continue until `i` reaches the end of the array.
- Return `k`, which represents the length of the compressed array.

### Code

```java
class Solution {
    public int compress(char[] chars) {
        int k = 0;
        int i = 0;

        while (i < chars.length) {
            char currChar = chars[i];
            int count = 0;

            while (i < chars.length && chars[i] == currChar) {
                i++;
                count++;
            }

            chars[k++] = currChar;

            if (count > 1) {
                String currCount = String.valueOf(count);

                for (char c : currCount.toCharArray()) {
                    chars[k++] = c;
                }
            }
        }

        return k;
    }
}
```

### Example

For:

```text
chars = ["a","a","b","b","c","c","c"]
```

The groups are:

```text
a -> 2
b -> 2
c -> 3
```

So the compressed array becomes:

```text
["a","2","b","2","c","3"]
```

The returned length is `6`. Only the first `k` elements matter because LeetCode checks the compressed portion of the array.

### Why `i < chars.length` Is Important

The inner loop must contain:

```java
while (i < chars.length && chars[i] == currChar)
```

The boundary check prevents accessing an index outside the array. Without it, when `i` reaches `chars.length`, the code would try to access `chars[i]`, which causes `ArrayIndexOutOfBoundsException`.

### Why the Time Complexity Is O(n)

There are nested loops, but the inner loop does **not restart from the beginning**. The same pointer `i` continuously moves forward:

```text
0 -> 1 -> 2 -> 3 -> ... -> n
```

Therefore, every character is processed at most once by `i`. The total work is approximately `n + n = 2n`, which simplifies to `O(n)`.

### Complexity

- **Time:** `O(n)`
- **Space:** `O(1)` extra space, excluding the temporary count string

### Key Takeaway

> Use `i` to **read and count groups** and `k` to **write the compressed result**.
> The important part is that `i` only moves forward, so the nested loop does not make the solution `O(n²)`.

## LC 18 - 4Sum

The solution sorts the array, fixes the first two numbers, and uses two pointers to find the remaining pair.

### Approach

- Sort `nums` so pointer movement can tell us whether to increase or decrease the sum.
- Choose `nums[i]` and `nums[j]` with nested loops.
- Search the remaining range with `left` and `right` pointers.
- Skip duplicate values at every level so each quadruplet appears only once.
- Use `long` for the sum to avoid integer overflow when adding four `int` values.

```java
long sum = (long) nums[i] + nums[j] + nums[left] + nums[right];
```

When `sum` equals `target`, record the quadruplet and move both pointers. When the sum is too small, move `left` right; when it is too large, move `right` left.

### Complexity

- **Time:** `O(n^3)`
- **Space:** `O(1)` extra space, excluding the returned result

---

# LC 34 — Search for a Range (First & Last Position)

## Problem Summary

Given a sorted array `nums` and a `target`, return `[firstIndex, lastIndex]` of the target. Return `[-1, -1]` if not found.

---

## Core Insight

A single binary search stops at *any* match — but you need the *leftmost* and *rightmost* match. The trick is to **not stop when you find the target**. Instead, record it and keep searching in one direction to push the boundary further.

> Run **two separate binary searches** on the same array — one biased left, one biased right.

---

## Key Concepts

### 1. Left-Biased Binary Search (Find First Occurrence)
When `nums[mid] == target`, record `mid` but continue searching **left** by setting `right = mid - 1`.

```java
private int findFirst(int[] nums, int target) {
    int left = 0, right = nums.length - 1, result = -1;
    while (left <= right) {
        int mid = left + (right - left) / 2;
        if (nums[mid] == target) {
            result = mid;       // record match
            right = mid - 1;   // bias left — keep searching
        } else if (nums[mid] < target) {
            left = mid + 1;
        } else {
            right = mid - 1;
        }
    }
    return result;
}
```

### 2. Right-Biased Binary Search (Find Last Occurrence)
When `nums[mid] == target`, record `mid` but continue searching **right** by setting `left = mid + 1`.

```java
private int findLast(int[] nums, int target) {
    int left = 0, right = nums.length - 1, result = -1;
    while (left <= right) {
        int mid = left + (right - left) / 2;
        if (nums[mid] == target) {
            result = mid;      // record match
            left = mid + 1;   // bias right — keep searching
        } else if (nums[mid] < target) {
            left = mid + 1;
        } else {
            right = mid - 1;
        }
    }
    return result;
}
```

### 3. Final Solution

```java
class Solution {
    public int[] searchRange(int[] nums, int target) {
        return new int[]{findFirst(nums, target), findLast(nums, target)};
    }
    // ... findFirst and findLast from above
}
```

---

## Common Mistakes to Avoid

**Off-by-one on `right` bound**

Always initialize `right = nums.length - 1`, not `nums.length`. Using `nums.length` causes `ArrayIndexOutOfBoundsException` when `mid` is computed.

**Stopping at the first match**

Storing `mid` and immediately returning finds *a* match, not the *first* or *last*. You must continue searching after recording the result.

**Java array literal syntax**

`[a, b]` is Python/JavaScript. In Java, returning an inline array is:

```java
return new int[]{a, b};
```

**Integer overflow in midpoint calculation**

`(left + right) / 2` can overflow for large indices. Always use:

```java
int mid = left + (right - left) / 2;
```

---

## Complexity

| | Complexity |

|---|---|

| Time | O(log n) — two binary searches |

| Space | O(1) — no extra memory |

---

## Patterns This Problem Teaches

**Biased Binary Search** — when you find the target, don't stop. Push the boundary further left or right depending on what you need.

**Two-Pass Binary Search** — many range/boundary problems on sorted arrays decompose into two independent searches (lower bound + upper bound). Recognize this early.

---

## LeetCode 2 — Add Two Numbers Notes

This solution builds the answer digit by digit while keeping track of the carry.

- Use a dummy head so the first inserted node is handled the same way as every later node.
- Keep two pointers for the input lists so the originals remain intact.
- The `carry` value can still be non-zero after the loop ends, so handle it once after the loop.

```java
class Solution {
    public ListNode addTwoNumbers(ListNode l1, ListNode l2) {
        ListNode dummyNode = new ListNode(-1);
        ListNode t1 = l1;
        ListNode t2 = l2;
        ListNode curr = dummyNode;
        int carry = 0;

        while (t1 != null || t2 != null) {
            int sum = carry;
            if (t1 != null) {
                sum += t1.val;
            }
            if (t2 != null) {
                sum += t2.val;
            }

            ListNode newNode = new ListNode(sum % 10);
            carry = sum / 10;

            curr.next = newNode;
            curr = curr.next;

            if (t1 != null) {
                t1 = t1.next;
            }
            if (t2 != null) {
                t2 = t2.next;
            }
        }

        if (carry > 0) {
            curr.next = new ListNode(carry);
        }

        return dummyNode.next;
    }
}
```

### Remember
- The dummy head pattern keeps insertion logic simple.
- `carry` outlives the loop, so it must be handled after the loop finishes.

---

## Leetcode 451

Easy to understand and very simple

```java
Map<Character, Integer> map = new HashMap<>();
for (char c : s.toCharArray())
    map.put(c, map.getOrDefault(c, 0) + 1);
```
Convert the string to a char array and iterate through it. For each character, store its frequency in the map. `getOrDefault(c, 0)` returns the current count or 0 if it's the first time seeing that character.

---

```java
List<Character>[] buckets = new List[s.length() + 1];
for (int i = 0; i <= s.length(); i++)
    buckets[i] = new ArrayList<>();
```
Create an array of Lists indexed by frequency. The array size is `s.length() + 1` because the maximum possible frequency of any character is `s.length()` (e.g., `s = "aaaa"`). Index 0 is unused but included to keep indexing clean. Each slot is initialized to an empty `ArrayList` so you can safely call `.add()` later.

---

```java
for (Map.Entry<Character, Integer> e : map.entrySet())
    buckets[e.getValue()].add(e.getKey());
```
Place each character into the bucket that matches its frequency. For example, if `'a'` appears 3 times, `e.getValue()` is 3, so `'a'` goes into `buckets[3]`. This is the core idea — **frequency becomes the index**, eliminating any need to sort.

---

```java
StringBuilder sb = new StringBuilder();
for (int i = s.length(); i >= 1; i--)
    for (char c : buckets[i])
        for (int j = 0; j < i; j++)
            sb.append(c);
```
Build the result string by iterating buckets **from high to low** (highest frequency first, which is what the problem requires). For each bucket `i`, loop through every character in it, and append that character exactly `i` times. The three loops do:

- **Outer loop:** visits each frequency from high to low
- **Middle loop:** visits each character at that frequency
- **Inner loop:** appends the character `i` times (once per occurrence)

---

```java
return sb.toString();
```
Convert the `StringBuilder` to a `String` and return it.

---

## Concrete Example

For `s = "tree"`:

| Character | Frequency | Bucket |
|-----------|-----------|--------|
| `'e'` | 2 | `buckets[2]` |
| `'t'` | 1 | `buckets[1]` |
| `'r'` | 1 | `buckets[1]` |

Iterating from `i = 4` down to `i = 1`, only `buckets[2]` and `buckets[1]` are non-empty, so the output is `"eert"` or `"eetr"` — both valid.

---

## LeetCode 1781 — Beauty Sum: Study Notes

Fix a left pointer `i`, slide a right pointer `j` from `i` to end — this enumerates all O(n²) substrings. For each substring, scan the 26-length frequency array to find max and min.

This gives **O(n² × 26) = O(n²)** time, which is optimal here.

## LeetCode 424 — Character Replacement Notes

### Line-by-Line Explanation

```
int[] freq = new int[26];
```
Frequency array tracking count of each uppercase letter in the current window. Index 0 = 'A', index 25 = 'Z'.

```
int left = 0;
int right = 0;
int maxFreq = 0;
int result = 0;
```
- `left` — left boundary of the sliding window
- `right` — right boundary of the sliding window
- `maxFreq` — highest frequency of any single character seen so far in the current window
- `result` — longest valid window length found so far

```
while (right < s.length()) {
```
Expand the window by moving `right` forward each iteration.

```
freq[s.charAt(right) - 'A']++;
```
Add the new character at `right` into the window by incrementing its frequency count.

```
maxFreq = Math.max(maxFreq, freq[s.charAt(right) - 'A']);
```
Update `maxFreq` using only the character we just added. Since we add one character per iteration, only that character can increase the maximum frequency.

```
if (right - left + 1 - maxFreq > k) {
```
Check if the current window is invalid. The difference between window size and `maxFreq` is the number of replacements required. If it exceeds `k`, shrink the window.

```
    freq[s.charAt(left) - 'A']--;
    left++;
```
Shrink the window from the left by removing the leftmost character and advancing `left`.

```
result = Math.max(result, right - left + 1);
```
Record the current valid window length. This must be computed after the potential shrink so it always reflects the current `left` and `right` pointers.

```
right++;
```
Advance `right` for the next iteration.

```
return result;
```
Return the length of the longest valid substring found.

---

### The Two Bugs — What Went Wrong and Why

**Bug 1 — `while` instead of `if`**

```java
while (windowSize - maxFreq > k) {
    freq[s.charAt(left) - 'A']--;
    left++;
    // windowSize never updates here — condition uses stale value
}
```

The `while` loop keeps shrinking `left` while `maxFreq` is not decremented. This can make the condition invalid or cause the loop to behave incorrectly. The algorithm only needs to shrink the window by one position when the window becomes invalid, so `if` is the correct choice.

**Bug 2 — stale `windowSize` variable**

```java
int windowSize = (right - left + 1);  // computed before shrink
if (windowSize - maxFreq > k) {
    freq[s.charAt(left) - 'A']--;
    left++;
}
result = Math.max(result, windowSize); // records the pre-shrink size — wrong
```

`windowSize` is computed before `left` changes. If the window shrinks, the recorded size is too large. The fix is to compute the current window length from `right - left + 1` after adjusting `left`.

---

### Key Takeaway

Once you introduce pointer movement inside the loop body, avoid storing derived values like `windowSize` in a separate variable. Recompute `right - left + 1` where you actually need it so it always reflects the current state.

---

## Leetcode 1423 - Maximum Points You Can Obtain from Cards

---

### Problem Intuition

- *You pick `k` cards from either end (left or right) of the array*
- *Equivalent to: leave out a contiguous subarray of size `n-k` in the middle*
- *Maximize picked cards = Maximize totalSum - Minimize that middle window*

---

### Line-by-Line Breakdown

**Setup**

- `int totalSum = 0` → *accumulator for sum of all cards*
- `int n = cardPoints.length` → *total number of cards*
- `int windowSize = n - k` → *size of the subarray we want to EXCLUDE (the "leftover" middle window)*
- `for(int num: cardPoints) totalSum += num` → *compute total sum of all cards*

**Edge Case**

- `if(windowSize == 0) return totalSum` → *if k == n, pick all cards, answer is totalSum directly*

**Initialize First Window**

- `int windowSum = 0` → *tracks sum of current sliding window*
- `for(int i = 0; i < windowSize; i++) windowSum += cardPoints[i]` → *compute sum of first window (index 0 to windowSize-1)*
- `int minWindowSum = windowSum` → *assume first window is the minimum to start*

**Slide the Window**

- `for(int i = windowSize; i < n; i++)` → *slide window one step right each iteration*
- `windowSum += cardPoints[i]` → *add incoming right element*
- `windowSum -= cardPoints[i - windowSize]` → *remove outgoing left element (keeps window size fixed)*
- `minWindowSum = Math.min(windowSum, minWindowSum)` → *track minimum window sum seen so far*

**Answer**

- `return totalSum - minWindowSum` → *removing the minimum subarray = maximum score from picked cards*

---

**Dry Run Example**

`cardPoints = [1,2,3,4,5,6,1], k = 3`

- `n = 7, windowSize = 4, totalSum = 22`
- First window `[1,2,3,4]` → `windowSum = 10`, `minWindowSum = 10`
- Slide → `[2,3,4,5]` → `windowSum = 14`
- Slide → `[3,4,5,6]` → `windowSum = 18`
- Slide → `[4,5,6,1]` → `windowSum = 16`
- `minWindowSum = 10`
- **Answer = 22 - 10 = 12** ✅

---

### Complexity

- **Time:** `O(n)` — one pass for totalSum + one pass for sliding window
- **Space:** `O(1)` — no extra data structures

---

## Your Final Code (Annotated)

```java
class Solution {
    public int beautySum(String s) {
        int sum = 0;
        for (int i = 0; i < s.length(); i++) {
            int[] freq = new int[26];                  // fresh freq per left boundary
            for (int j = i; j < s.length(); j++) {
                freq[s.charAt(j) - 'a']++;             // extend window by one char

                int max = Integer.MIN_VALUE;           // ✅ outside for-each
                int min = Integer.MAX_VALUE;
                for (int f : freq) {
                    if (f > 0) {                       // ✅ guard: only present chars
                        max = Math.max(max, f);
                        min = Math.min(min, f);        // ✅ correct variable
                    }
                }
                sum += max - min;
            }
        }
        return sum;
    }
}
```

---

## Mistakes Made & Their Corrections

### Mistake 1 — `max`/`min` declared inside the for-each loop
**What you wrote:**

```java
for (int f : freq) {
    int max = Integer.MIN_VALUE;  // resets on every character
    int min = Integer.MAX_VALUE;
    ...
}
```
**The problem:** Every iteration of `for (int f : freq)` threw away the previous `max` and `min` and started fresh. You never actually compared across all 26 frequencies — you only ever saw one `f` at a time.

**The fix:** Declare them *outside* the for-each, so they accumulate across all 26 entries:

```java
int max = Integer.MIN_VALUE;
int min = Integer.MAX_VALUE;
for (int f : freq) {
    ...
}
```

**Rule to remember:** Accumulators must be declared *before* the loop they're accumulating over.

---

### Mistake 2 — Typo: `max = Math.min(...)` instead of `min = Math.min(...)`
**What you wrote:**

```java
max = Math.max(max, f);
max = Math.min(min, f);  // ❌ overwrites max, min never updated
```
**The problem:** `min` was never assigned anything. It stayed at `Integer.MAX_VALUE` forever, and `max` got overwritten with a minimum operation — both variables were wrong.

**The fix:**

```java
max = Math.max(max, f);  // ✅
min = Math.min(min, f);  // ✅
```

**Rule to remember:** When writing symmetric operations like this back to back, double-check that the left-hand side variable matches the operation.

---

### Mistake 3 — No `f > 0` guard
**What you wrote:**

```java
for (int f : freq) {
    max = Math.max(max, f);
    min = Math.min(min, f);
}
```
**The problem:** Characters absent from the current substring have `freq = 0`. Without a guard, `min` gets pulled down to `0` for every substring longer than 1 unique character, making every beauty value wrong.

**The fix:**

```java
for (int f : freq) {
    if (f > 0) {  // only consider characters actually present
        max = Math.max(max, f);
        min = Math.min(min, f);
    }
}
```

---

## Notes: Leetcode 1004 — Max Consecutive Ones III

---

### The Core Idea

# Leetcode 234 — Palindrome Linked List

## Problem

Check if a singly linked list is a palindrome. Must be **O(n) time** and **O(1) space**.

---

## Intuition

You can't traverse a linked list backwards, so the trick is to **reverse the second half in-place** and compare it against the first half.

---

## Approach — 3 Step Decomposition

### Step 1: Find the Middle (Fast & Slow Pointers)

```
ListNode slow = head, fast = head;
while (fast != null && fast.next != null) {
    slow = slow.next;      // moves +1
    fast = fast.next.next; // moves +2
}
// slow is now at the midpoint
```

- `fast` moves twice as fast as `slow`, so when `fast` reaches the end, `slow` is at the middle.
- For **odd-length lists** (e.g. `1->2->3->2->1`), `slow` lands on the exact center node — this is fine, it gets included in the reversed half and still matches correctly.
- For **even-length lists** (e.g. `1->2->2->1`), `slow` lands on the start of the second half.

---

### Step 2: Reverse the Second Half (In-place)

```
ListNode prev = null, curr = slow;
while (curr != null) {
    ListNode next = curr.next;
    curr.next = prev;
    prev = curr;
    curr = next;
}
// prev is now the head of the reversed second half
```

Standard iterative reversal using three pointers: `prev`, `curr`, `next`. Each node's pointer is flipped one at a time.

---

### Step 3: Compare Both Halves

```
ListNode left = head, right = prev;
while (right != null) {
    if (left.val != right.val) return false;
    left = left.next;
    right = right.next;
}
return true;
```

- `right` drives the loop because the reversed half is shorter than or equal to the left half.
- If every value matches, it's a palindrome.

---

### Step 4: Restore the List *(Best Practice)*

```
prev = null; curr = secondHalfHead;
while (curr != null) {
    ListNode next = curr.next;
    curr.next = prev;
    prev = curr;
    curr = next;
}
```
Not required by LeetCode, but **always restore mutated input in interviews**. Mutating the caller's data structure is a red flag in production systems.

---

## Complexity

| | |

|---|---|

| **Time** | O(n) — three linear passes |

| **Space** | O(1) — no extra data structures |

---

## Patterns Used

- **Fast & Slow Pointers** — find midpoint in O(1) space. Reuse on: middle of linked list, cycle detection.
- **In-place Linked List Reversal** — flip pointers with `prev/curr/next`. Reuse on: reverse in k-groups, reorder list.
- **Two-pointer Comparison** — compare two sub-lists simultaneously. Reuse on: any symmetry or merge problem.
- **Subproblem Decomposition** — hard problem = (find mid) + (reverse) + (compare). Recognizing this pattern is the key interview skill here.

---

## Key Takeaways

- Never reach for an array or stack when the problem says O(1) space — think in-place manipulation.
- Always ask: *"Does my solution leave the input in a valid state?"* after solving.
- This problem is a **composition of three classic primitives**, each independently useful.

# LeetCode 142 — Linked List Cycle II

## Problem

Given the head of a linked list, return the **node where the cycle begins**. If there is no cycle, return `null`.

---

## Approach — Floyd's Cycle Detection (Tortoise and Hare)

The solution works in **two phases** using two pointers (`slow` and `fast`).

---

### Phase 1: Detect if a Cycle Exists

```
while (fast != null && fast.next != null) {
    slow = slow.next;       // moves +1 step
    fast = fast.next.next;  // moves +2 steps
    if (slow == fast) { ... }
}
```

- `slow` moves **1 step** at a time, `fast` moves **2 steps** at a time.
- If a cycle exists, `fast` will eventually "lap" `slow` and they will meet **inside the cycle**.
- If `fast` reaches `null`, there is no cycle → return `null`.

---

### Phase 2: Find the Cycle Entrance

```
slow = head;
while (slow != fast) {
    slow = slow.next;
    fast = fast.next;
}
return slow; // cycle entrance
```

- Reset `slow` to `head`. Leave `fast` at the **meeting point**.
- Move both pointers **1 step at a time**.
- They will meet exactly at the **cycle entrance node**.

---

### Why Does the Reset Trick Work? (The Math)

Let:

- `m` = distance from **head → cycle entrance**
- `k` = distance from **cycle entrance → meeting point**
- `L` = total **cycle length**

When they meet inside the cycle:

- `slow` has traveled: `m + k`
- `fast` has traveled: `m + k + L` (one full extra loop)
- Since fast moves 2x: `2(m + k) = m + k + L` → **`m = L - k`**

This means the distance from **head to the entrance** equals the distance from the **meeting point back to the entrance** (going forward around the cycle). So resetting one pointer to head and moving both at speed 1 guarantees they meet at the entrance.


The problem asks: *what's the longest subarray with at most K zeros?*

We maintain a window `[left, right]` that **only grows when we find a better (longer) window**, and shrinks by exactly 1 when it becomes invalid. Since the window never shrinks net, `right - left + 1` never decreases, so we skip tracking `max` entirely.

---

### Line-by-Line Breakdown

```
int left = 0;
int zeroCount = 0;
```

- `left` is the left boundary of our window. Starts at index 0.
- `zeroCount` tracks how many zeros are currently inside the window `[left, right]`.
- No `max` variable needed — explained at the end.

---

```
for (int right = 0; right < nums.length; right++) {
```

- `right` is the right boundary, expanding the window one step at a time.
- **Right only ever moves forward** — this is non-negotiable in sliding window.

---

```
    if (nums[right] == 0) {
        zeroCount++;
    }
```

- We just included `nums[right]` into our window, so we update our constraint tracker.
- If it's a 1, the window absorbed it for free — no bookkeeping needed.

---

```
    if (zeroCount > k) {
        if (nums[left] == 0) {
            zeroCount--;
        }
        left++;
    }
```
This is the **shrink step**. Notice it's an `if`, not a `while`. Here's why each line matters:

- `if (zeroCount > k)` — window is invalid (too many zeros). We need to shrink.
- `if (nums[left] == 0) zeroCount--` — before evicting `nums[left]`, check if it was a zero. If yes, decrement the count since that zero is leaving the window.
- `left++` — evict the leftmost element, shrinking the window from the left.

**Why `if` and not `while`?**

We only care about the *maximum* window ever seen. If the window is invalid, we shrink by exactly 1 to keep it the same size. We never shrink it *smaller* than our current best — there's no point. The window only grows when `right` outpaces `left`.

---

```
return nums.length - left;
```

- At the end of the loop, `right == nums.length`, so the window size is `nums.length - left`.
- Because the window **never shrank net** throughout the loop, this final window size equals the largest valid window we ever encountered.
- This replaces the need for `Math.max(...)` on every iteration.

---

### Why No `max` Variable?

Think about what happens to `right - left + 1` over time:

| Event | Effect on window size |
|---|---|
| `right` moves forward, window valid | size **+1** |
| `right` moves forward, window invalid | `left` also moves forward → size **stays same** |
| `left` moves without `right` moving | **never happens** |

The window size is non-decreasing. So the last window = the biggest window.

## Notes: Leetcode 1358 — `numberOfSubstrings`

```
class Solution {
    public int numberOfSubstrings(String s) {
```
Entry point. Takes the input string `s`.

---

```
        int[] lastSeen = {-1, -1, -1};
```

- Fixed array of size 3, one slot per character: `lastSeen[0]` → `'a'`, `lastSeen[1]` → `'b'`, `lastSeen[2]` → `'c'`.
- Initialized to `-1` meaning "not seen yet."

---

```
        int count = 0;
```
Accumulates the total number of valid substrings.

---

```
        for (int i = 0; i < s.length(); i++) {
```
Iterate over every character, treating `i` as the **right boundary** of the current substring.

---

```
            lastSeen[s.charAt(i) - 'a'] = i;

# Leetcode 2095 — Delete the Middle Node of a Linked List

---

## Problem Summary

Given the head of a singly linked list, delete the **middle node** and return the updated list.

The middle node is defined as the node at index **⌊n/2⌋** (0-indexed), where n is the total number of nodes.

**Examples:**

- `[1,2,3,4,5]` → delete index 2 (value 3) → `[1,2,4,5]`
- `[1,2,3,4]` → delete index 2 (value 3) → `[1,2,4]`
- `[1]` → only one node → return `null`

---

## Approach — Two Pointer (Slow & Fast)

This solution uses the classic **Floyd's Tortoise and Hare** technique to find the middle node in a single pass, without knowing the length of the list.

### Core Idea

- `fast` moves **2 steps** per iteration
- `slow` moves **1 step** per iteration
- When `fast` reaches the end, `slow` is exactly at the **middle**
- A `prev` pointer tracks the node just **before** `slow` to perform the deletion

---

## Key Implementation Detail — Where to Start `fast`

This is the most critical decision in this problem.

| `fast` starts at | Slow lands on (even n) | Matches ⌊n/2⌋? |

|---|---|---|

| `head` | right-middle (ceil) | ✅ Yes |

| `head.next` | left-middle (floor) | ❌ No |

**Always start `fast = head` for this problem.** Starting at `head.next` shifts the deletion one index too early for even-length lists.

---

## Walkthrough — Tracing Small Cases

**n=2, list = [1, 2]**

```
Initial:  prev=null, slow→1, fast→1
Iter 1:   fast→null (fast.next.next), prev→1, slow→2
Loop ends. prev.next = slow.next = null → deletes node 2 ✓
```

**n=4, list = [1, 2, 3, 4]**

```
Initial:  prev=null, slow→1, fast→1
Iter 1:   fast→3, prev→1, slow→2
Iter 2:   fast→null, prev→2, slow→3
Loop ends. prev.next = slow.next → deletes node 3 (index 2) ✓
```

---

## Final Code

```
class Solution {
    public ListNode deleteMiddle(ListNode head) {
        // Edge case: single node or empty list
        if (head == null || head.next == null) {
            return null;
        }

        ListNode slow = head;
        ListNode fast = head;   // Must start at head, not head.next
        ListNode prev = null;

        while (fast != null && fast.next != null) {
            fast = fast.next.next;
            prev = slow;
            slow = slow.next;
        }

        // slow is now at the middle node — skip it
        prev.next = slow.next;
        return head;
    }
}
```

---

## Common Mistake to Avoid

Starting `fast = head.next` instead of `fast = head` is a common off-by-one error that causes two bugs:

- **NullPointerException** on a 2-node list because the loop never runs and `prev` stays `null`
- **Wrong node deleted** on even-length lists — index 1 is deleted instead of index 2

---

## Complexity

| | Complexity |

|---|---|

| **Time** | O(n) — single pass through the list |

| **Space** | O(1) — only pointer variables used |

---

## Patterns Used

- **Slow/Fast Two Pointer** — finds the middle of a linked list in O(n) without computing length
- **Prev Pointer for Deletion** — maintains a predecessor node to perform
```

- `s.charAt(i) - 'a'` maps `'a'→0`, `'b'→1`, `'c'→2`.
- Records the **most recent index** where this character was seen.

---

```
            if (lastSeen[0] >= 0 && lastSeen[1] >= 0 && lastSeen[2] >= 0) {
```
Only proceed if **all three characters have appeared at least once** in `s[0..i]`. Before this, no valid substring ending at `i` can exist.

---

```
                int minIdx = Math.min(lastSeen[0], Math.min(lastSeen[1], lastSeen[2]));
```
Finds the **earliest** of the three last-seen positions. This is the key step — any substring ending at `i` that starts at index `≤ minIdx` is guaranteed to contain all of `a`, `b`, `c`.

---

```
                count += (minIdx + 1);
```

- Valid starting positions are `0, 1, 2, ... minIdx` — that's exactly `minIdx + 1` choices.
- Each one forms a unique valid substring ending at `i`, so add them all at once.

---

```
        return count;
```
Return the final answer after scanning the whole string.

---

## Quick Example

For `s = "abcabc"`, when `i = 5` (last `'c'`):

- `lastSeen = [3, 4, 5]`
- `minIdx = 3`
- Add `3 + 1 = 4` substrings: starting at indices `0, 1, 2, 3`

---

## Complexity

- **Time:** O(n) — single pass
- **Space:** O(1) — fixed size-3 array, no extra structures

---

### The Mental Model

```
[  valid window  ]
 ^               ^
left            right

right scouts forward → if window breaks → left takes one step to compensate
```

- **Right** is a scout that always moves forward
- **Left** is a janitor that steps forward only when the window is broken
- The janitor never asks the scout to go back *(no `right--`)*
- The janitor never over-corrects *(no `while`, only `if`)*

---

### Complexity

- **Time:** O(n) — `left` and `right` each traverse the array once
- **Space:** O(1) — only a handful of integer variables

---

# Leetcode 904- Sliding Window

## The Core Idea

You can only carry **2 types of fruit** at once. Find the **longest contiguous subarray** with at most 2 distinct values. This is a classic **variable-size sliding window** problem.

---

## Full Annotated Code

```java
class Solution {
    public int totalFruit(int[] fruits) {

        int ans = 0;      // best (longest) window length found so far
        int left = 0;     // left boundary of the sliding window
        int right = 0;    // right boundary of the sliding window

        // maps fruitType -> how many of that type are currently in the window
        Map<Integer, Integer> map = new HashMap<>();

        // expand the window rightward one step at a time
        while (right < fruits.length) {

            // --- STEP 1: Add fruits[right] into the window ---
            map.put(fruits[right], map.getOrDefault(fruits[right], 0) + 1);
            // getOrDefault handles the first occurrence (avoids NullPointerException)
            // map.size() now reflects how many distinct types are in the window

            // --- STEP 2: Shrink from the left while the window is INVALID ---
            while (map.size() > 2) {          // more than 2 types = invalid

                // decrement the count of the fruit at the left boundary
                map.put(fruits[left], map.get(fruits[left]) - 1);

                // if count hits 0, that type is gone from the window entirely
                // removing the key is what actually reduces map.size()
                if (map.get(fruits[left]) == 0) {
                    map.remove(fruits[left]);
                }

                left++;   // move left boundary forward (shrink the window)
            }
            // after the inner while, map.size() <= 2 → window is valid again

            // --- STEP 3: Record the best valid window length ---
            ans = Math.max(ans, right - left + 1);
            // right - left + 1 = current window length

            right++;   // expand the window for the next iteration
        }

        return ans;   // longest valid window seen across the entire array
    }
}
```

---

## Step-by-Step Logic Summary

- **Expand first** — always add `fruits[right]` before checking validity.
- **Shrink with a `while` loop, not `if`** — one removal might not be enough; loop until the window is valid.
- **Remove the key when count = 0** — this is what keeps `map.size()` accurate. If you skip this, you'll count "ghost" types that no longer exist in the window.
- **Update answer after shrinking** — only record the length once the window is guaranteed valid.

---

## Complexity

| | |
|---|---|
| **Time** | O(n) — every element is added and removed from the map at most once |
| **Space** | O(1) — the map holds at most 3 keys at any moment before shrinking brings it back to 2 |

---

## The Mental Trigger for Future Problems

Whenever you see **"longest subarray with at most K distinct elements"** → reach for this exact pattern: `HashMap` + variable sliding window.

---

# LeetCode 148 — Sort List

## Problem

Sort a linked list in **O(n log n)** time and **O(log n)** space.

---

## Approach — Top-Down Merge Sort

Merge sort is the natural fit for linked lists because:

- **Splitting** is a clean pointer operation (no index shifting like arrays)
- **Merging** is O(n) and only needs pointer rewiring, no extra array allocation
- Random access isn't needed, so quicksort's O(1) pivot trick doesn't apply here

The solution breaks into three responsibilities:

---

### 1. `sortList()` — Divide & Conquer Driver

```
public ListNode sortList(ListNode head) {
    if (head == null || head.next == null) return head;

    ListNode mid = findMid(head);
    ListNode rightHead = mid.next;
    mid.next = null;                    // Split list into two halves

    ListNode newLeft = sortList(head);
    ListNode newRight = sortList(rightHead);

    return merge(newLeft, newRight);
}
```

- **Base case:** A list of 0 or 1 nodes is already sorted — return it as-is.
- Find the midpoint, physically **sever the list** by setting `mid.next = null`, then recursively sort both halves and merge results.
- The recursion tree has **log n levels**, and each level does **O(n)** merge work → total **O(n log n)**.

---

### 2. `findMid()` — Slow & Fast Pointer

```
public ListNode findMid(ListNode head) {
    ListNode slow = head;
    ListNode fast = head.next;      // ← starts at head.next, not head

    while (fast != null && fast.next != null) {
        fast = fast.next.next;
        slow = slow.next;
    }
    return slow;
}
```

- `slow` moves one step at a time, `fast` moves two — when fast reaches the end, slow is at the middle.
- **Key detail:** `fast` starts at `head.next` instead of `head`. This makes the midpoint lean **left** for even-length lists.
- Example: `[1, 2, 3, 4]` → mid is node `2`, not `3`

- Without this, the right half could equal the full list in some edge cases, causing **infinite recursion**.

---

### 3. `merge()` — Merge Two Sorted Lists

```
public ListNode merge(ListNode head1, ListNode head2) {
    ListNode mergeLL = new ListNode(-1);    // Dummy/sentinel head
    ListNode temp = mergeLL;

    while (head1 != null && head2 != null) {
        if (head1.val <= head2.val) {
            temp.next = head1;
            head1 = head1.next;
        } else {
            temp.next = head2;
            head2 = head2.next;
        }
        temp = temp.next;
    }

    // Attach whichever list still has remaining nodes
    if (head1 != null) temp.next = head1;
    if (head2 != null) temp.next = head2;

    return mergeLL.next;
}
```

- The **dummy node** (`new ListNode(-1)`) is a sentinel — it gives `temp` a starting point so you never need special handling for attaching the first node.
- Compares heads of both lists, always appending the smaller value.
- Once one list is exhausted, the remaining list is already sorted and linked — a **single pointer assignment** attaches it (no need to loop node by node).
- Returns `mergeLL.next` to skip the dummy node.

---

## Complexity

| | Complexity | Reason |
|---|---|---|
| **Time** | O(n log n) | log n splits × O(n) merge per level |
| **Space** | O(log n) | Recursive call stack depth |

---

# LC 239 — Sliding Window Maximum

## Problem

Given an array `nums` and window size `k`, return the maximum of each sliding window as it moves left to right.

---

## Key Insight

A **monotonic deque storing indices** lets you find the window maximum in O(1) per step, giving an overall **O(n)** solution.

---

## Algorithm (Monotonic Deque)

For each index `i`:

1. **Evict expired indices** from the front. If `dq.peekFirst() < i - k + 1`, it is outside the window.
2. **Maintain decreasing order** by removing from the back any index whose value is less than `nums[i]`.
3. Add `i` to the back.
4. Record the answer only when `i >= k - 1`, after the first full window is complete.

## Dry Run — `nums = [1, 3, 1, 2]`, `k = 2`

| i | nums[i] | Deque (indices) | Window | Answer recorded |
|---|---|---|---|---|
| 0 | 1 | [0] | — | — |
| 1 | 3 | [1] | [1, 3] | 3 |
| 2 | 1 | [1, 2] | [3, 1] | 3 |
| 3 | 2 | [1, 3] | [1, 2] | 2 |

Output: `[3, 3, 2]`

---

## Complexity

| | |
|---|---|
| Time | O(n) — each index is added and removed at most once |
| Space | O(k) — deque holds at most k indices |

---

## Patterns & Takeaways

- Store indices, not values. Indices let you check window expiry (`index < i - k + 1`) and look up the value (`nums[index]`) at the same time.
- Both cleanups must be `while` loops, not `if`; you may need to remove multiple elements at once.
- Delay answer collection until `i >= k - 1`; before that, the first window is not fully formed.
- Pre-size the output array as `int[n - k + 1]` when the size is known; this is cleaner than using a `List` and converting later.

Three questions to self-check any sliding-window deque solution:

1. Am I evicting expired indices from the front?
2. Am I cleaning the back in a `while` loop until monotonicity holds?
3. Am I collecting answers only after the first full window?

---

## Common Mistakes

- `isEmpty` without `()` is invalid; it is a method call, not a field.
- Use `ans[i] = value` for an array, or `ans.add(value)` for a list. `ans.get(...)` only reads from a list.
- Use a `while` loop for cleanup instead of a single `if`, because multiple indices may need to be removed.

---

# LC 84 — Largest Rectangle in Histogram

## Problem Summary

Given an array of bar heights, find the area of the largest rectangle that can be formed using consecutive bars.

---

## Core Insight

For every bar `i`, treat it as the **shortest bar** in some rectangle. The rectangle extends left and right until it hits a bar shorter than `arr[i]`. So you need:

- **NSL[i]** — index of the nearest smaller bar to the left
- **NSR[i]** — index of the nearest smaller bar to the right

Then: `area = arr[i] * (NSR[i] - NSL[i] - 1)`

---

## Width Formula Derivation

The valid span for bar `i` is from index `NSL[i]+1` to `NSR[i]-1`.

```
width = (NSR[i] - 1) - (NSL[i] + 1) + 1
    = NSR[i] - NSL[i] - 1
```

---

## Sentinel Values (Critical)

When no smaller element exists, use out-of-bounds indices so the formula works uniformly without special cases:

| Situation | Sentinel |
|---|---|
| No smaller bar to the left | `NSL[i] = -1` |
| No smaller bar to the right | `NSR[i] = n` |

With these sentinels, `width = NSR[i] - NSL[i] - 1` handles edge bars correctly without any extra if-checks.

> **Common trap**: If you store `-1` as the NSR sentinel, it participates in arithmetic and gives a wrong (negative) width. Always use `n` as the right sentinel.

# LC 151 — Reverse Words in a String

## Core Idea

The important idea in this solution is:

> **Find each word from left to right, but insert every new word before the previous result.**

For example:

```text
the sky is blue
```

Words are discovered in this order:

```text
the → sky → is → blue
```

But because each new word is placed in front:

```text
the
sky + the
is + sky the
blue + is sky the
```

Final:

```text
blue is sky the
```

## 1. Initial Variables

```java
int i = 0;
int n = s.length();
String result = "";
```

### `i`

`i` moves through the string and keeps track of the current position.

```text
the sky is blue
↑
i
```

### `n`

`n` stores the length of the string so the solution does not repeatedly call `s.length()`.

### `result`

`result` stores the final reversed word order.

## 2. Outer Loop

```java
while (i < n)
```

This keeps processing words until `i` reaches the end of the string. Think of `i` as: **"Where am I currently in the string?"**

## 3. Skipping Spaces

```java
while (i < n && s.charAt(i) == ' ')
    i++;
```

This handles extra spaces in input such as `"  the   sky is blue  "`. The loop advances `i` until it reaches a non-space character.

```text
"   the"
 ↑
 i
```

After the loop, `i` points to the `t`:

```text
"   the"
    ↑
    i
```

## 4. Checking if We Reached the End

```java
if (i >= n) break;
```

After skipping spaces, we may have reached the end. For example, after processing `"sky"` in `"the sky   "`, `i` moves through the remaining spaces until `i == n`, so there is nothing left to process.

## 5. Finding the End of the Word

```java
int j = i + 1;
```

`i` is the start of the word. `j` finds where the word ends.

For `"the sky"`, initially `i = 0` and `j = 1`. Then:

```java
while (j < n && s.charAt(j) != ' ')
    j++;
```

`j` advances until it reaches a space. For `"the"`, `i = 0` and `j = 3`, so the word occupies indices `0` through `2`.

## 6. Extracting the Word

```java
String sub = s.substring(i, j);
```

`substring(i, j)` includes `i` but does not include `j`. Thus, `substring(0, 3)` gives `"the"`; `j` points at the space after the word, or at the end of the string.

## 7. The Main Trick

```java
if (result.length() == 0)
    result = sub;
else
    result = sub + " " + result;
```

This is the heart of the solution. For the first word, `sub = "the"` and `result = ""`, so `result` becomes `"the"`. For the next word, `sub = "sky"` and `result = "the"`; prepending gives `"sky the"`. Processing `"is"` gives `"is sky the"`, and finally `"blue is sky the"`.

The pattern to remember is:

```java
result = currentWord + " " + oldResult;
```

This reverses the word order.

## 8. Moving to the Next Word

```java
i = j + 1;
```

At this point, `j` is either pointing at a space or at the end of the string. Moving `i` to `j + 1` positions it after the separator and ready for the next word. Any additional spaces are skipped at the start of the next loop iteration.

## Pointer Roles

- `i` points to the start of the current word.
- `j` scans forward to find the end of the current word.
- `substring(i, j)` extracts the word.
- `result = word + " " + result` prepends it.
- `i = j + 1` advances to the next word; the outer loop skips any extra spaces.

## Why We Don't Need a Stack

A `Stack<String>` would also reverse the order: push `the`, `sky`, `is`, `blue`, then pop them in reverse order. This solution achieves the same result directly by prepending each word:

```text
the
sky the
is sky the
blue is sky the
```

## Important Java Concept

This line is **not `O(1)`**:

```java
result = sub + " " + result;
```

Java `String` is immutable, so each concatenation creates a new string and copies the existing result. Across many words, repeated prepending can take **`O(n²)` time in the worst case**, even though the input scan itself is linear.

## Main DSA Takeaway

> **When you need to reverse the order of items, you don't necessarily need to traverse backwards or use a stack. You can process items normally and prepend each new item to the result.**

For efficient Java solutions, `StringBuilder` or an in-place character-array technique is generally preferable to repeated `String` concatenation.

# LC 76 — Minimum Window Substring


## Problem Summary

Given strings s and t, return the shortest substring of s that contains every character in t (including duplicates). Return "" if no such window exists.


---


## Approach — Variable Sliding Window + Frequency Counting


Core Idea
Expand the right pointer to satisfy the condition (window contains all of t), then shrink the left pointer to minimize the window while the condition still holds. Never recount the whole window — only update state for the single character added or removed.


have / need Pattern
Instead of comparing entire frequency arrays at each step, maintain two integers:

need — number of distinct characters in t that must be fully satisfied
have — number of distinct characters currently satisfied in the window

A character c is *satisfied* when freqW[c] >= freqT[c]. Increment have only when freqW[c] reaches freqT[c], decrement when it drops below.


---


## Complexity

| | |

|---|---|

| Time | O(|s| + |t|) — each character in s is added and removed at most once |

| Space | O(1) — frequency arrays are fixed size (128 ASCII chars) |


This is theoretically optimal — you cannot solve this problem without reading every character of both strings at least once.


---


## Why int[128] Instead of int[26]

Every character has an underlying ASCII integer value ('a' = 97, 'A' = 65, 'z' = 122). Using size 128 lets you index directly by the character without any conversion:

freqT[c]++;  // clean, works for uppercase and lowercase
Using int[26] forces you to write freqT[c - 'a']++, which breaks on uppercase letters (produces a negative index). The 128-element array is negligible in memory and avoids an entire class of bugs.


---


## Solution

class Solution {
    public String minWindow(String s, String t) {
        if (s.length() == 0 || t.length() == 0) return "";

        int[] freqT = new int[128];
        for (char c : t.toCharArray()) freqT[c]++;

        int need = 0;
        for (int f : freqT) if (f > 0) need++;

        int left = 0, right = 0;
        int have = 0;
        int[] freqW = new int[128];
        int minLen = Integer.MAX_VALUE, minStart = 0;

        while (right < s.length()) {
            // Expand: add s[right] to window
            char rc = s.charAt(right);
            freqW[rc]++;
            if (freqT[rc] > 0 && freqW[rc] == freqT[rc]) have++;
            right++;

            // Shrink: move left while window is valid
            while (have == need) {
                int currLen = right - left;
                if (currLen < minLen) {
                    minLen = currLen;
                    minStart = left;
                }
                char lc = s.charAt(left);
                freqW[lc]--;
                if (freqT[lc] > 0 && freqW[lc] < freqT[lc]) have--;
                left++;
            }
        }

        return minLen == Integer.MAX_VALUE ? "" : s.substring(minStart, minStart + minLen);
    }
}

---


## Common Mistakes to Avoid

s[i] is invalid in Java — use s.charAt(i) or convert to char[] first
Don't rebuild the window from scratch inside the loop — only update the single character added or removed
Shrink check order matters — record the window size and update freqW and have *before* advancing left, not after
int[26] breaks on uppercase — use int[128] and index by raw char value
Guard the return — if minLen was never updated, return "" instead of calling substring with garbage values

---


## Key Pattern

Sliding Window (Variable Size) — expand right to meet a condition, shrink left to optimize. Reusable whenever the problem asks for the smallest/largest subarray or substring satisfying some constraint.


# LeetCode 189 – Rotate Array

**Topic:** Arrays | Reversal Algorithm  
**Difficulty:** Medium  
**Language:** Java  
**Approach:** Three Reversals (In-place)

## 1. Problem Statement

Given an integer array `nums`, rotate the array to the right by `k` positions.

**Example:**

Input:
```text
nums = [1,2,3,4,5,6,7]
k = 3
```

Output:
```text
[5,6,7,1,2,3,4]
```

## 2. Intuition

Instead of moving elements one by one, we can use the **array reversal technique**.

The main observation is that rotating an array to the right by `k` positions can be achieved using just three reversal operations.

For right rotation:

1. Reverse the first `n-k` elements.
2. Reverse the last `k` elements.
3. Reverse the entire array.

Before performing these operations, calculate:

```java
k = k % n;
```

This handles cases where `k` is greater than the array length.

## 3. Java Solution

```java
class Solution {
    public void rotate(int[] nums, int k) {
        int n = nums.length;

        k = k % n;

        reverse(nums, 0, n - k - 1);
        reverse(nums, n - k, n - 1);
        reverse(nums, 0, n - 1);
    }

    public static void reverse(int[] nums, int first, int last) {
        while (first < last) {
            int temp = nums[first];
            nums[first] = nums[last];
            nums[last] = temp;

            first++;
            last--;
        }
    }
}
```

## 4. Dry Run

Consider:

```text
nums = [1,2,3,4,5,6,7]
k = 3
n = 7
```

**Step 1: Reverse the first n-k elements**

Reverse indices `0` to `3`.

```text
[4,3,2,1,5,6,7]
```

**Step 2: Reverse the last k elements**

Reverse indices `4` to `6`.

```text
[4,3,2,1,7,6,5]
```

**Step 3: Reverse the entire array**

Reverse indices `0` to `6`.

```text
[5,6,7,1,2,3,4]
```

Final Answer:

```text
[5,6,7,1,2,3,4]
```

## 5. Understanding the Reverse Function

The reverse function uses two pointers:

- `first`: Points to the starting index.
- `last`: Points to the ending index.

While `first < last`:

1. Store the value at `last` in a temporary variable.
2. Swap the values at `first` and `last`.
3. Increment `first`.
4. Decrement `last`.

This reverses the selected portion of the array without using another array.

## 6. Why Do We Use k % n?

Suppose:

```text
n = 5
k = 7
```

Rotating an array 7 times is equivalent to rotating it 2 times.

```text
7 % 5 = 2
```

Therefore:

```java
k = k % n;
```

This reduces unnecessary rotations.

## 7. Complexity Analysis

| Complexity | Value | Reason |
|---|---|---|
| Time | O(n) | Three reversals, each taking linear time |
| Space | O(1) | In-place swapping using a temporary variable |

## 8. Edge Cases to Remember

- `k = 0`: Array remains unchanged.
- `k > n`: Use modulo to normalize rotations.
- `k = n`: Array remains unchanged.
- Single-element array: No change required.

**Implementation note:** If an empty array is possible, handle `n == 0` before calculating `k % n`.

## 9. Key Takeaways

1. Reversal is a useful technique for in-place array manipulation.
2. Two-pointer swapping can reverse an array or a portion of it.
3. Modulo helps handle rotations greater than the array length.
4. Three reversals achieve right rotation in O(n) time and O(1) auxiliary space.

**Important Formula – Right Rotation**

```text
1. Reverse(0, n-k-1)
2. Reverse(n-k, n-1)
3. Reverse(0, n-1)
```
# LeetCode 118 – Pascal's Triangle

**Difficulty:** Easy  
**Topic:** ArrayList, 2D ArrayList, Dynamic Programming

## Problem
Given an integer `numRows`, generate the first `numRows` of Pascal's Triangle.

In Pascal's Triangle:
- The first and last elements of every row are always `1`.
- Every middle element is the sum of the two elements directly above it.

## Approach – Using Previous Row

Instead of calculating every element using factorials and combinations, we can generate each row using the previously generated row.

### Logic

1. Create a 2D ArrayList named `triangle` to store all rows.
2. Iterate from `i = 0` to `numRows - 1`.
3. Create a new ArrayList called `row` for the current row.
4. If `i == 0`, add `1` because the first row contains only one element.
5. Otherwise:
   - Access the previous row using `triangle.get(i - 1)`.
   - Add `1` at the beginning of the current row.
   - Traverse the previous row to calculate the middle elements.
   - Each middle element is calculated as:

   ```java
   int value = previousRow.get(j - 1) + previousRow.get(j);
   ```

   - Add `1` at the end of the current row.
6. Add the completed row to `triangle`.
7. Return `triangle`.

## Java Code

```java
class Solution {
    public List<List<Integer>> generate(int numRows) {

        List<List<Integer>> triangle = new ArrayList<>();

        for (int i = 0; i < numRows; i++) {

            List<Integer> row = new ArrayList<>();

            if (i == 0) {
                row.add(1);
            } 
            else {
                List<Integer> previousRow = triangle.get(i - 1);

                row.add(1);

                for (int j = 1; j < previousRow.size(); j++) {

                    int value = previousRow.get(j - 1)
                               + previousRow.get(j);

                    row.add(value);
                }

                row.add(1);
            }

            triangle.add(row);
        }

        return triangle;
    }
}
```

## Dry Run

For `numRows = 5`:

| Iteration | Generated Row |
|---|---|
| 0 | `[1]` |
| 1 | `[1, 1]` |
| 2 | `[1, 2, 1]` |
| 3 | `[1, 3, 3, 1]` |
| 4 | `[1, 4, 6, 4, 1]` |

**Output:**

```text
[
 [1],
 [1, 1],
 [1, 2, 1],
 [1, 3, 3, 1],
 [1, 4, 6, 4, 1]
]
```

## Important Java Concepts

- `List<List<Integer>>`: Stores multiple lists inside a list.
- `triangle.get(i - 1)`: Retrieves the previously generated row.
- `previousRow.get(j)`: Accesses an element from the previous row.
- `row.add(value)`: Adds an element to the current row.

## Complexity Analysis

Let `n` be the number of rows.

**Time Complexity:** `O(n²)`

We generate `n` rows, and the total number of elements generated is:

`1 + 2 + 3 + ... + n = n(n + 1)/2`

**Space Complexity:** `O(n²)`

The triangle stores a total of `n(n + 1)/2` elements.

## Key Takeaways

1. Always remember that the first and last elements of each row are `1`.
2. The middle elements are calculated using the previous row.
3. Store each completed row in the main 2D ArrayList.
4. Avoid factorial calculations for this problem because factorial values can overflow Java's integer data types even when the final Pascal Triangle values fit in an `int`.

**Core Formula:**

`Current Element = Previous Row[j - 1] + Previous Row[j]`

# 22. Generate Parentheses

**LeetCode:** [22. Generate Parentheses](https://leetcode.com/problems/generate-parentheses/)  
**Difficulty:** Medium  
**Topics:** Backtracking, Recursion, Strings

## Approach: Backtracking

The goal is to generate all combinations of `n` pairs of parentheses that are **valid and balanced**.

Instead of generating every possible combination and checking its validity, we build valid combinations step by step using backtracking.

### Key Observations

We maintain two counters:

- `open`: Number of opening brackets `(` used.
- `close`: Number of closing brackets `)` used.

We follow two important conditions:

1. **Add an opening bracket:** We can add `(` only when `open < n`, because we cannot use more than `n` opening brackets.
2. **Add a closing bracket:** We can add `)` only when `close < open`, because a closing bracket can only be added if there is an unmatched opening bracket.

These conditions ensure that every generated combination is valid.

### Algorithm

1. Initialize an empty string `curr`.
2. Start recursion with `open = 0` and `close = 0`.
3. If the length of `curr` becomes `2 * n`, add it to the result.
4. If `open < n`:
   - Add `(` to `curr`.
   - Recursively call the function with `open + 1`.
   - Remove the last character using `pop_back()` (backtracking).
5. If `close < open`:
   - Add `)` to `curr`.
   - Recursively call the function with `close + 1`.
   - Remove the last character using `pop_back()`.
6. Return the result containing all valid combinations.

### Code Explanation

- `push_back()` adds a bracket to the current string.
- Recursive calls explore all possible valid combinations.
- `pop_back()` removes the recently added bracket to restore the previous state.
- The `result` vector stores all completed valid combinations.

### Example

**Input:**
```cpp
n = 3
```

**Output:**
```cpp
["((()))", "(()())", "(())()", "()(())", "()()()"]
```

### Complexity Analysis

Let `n` be the number of pairs of parentheses.

- **Time Complexity:** \(O(4^n / \sqrt{n})\), which is proportional to the number of valid combinations (Catalan number), with \(O(n)\) work per generated string.
- **Auxiliary Space Complexity:** \(O(n)\) for the recursion stack and current string, excluding the output storage.
- **Output Space Complexity:** \(O(n \cdot C_n)\), where \(C_n\) is the nth Catalan number.

### Important Concept: Backtracking

Backtracking is an algorithmic technique in which we:

1. Make a choice.
2. Explore the possible outcomes recursively.
3. Undo the choice to explore another possibility.

In this problem, `pop_back()` performs the backtracking operation by removing the previously added bracket.

**Key Takeaway:** By controlling the number of opening and closing brackets at every recursive step, we generate only valid parentheses combinations without needing to check invalid combinations separately.

## LeetCode 78: Subsets

**Topic:** Recursion & Backtracking  
**Difficulty:** Medium  
**Approach:** Include / Exclude (Pick or Not Pick)

### Problem Statement
Given an integer array `nums` containing unique elements, return all possible subsets (the power set).

- A subset can contain any number of elements, including zero.
- The empty subset `[]` is also included.
- The order of subsets does not matter.

### Approach: Include / Exclude

For every element in the array, we have two choices:

1. **Include:** Add the current element to the subset.
2. **Exclude:** Skip the current element.

We recursively explore both choices for every element.

### Algorithm

1. Start recursion from index `0` with an empty list `curr`.
2. If `i == nums.length`, we have considered every element.
   - Add a copy of `curr` to the result list.
   - Return from the recursive call.
3. **Include the current element:**
   - Add `nums[i]` to `curr`.
   - Recursively call the function for `i + 1`.
   - Remove the last element to undo the change (backtracking).
4. **Exclude the current element:**
   - Recursively call the function for `i + 1` without adding anything.
5. Return the result containing all subsets.

### Java Code

```java
class Solution {
    private void solution(int[] nums, int i,
                          List<Integer> curr,
                          List<List<Integer>> res) {

        if (i == nums.length) {
            res.add(new ArrayList<>(curr));
            return;
        }

        // Include nums[i]
        curr.add(nums[i]);
        solution(nums, i + 1, curr, res);
        curr.remove(curr.size() - 1); // Backtracking

        // Exclude nums[i]
        solution(nums, i + 1, curr, res);
    }

    public List<List<Integer>> subsets(int[] nums) {
        List<List<Integer>> res = new ArrayList<>();
        List<Integer> curr = new ArrayList<>();

        solution(nums, 0, curr, res);
        return res;
    }
}
```

### Dry Run

**Input:** `nums = [1, 2]`

At every index, we have two choices: Include or Exclude.

```text
                       []
                    /      \
               Include 1   Exclude 1
                 [1]          []
               /    \        /   \
          Include 2 Exclude 2 Include 2 Exclude 2
             [1,2]    [1]      [2]      []
```

**Output:**
```text
[[1, 2], [1], [2], []]
```

### Important Concepts

**1. Base Case**

```java
if (i == nums.length) {
    res.add(new ArrayList<>(curr));
    return;
}
```
When all elements have been considered, store the current subset.

**2. Backtracking**

```java
curr.remove(curr.size() - 1);
```
After exploring the include choice, remove the element to restore the previous state before exploring the exclude choice.

**3. Why use `new ArrayList<>(curr)`?**

We need to store a separate copy of the current subset. Otherwise, all entries could refer to the same list, which keeps changing during backtracking.

### Complexity Analysis

Let `n` be the number of elements in the input array.

- **Time Complexity:** `O(n × 2ⁿ)`
  - There are `2ⁿ` possible subsets.
  - Copying each subset takes at most `O(n)` time.

- **Auxiliary Space Complexity:** `O(n)`
  - Recursion depth is `n`.
  - The current subset can contain at most `n` elements.

- **Result Space Complexity:** `O(n × 2ⁿ)`
  - We store `2ⁿ` subsets, each containing up to `n` elements.

### Key Takeaways

- Every element has exactly two choices: Include or Exclude.
- For `n` elements, the total number of subsets is `2ⁿ`.
- Backtracking helps us reuse the same `curr` list.
- Always undo changes before exploring another recursive path.
- The empty subset is automatically generated when every element is excluded.

**Pattern to Remember:** For subset problems, think of the Include / Exclude recursion tree first.
\

## LeetCode 1922: Count Good Numbers

**Topic:** Recursion, Binary Exponentiation, Fast Power  
**Difficulty:** Medium  
**Approach:** Recursive Fast Exponentiation

### Problem Statement

A digit string is called good if:

- Digits at **even indices** (0-based) are even: `0, 2, 4, 6, 8` (5 choices).
- Digits at **odd indices** are prime: `2, 3, 5, 7` (4 choices).

Given an integer `n`, return the total number of good digit strings of length `n`, modulo `10^9 + 7`.

### Approach

Instead of generating every possible string, calculate the number of choices mathematically using multiplication and exponentiation.

**1. Count even and odd positions**

Since indexing starts from 0:

- Even positions = `(n + 1) / 2`
- Odd positions = `n / 2`

For example, if `n = 4`:

```text
Index:       0    1    2    3
Position:   Even Odd  Even Odd

Choices:     5    4    5    4
```

**2. Calculate total combinations**

Each even position has 5 choices, and each odd position has 4 choices.

Therefore:

\[
Answer = 5^{even} \times 4^{odd}
\]

**3. Use Fast Exponentiation**

Since `n` can be very large (up to \(10^{15}\)), calculating powers normally would be too slow.

We use Binary Exponentiation, which reduces the time complexity from `O(n)` to `O(log n)`.

### Fast Power Logic

To calculate \(x^n\):

- If `n == 0`, return `1`.
- Recursively calculate \(x^{n/2}\).
- Square the result.
- If `n` is odd, multiply the result by `x`.
- Apply modulo after multiplication to prevent overflow.

Mathematical representation:

For even `n`:

\[
x^n = (x^{n/2})^2
\]

For odd `n`:

\[
x^n = (x^{n/2})^2 \times x
\]

### Java Code

```java
class Solution {
    private static final long MOD = 1_000_000_007L;

    public int countGoodNumbers(long n) {
        long even = (n + 1) / 2;
        long odd = n / 2;

        long a = myPow(5, even);
        long b = myPow(4, odd);

        return (int) ((a * b) % MOD);
    }

    private long myPow(int x, long n) {
        long result = fastPow(x, n);
        return result;
    }

    private long fastPow(long x, long n) {
        if (n == 0)
            return 1;

        long half = fastPow(x, n / 2);
        long result = (half * half) % MOD;

        if (n % 2 == 1) {
            result = (result * x) % MOD;
        }

        return result;
    }
}
```

### Dry Run

**Input:** `n = 4`

**Step 1: Calculate positions**

```text
even = (4 + 1) / 2 = 2
odd  = 4 / 2     = 2
```

**Step 2: Calculate combinations**

```text
Even positions: 5² = 25
Odd positions:  4² = 16
```

**Step 3: Multiply**

\[
Answer = 25 \times 16 = 400
\]

**Output:**

```text
400
```

### Understanding Binary Exponentiation

Example: Calculate \(2^5\).

```text
fastPow(2, 5)
    |
    |-- fastPow(2, 2)
            |
            |-- fastPow(2, 1)
                    |
                    |-- fastPow(2, 0) = 1
```

Returning from recursion:

```text
fastPow(2, 0) = 1

fastPow(2, 1) = 1 × 1 × 2 = 2

fastPow(2, 2) = 2 × 2 = 4

fastPow(2, 5) = 4 × 4 × 2 = 32
```

Therefore:

\[
2^5 = 32
\]

### Why Apply Modulo at Every Step?

The value of \(5^{even}\) or \(4^{odd}\) can become extremely large.

To prevent overflow, we apply modulo after every multiplication.

Important property:

\[
(a \times b) \bmod M =
((a \bmod M) \times (b \bmod M)) \bmod M
\]

Where:

\[
M = 10^9 + 7
\]

### Complexity Analysis

Let `n` be the length of the digit string.

| Operation | Time Complexity |
|---|---|
| Calculate even and odd positions | O(1) |
| Calculate power of 5 | O(log n) |
| Calculate power of 4 | O(log n) |
| Final multiplication | O(1) |

**Overall Time Complexity:**

\[
O(\log n)
\]

**Auxiliary Space Complexity:**

\[
O(\log n)
\]

The space is used by the recursive call stack of `fastPow()`.

### Key Takeaways

- Even indices have 5 possible digits.
- Odd indices have 4 possible digits.
- Total combinations can be calculated using the multiplication principle.
- Binary Exponentiation reduces power calculation from `O(n)` to `O(log n)`.
- For very large powers, always consider modular exponentiation.
- The recursive approach divides the exponent by 2 at every call.

**Pattern to Remember:** Whenever a problem requires calculating a very large power, think about Binary Exponentiation (Fast Power).

## LeetCode 39: Combination Sum

**Topic:** Recursion & Backtracking  
**Difficulty:** Medium  
**Approach:** Pick / Not Pick (Include / Exclude)

### Problem Statement

Given an array of distinct positive integers `candidates` and a target integer `target`, return all unique combinations of candidates where the chosen numbers sum to `target`.

- The same number can be chosen unlimited times.
- Different combinations should be counted only once.
- The order of combinations does not matter.

### Approach: Pick / Not Pick

For every candidate, we have two choices:

1. **Pick:** Include the current candidate in the combination.
2. **Not Pick:** Skip the current candidate and move to the next one.

**Important:** Unlike the Subsets problem, when we pick an element, we do not increase the index because the same element can be used again.

### Algorithm

1. Start recursion from index `0` with the given target.
2. If `i == candidates.length`:
   - Check whether `target == 0`.
   - If true, add a copy of the current combination `ds` to the answer.
   - Return.
3. **Pick the current candidate:**
   - Check if `candidates[i] <= target`.
   - Add `candidates[i]` to `ds`.
   - Recursively call the function with the same index `i` and reduced target.
   - Remove the last element to backtrack.
4. **Not Pick the current candidate:**
   - Move to the next index using `i + 1`.
   - Keep the target unchanged.
5. Return all valid combinations.

### Java Code

```java
class Solution {
    public List<List<Integer>> combinationSum(
        int[] candidates, int target
    ) {
        List<List<Integer>> ans = new ArrayList<>();
        List<Integer> ds = new ArrayList<>();

        findCombination(0, candidates, target, ans, ds);
        return ans;
    }

    public void findCombination(
        int i, int[] candidates, int target,
        List<List<Integer>> ans, List<Integer> ds
    ) {
        if (i == candidates.length) {
            if (target == 0) {
                ans.add(new ArrayList<>(ds));
            }
            return;
        }

        // Pick the current element
        if (candidates[i] <= target) {
            ds.add(candidates[i]);

            findCombination(
                i, candidates, target - candidates[i], ans, ds
            );

            ds.remove(ds.size() - 1); // Backtracking
        }

        // Not pick the current element
        findCombination(i + 1, candidates, target, ans, ds);
    }
}
```

### Dry Run

**Input:**

```text
candidates = [2, 3, 6, 7]
target = 7
```

We explore two possibilities at each candidate: Pick or Not Pick.

**Valid combinations:**

```text
Combination 1:
2 + 2 + 3 = 7

Combination 2:
7 = 7
```

**Output:**

```text
[[2, 2, 3], [7]]
```

### Understanding the Recursion Tree

For a simplified example:

```text
candidates = [2, 3]
target = 7
```

```text
                         (0, 7)
                       /        \
                   Pick 2      Not Pick 2
                     |              |
                  (0, 5)          (1, 7)
                 /     \          /    \
             Pick 2  Not Pick 2 Pick 3  Not Pick 3
               |        |         |
             (0, 3)   (1, 5)    (1, 4)
```

Here, `(index, target)` represents the current recursive state.

Notice:

- When we pick `2`, the index remains `0`.
- When we don't pick `2`, the index becomes `1`.
- The target decreases only when an element is picked.

### Important Concepts

**1. Why do we pass the same index when picking?**

```java
findCombination(i, candidates, target-candidates[i], ans, ds);
```

Because the problem allows us to use the same candidate multiple times.

For example, `2` can be selected repeatedly:

```text
2 + 2 + 2 + ...
```

**2. Why do we use `i + 1` when not picking?**

```java
findCombination(i + 1, candidates, target, ans, ds);
```

Because we have decided not to use the current candidate anymore. We move to the next candidate.

**3. Why do we subtract the candidate from the target?**

```java
target - candidates[i]
```

This keeps track of the remaining sum required to reach the original target.

**4. Why is backtracking necessary?**

```java
ds.remove(ds.size() - 1);
```

After exploring the pick option, we remove the last element to restore the previous combination before exploring the not-pick option.

**5. Why check `target == 0`?**

When the remaining target becomes zero, we have found a valid combination.

Our implementation checks this at the base case, when all candidate indices have been exhausted.

### Complexity Analysis

Let:
- `N` = number of candidates.
- `T` = target.
- `m` = smallest candidate value.

**Time Complexity:**

The recursion explores different combinations, and a candidate can be selected multiple times.

The worst-case number of recursive possibilities can be exponential. A commonly used upper-bound style estimate for positive integer candidates is:

\[
O\left(N \times 2^{T/m}\right)
\]

This is a loose bound; actual complexity depends on candidate values and the number of valid combinations.

**Auxiliary Space Complexity:**

\[
O(T/m + N)
\]

- `O(T/m)` for the maximum recursion depth.
- `O(N)` for recursion/index-related overhead is not separately required here; the recursion depth itself is bounded by the number of picks plus skips.

**Result Space Complexity:**

Depends on the number of valid combinations and the size of each combination.

### Key Takeaways

- This problem uses the Pick / Not Pick recursion pattern.
- Picking an element keeps the index unchanged.
- Not picking an element moves to the next index.
- The target decreases only when an element is selected.
- Backtracking restores the previous state.
- The same candidate can be selected unlimited times.
- Using the same index while picking is the key difference from problems where each element can be used only once.

**Pattern to Remember:**

For Combination Sum:
- Pick → `i`
- Not Pick → `i + 1`
- Pick → `target - candidates[i]`
- Not Pick → `target` remains unchanged.

## LeetCode 40: Combination Sum II

**Topic:** Recursion & Backtracking  
**Difficulty:** Medium  
**Approach:** Backtracking with Sorting and Duplicate Skipping

### Problem Statement

Given a collection of candidate numbers `candidates` and a target integer `target`, find all unique combinations where the chosen numbers sum to the target.

- Each number in `candidates` can be used **only once**.
- The solution must not contain duplicate combinations.
- The order of combinations does not matter.

### Approach

Unlike Combination Sum I, we cannot reuse the same element multiple times.

We use **Sorting + Backtracking** to generate unique combinations.

**Main idea:**

1. Sort the array.
2. Start exploring candidates from the current `start` index.
3. Pick an element and recursively search for the remaining target.
4. Move to `i + 1` because each element can be used only once.
5. Skip duplicate elements at the same recursion level.
6. Backtrack by removing the last selected element.

### Algorithm

1. Create an empty result list `res`.
2. Sort the candidates array using `Arrays.sort()`.
3. Call the recursive `solve()` function with:
   - `start = 0`
   - Empty current combination `curr`
   - Original target.
4. If `target == 0`:
   - Add a copy of `curr` to the result.
   - Return.
5. Run a loop from `start` to the end of the array.
6. Skip duplicates using:

   ```java
   if (i > start && nums[i] == nums[i - 1]) continue;
   ```

7. If the current element is greater than the remaining target, stop the loop because the array is sorted.
8. Pick the current element and recursively call `solve()` with `i + 1`.
9. Remove the last element to backtrack.
10. Return all unique combinations.

### Java Code

```java
class Solution {
    public List<List<Integer>> combinationSum2(
        int[] candidates, int target
    ) {
        List<List<Integer>> res = new ArrayList<>();

        Arrays.sort(candidates);

        solve(candidates, target, 0,
              new ArrayList<>(), res);

        return res;
    }

    private void solve(
        int[] nums, int target, int start,
        List<Integer> curr, List<List<Integer>> res
    ) {
        if (target == 0) {
            res.add(new ArrayList<>(curr));
            return;
        }

        for (int i = start; i < nums.length; i++) {

            // Skip duplicates at the same recursion level
            if (i > start && nums[i] == nums[i - 1])
                continue;

            // No need to explore larger elements
            if (nums[i] > target)
                break;

            curr.add(nums[i]);

            // Move to the next index (element used once)
            solve(nums, target - nums[i], i + 1,
                  curr, res);

            curr.remove(curr.size() - 1); // Backtracking
        }
    }
}
```

### Dry Run

**Input:**

```text
candidates = [10, 1, 2, 7, 6, 1, 5]
target = 8
```

**Step 1: Sort the array**

```text
[1, 1, 2, 5, 6, 7, 10]
```

**Step 2: Explore possible combinations**

Some valid paths:

```text
1 → 1 → 6
1 → 2 → 5
1 → 7
2 → 6
```

Each combination adds up to the target `8`.

**Output:**

```text
[
    [1, 1, 6],
    [1, 2, 5],
    [1, 7],
    [2, 6]
]
```

### Understanding Duplicate Skipping

This is one of the most important parts of the problem.

```java
if (i > start && nums[i] == nums[i - 1])
    continue;
```

**Why do we need this?**

Consider:

```text
nums = [1, 1, 2]
target = 3
```

Without duplicate skipping, we could generate:

```text
[1, 2]
[1, 2]
```

Both combinations are identical.

The condition ensures that we skip repeated values at the same recursion level.

**Why `i > start`?**

- `i == start`: The first occurrence at the current recursion level is allowed.
- `i > start`: If the current element equals the previous one, skip it.

Important: This does not prevent selecting duplicate values at different recursion levels.

For example, `[1, 1, 6]` is a valid combination because the two `1`s come from different positions in the original array.

### Why Sort the Array?

```java
Arrays.sort(candidates);
```

Sorting serves two purposes:

**1. Duplicate handling**

Adjacent duplicate elements can be easily identified and skipped.

**2. Early termination**

```java
if (nums[i] > target)
    break;
```

Since the array is sorted, if the current element exceeds the remaining target, all subsequent elements will also exceed it.

Therefore, we can stop exploring that loop.

### Important Concepts

**1. Why do we use `i + 1`?**

```java
solve(nums, target - nums[i], i + 1, curr, res);
```

Each element can be used only once, so we move to the next index after selecting an element.

**2. Why use a `for` loop instead of Pick / Not Pick recursion?**

The loop allows us to explore every possible next candidate from the current starting position.

Each recursive call handles the selection of one element.

**3. Why do we use `start`?**

It ensures that we only explore elements from the current position onwards.

This avoids generating the same combination in different orders.

**4. Why do we backtrack?**

```java
curr.remove(curr.size() - 1);
```

After exploring a particular candidate, we remove it to restore the previous combination before trying another candidate.

**5. Why copy `curr`?**

```java
res.add(new ArrayList<>(curr));
```

We store an independent copy because `curr` continues changing during backtracking.

### Complexity Analysis

Let:
- `N` = number of elements in the candidates array.
- `T` = target.
- `m` = smallest positive candidate.

**Time Complexity:**

- Sorting: `O(N log N)`
- Backtracking: Exponential in the worst case, as we explore subsets of candidates.
- Copying valid combinations: Depends on the number and size of valid combinations.

A useful upper-bound representation is:

\[
O(N \log N + N \times 2^N)
\]

**Auxiliary Space Complexity:**

\[
O(N)
\]

- Recursion depth is at most `N`.
- Current combination can contain at most `N` elements.
- Sorting may also use additional implementation-dependent space.

**Result Space Complexity:**

Depends on the number of valid unique combinations and their sizes.

### Key Takeaways

- Sorting is essential for duplicate handling and early termination.
- Each candidate can be selected only once.
- Use `i + 1` in the recursive call.
- Skip duplicates only at the same recursion level.
- `i > start` ensures the first occurrence is still considered.
- Use `break` when the current candidate exceeds the remaining target.
- Backtracking restores the previous combination.

**Pattern to Remember:**

For Combination Sum II:

- Sort the array first.
- Use a `for` loop from `start`.
- Skip duplicates using `i > start`.
- Pick → `i + 1`.
- Reduce the remaining target.
- Backtrack after every recursive call.

## LeetCode 90: Subsets II

**Topic:** Recursion & Backtracking  
**Difficulty:** Medium  
**Approach:** Backtracking with Sorting and Duplicate Skipping

### Problem Statement

Given an integer array `nums` that may contain duplicates, return all possible subsets (the power set).

- The solution must not contain duplicate subsets.
- Every element can be used at most once in a subset.
- The empty subset `[]` must also be included.
- The order of subsets does not matter.

### Approach

We use **Sorting + Backtracking** to generate all unique subsets.

The main idea is to explore every possible element that can be added to the current subset.

Unlike the Include / Exclude approach used in Subsets I, here we use a `for` loop to explore possible choices.

**Steps:**

1. Sort the array so duplicate elements become adjacent.
2. Start recursion from index `0`.
3. Add a copy of the current subset to the result at every recursive call.
4. Use a `for` loop to explore elements from the current `start` index.
5. Skip duplicate elements at the same recursion level.
6. Add the current element to the subset.
7. Recursively explore the remaining elements using `i + 1`.
8. Backtrack by removing the last added element.

### Java Code

```java
class Solution {
    public List<List<Integer>> subsetsWithDup(int[] nums) {
        List<List<Integer>> res = new ArrayList<>();
        List<Integer> curr = new ArrayList<>();

        Arrays.sort(nums);

        helper(nums, 0, curr, res);
        return res;
    }

    private void helper(
        int[] nums, int start,
        List<Integer> curr,
        List<List<Integer>> res
    ) {
        res.add(new ArrayList<>(curr));

        for (int i = start; i < nums.length; i++) {

            // Skip duplicates at the same recursion level
            if (i > start && nums[i] == nums[i - 1])
                continue;

            curr.add(nums[i]);

            helper(nums, i + 1, curr, res);

            curr.remove(curr.size() - 1); // Backtracking
        }
    }
}
```

### Dry Run

**Input:**

```text
nums = [1, 2, 2]
```

**Step 1: Sort the array**

```text
[1, 2, 2]
```

**Step 2: Generate subsets**

Start with an empty subset.

```text
[]
```

Pick `1`:

```text
[1]
```

From `[1]`, pick the first `2`:

```text
[1, 2]
```

From `[1, 2]`, pick the second `2`:

```text
[1, 2, 2]
```

Backtrack and explore the remaining choices.

At the root level, the second occurrence of `2` is skipped because the first occurrence has already been explored at that level.

**Output:**

```text
[
    [],
    [1],
    [1, 2],
    [1, 2, 2],
    [2],
    [2, 2]
]
```

### Understanding the Recursion Tree

For:

```text
nums = [1, 2, 2]
```

The recursion tree looks like:

```text
                         []
                    /    |    \
                   1     2     2 (Skip)
                  / \
                2    2 (Skip)
               /
              2
```

The actual valid subsets are:

```text
[]
[1]
[1, 2]
[1, 2, 2]
[2]
[2, 2]
```

**Important:** Duplicate skipping happens at the same recursion level, not across different recursion levels.

This allows us to generate `[2, 2]` while preventing duplicate `[2]` subsets.

### Important Concepts

**1. Why sort the array?**

```java
Arrays.sort(nums);
```

Sorting places duplicate elements next to each other.

For example:

```text
Before sorting: [2, 1, 2]
After sorting:  [1, 2, 2]
```

Now we can easily identify and skip duplicates.

**2. Why add the subset at the beginning of every recursive call?**

```java
res.add(new ArrayList<>(curr));
```

Unlike Combination Sum II, we don't have a target or a specific stopping condition.

Every current subset is a valid answer.

Therefore, we add it to the result immediately before exploring further elements.

**3. Why use `i > start`?**

```java
if (i > start && nums[i] == nums[i - 1])
    continue;
```

This is the most important condition in the problem.

- `i == start`: First occurrence at the current recursion level. Allow it.
- `i > start`: If the current element equals the previous one, skip it.

This ensures that duplicate subsets are not generated.

**4. Why use `i + 1`?**

```java
helper(nums, i + 1, curr, res);
```

Each array element can be selected only once.

Moving to `i + 1` ensures that we only consider elements appearing after the current element.

**5. Why backtracking?**

```java
curr.remove(curr.size() - 1);
```

After exploring a particular element, we remove it to restore the previous subset before trying another choice.

**6. Why use `new ArrayList<>(curr)`?**

```java
res.add(new ArrayList<>(curr));
```

It creates an independent copy of the current subset.

Without copying, all entries could refer to the same list, which changes during backtracking.

### Complexity Analysis

Let `N` be the number of elements in the input array.

**Time Complexity:**

- Sorting: `O(N log N)`
- Generating subsets: `O(N × 2^N)` in the worst case.
- Copying subsets: Up to `O(N × 2^N)`.

Overall:

\[
O(N\log N + N \times 2^N)
\]

**Auxiliary Space Complexity:**

\[
O(N)
\]

- Recursion depth: At most `N`.
- Current subset: At most `N` elements.
- Sorting may require additional implementation-dependent space.

**Result Space Complexity:**

\[
O(N \times 2^N)
\]

In the worst case, all elements are distinct, resulting in `2^N` subsets.

### Key Takeaways

- Sorting is necessary for identifying duplicates.
- Every recursive call represents a valid subset.
- Use a `for` loop to explore possible next elements.
- Use `i + 1` because each element can be used only once.
- Skip duplicates using `i > start`.
- Backtracking restores the previous subset.
- The number of unique subsets is at most `2^N`.

**Pattern to Remember:**

For Subsets II:

1. Sort the array.
2. Add the current subset to the result.
3. Iterate from `start`.
4. Skip duplicates at the same recursion level.
5. Pick the element.
6. Recurse using `i + 1`.
7. Backtrack.






























