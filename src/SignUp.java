import java.util.Scanner;

public class SignUp {
    private static String patternPw = "^[A-Z][A-Za-z0-9]*[!@#$%^&*()_+{}\\[\\]:;\"'<>,.?/\\\\|`~-]$";
    private static String patternPhone = "^09\\d{9}$";
    private static String GmailPattern = "^[a-zA-Z0-9._%+-]+@gmail\\.com$";




    public static void signUp(){

        String name;
        String password;
        String phone;
        String address;
        String email;

        boolean loop = false;
        Scanner sc = new Scanner(System.in);
        System.out.println("\n\n##### Sign Up Page #####\n");

        System.out.print("Enter your fullName : ");
        name = sc.nextLine();

        System.out.print("Enter Address");
        address= sc.nextLine();

        //2. input password and check strong format
        do {
            System.out.print("Enter your password : "); //format
            password = sc.next();
            if (!password.matches(patternPw)) {
                System.out.println("\nYour password must have at least" +
                        "\n one upper, lower, numbers and special character : ");
            }
        } while (!password.matches(patternPw));

        //3. input phone and check format and unique
        do {
            System.out.print("Enter your mobile number : "); //unique
            phone = sc.next();
            if (UtilityDBUser.checkPhNumber(phone)) {
                System.out.println("\nPhone number already exit.");
            } else if (!phone.matches(patternPhone)) {
                System.out.println("\nPhone number is invalid format.");
            }
        } while (UtilityDBUser.checkPhNumber(phone) || !phone.matches(patternPhone));


        //4. input email and check format and unique
        do {
            System.out.print("Enter your email");
            email=sc.next();
            if (UtilityDBUser.checkemail(email)){
                System.out.print("\nEmail already exit");
            }else if (!email.matches(GmailPattern)) {
                System.out.println("\nEmail is invalid format.");
            }
        }while (UtilityDBUser.checkemail(email) || !email.matches(GmailPattern));


        boolean accountstatus = UtilityDBUser.registerUser(name, password, address,phone,email);

        if (accountstatus){
            System.out.println("""
                    
                    ***\t**********\t***
                    Account created successfully
                    ***\t**********\t***
                    """);
            User.userpage();//go back User Class
        }else {
            System.out.println("""

                    xxx\txxxxxxxxxx\txxx
                    Fail to create the account
                    xxx\t\txxx\t\txxx
                    """);
            loop = true;
        }

    }
}
