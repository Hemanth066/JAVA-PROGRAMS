import java.io.*;
class fib
{
public static void main(String args[])
{
	int a=0,b=1,c;
	System.out.println(a+" "+b);
		int sum=0;
	for(int i=1;i<=10;i++)
	{
		c=a+b;
		a=b;
		b=c;
		System.out.println(c+" ");

	if(c%2==0)
	{
		sum=sum+c;
		
	}
}
System.out.println("sum is"  +sum);
}
}