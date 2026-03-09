import java.util.*;
import java.io.*;

class consts
{
	consts(int a, int b)
	{
		System.out.println("sum of 2 numbers"+(a+b));
	}
	consts(int a, int b,int c)
	{
		
		System.out.println("Sum of 3 numbers "+(a+b+c));
	}
	consts(double x, double y)
	{
		System.out.println("double is = "+ (x+y));
	}
	public static void main(String[] args)
	{
		Scanner s = new Scanner(System.in);
		System.out.println("enter any numbers");
		int a = s.nextInt();
		int b = s.nextInt();
		int  c=s.nextInt();
		System.out.println("enter double numbers");
		double x=s.nextDouble();
		double y=s.nextDouble();
		consts obj=new consts(a,b);
		consts ob2=new consts(x,y);
		consts ob3=new consts(a,b,c);
}
}

	
		