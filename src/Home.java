import java.util.Scanner;
public class Home {
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        boolean loop = true;

        System.out.println("""
                
                Welcome...\s
                The Library application started.""");

        String phone_email, password;
        System.out.println("\n\n##### Login In  #####\n");

        do {
            System.out.print("Enter phone number or email to log in : ");
            phone_email = scanner.next();

            System.out.println();

            System.out.print("Enter password  : ");
            password = scanner.next();

            if (UtilityDBAdmin.checkAdminLogIn(phone_email, password)){
                String membername = UtilityDBAdmin.checkSignInData(phone_email, password);
                Admin.adminpage(membername);
            }

            else {
                User.userpage();
                loop=false;
            }

        } while (loop);

    }

}
