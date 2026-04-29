import java.util.*;

class A {
    public static void main(String[] a) {
        Scanner s = new Scanner(System.in);
        int n = s.nextInt(), t = n, c = 0, sum = 0;
        while (t > 0) {
            c++;
            t /= 10;
        }
        t = n;
        while (t > 0) {
            int d = t % 10, p = 1;
            for (int i = 0; i < c; i++)
                p *= d;
            sum += p;
            t /= 10;
        }
        System.out.println(sum == n ? "Armstrong" : "Not Armstrong");
    }
}