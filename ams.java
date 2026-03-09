import java.io.*;
import java.util.Scanner;

class ams {
    public static void main(String args[]) 
	{

        Scanner sc = new Scanner(System.in);
		int num=sc.nextint();
		int temp=num,sum=0,digit;
		while(temp!=0)
		{
			digit=temp%10;
			sum+=digit*digit*digit;
			temp/=10;
		}
		if (sum==num)
		{
			
        System.out.print("its is armstrong ");
		}
		else
		{
			
        System.out.print("not armstrong ");
		}
	}
}

