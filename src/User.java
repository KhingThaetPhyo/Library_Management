import java.util.Scanner;

public class User {
    protected static void userpage() {

        Scanner sc = new Scanner(System.in);
        boolean loop = false;
        int option = 0;
        String temp[] = {"Helo","home"};

        System.out.println();
        System.out.print("Welcome the user.....");
        System.out.println();

        do{
            System.out.print("""
                
                choose the option ...\s
                1. sign up
                2. sign in
                0. Home     : \s""");

            try {
                loop = false;
                option = sc.nextByte();

                switch (option){
                    case 1 : SignUp.signUp();break;
                    case 2 : SignIn.signIn();break;
                    case 0 : Home.main(temp); break;
                    default: {
                        System.out.println("\nOption must only be 1, 2 and 0");
                        loop = true;
                    }
                }

            } catch (Exception e) {
                System.out.println("Invalid input...");
                sc = new Scanner(System.in);
                loop = true;
            }
        }while (loop);
    }
}
