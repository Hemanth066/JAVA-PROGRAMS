package pack6;
import pack5.ProtectedExample;

public class ProtectedEx extends ProtectedExample {

    public static void main(String[] args) {

        ProtectedEx obj = new ProtectedEx();

        System.out.println("Accessing protected variable: " + obj.x);
        obj.display();

    }

}
