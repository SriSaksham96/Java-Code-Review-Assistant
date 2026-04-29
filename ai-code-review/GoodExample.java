/** Demonstrates a simple clean Java example. */
public class GoodExample {
  /**
   * Entry point of the program.
   *
   * @param args command-line arguments
   */
  public static void main(String[] args) {
    int[] numbers = {1, 2, 3, 4, 5};
    int sum = calculateSum(numbers);
    System.out.println("Sum is: " + sum);
  }

  /**
   * Calculates the sum of elements in an array.
   *
   * @param nums array of integers
   * @return total sum
   */
  public static int calculateSum(int[] nums) {
    int total = 0;
    for (int num : nums) {
      total += num;
    }
    return total;
  }
}
