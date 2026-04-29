public class AverageExample {

  public static void main(String[] args) {
    int[] numbers = {1,2,3,4,5};
    int sum = calculateSum(numbers);
    System.out.println("Sum is: " + sum);
  }

  static int calculateSum(int[] nums) {
    int total = 0;
    for (int i = 0; i < nums.length; i++) {
      total += nums[i];
    }
    return total;
  }
}
