import java.io.*;
import java.util.Scanner;

class fibw {
    public static void main(String args[]) {

        Scanner sc = new Scanner(System.in);

        int a = 0, b = 1, c;
        int i = 1;
        int sum = 0;

        System.out.print("Enter number of terms: ");
        int n = sc.nextInt();

        System.out.println("Fibonacci Series:");

        while (i <= n) {
            c = a + b;
            a = b;
            b = c;

            System.out.print(c + " ");

            if (c % 2 == 0) {
                sum = sum + c;
            }

            i++;
        }

        System.out.println("\nSum of even Fibonacci numbers: " + sum);
        sc.close();
    }
}
