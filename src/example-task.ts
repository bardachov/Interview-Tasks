// Example interview task: Two Sum
// Run: npx ts-node src/example-task.ts

function twoSum(nums: number[], target: number): number[] {
  const map = new Map<number, number>();
  for (let i = 0; i < nums.length; i++) {
    const complement = target - nums[i];
    if (map.has(complement)) {
      return [map.get(complement)!, i];
    }
    map.set(nums[i], i);
  }
  return [];
}

// Test
const nums = [2, 7, 11, 15];
const target = 9;
console.log(`Input: nums = [${nums}], target = ${target}`);
console.log(`Output: [${twoSum(nums, target)}]`);
