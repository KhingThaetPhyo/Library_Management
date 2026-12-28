import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class SignIn {
    static String url = "jdbc:mysql://localhost:3306/librarymanagementsystem";
    static String dbuser = "root";
    static String dbpassword = "";
    static Scanner scanner = new Scanner(System.in);

    public static void signIn() {
        String phone_email, password;
        System.out.println("\n\n##### Sign In Page #####\n");

        boolean loop = false;
        int option = 0;

        do {
            System.out.print("Enter phone number or email to log in : ");
            phone_email = scanner.next();
            System.out.print("Enter password  : ");
            password = scanner.next();

            if (UtilityDBUser.checkUserLogIn(phone_email, password))
                break;
            else
                System.out.println("Credential Error!");

        } while (true);
     //   System.out.print("Success");

       String membername = UtilityDBUser.checkSignInData(phone_email, password);

      if(membername != null) {
          System.out.println("\n\n+++ You are sign in \n" +
                  "Welcome "+membername+".........");

          do {
              System.out.print("""
                                            
                        Choose option to process!
                        1 : Search for books
                        2 : Available books
                        3 : Rent book
                        4 : Return  book
                        5 : View back at the books borrow
                        6 : Entend Book return   
                        0: Logout..         : \s""");

              try {
                  loop = true;
                  option = scanner.nextInt();
                  switch (option) {
                      case 1: searchbook();break;
                      case 2: availableBook();break;
                      case 3: rentbook(phone_email);break;
                      case 4: returnbook();break;
                      case 5: viewbackbookborrow(phone_email);break;
                      case 6: extendbookreturn(phone_email);break;
                      case 0: User.userpage();loop = false;break;
                      default: {
                          System.out.println("\nOption must only be number : 1,2,3,4,5,0.");
                      }
                  }//switch

              } catch (Exception e) {
                  System.out.println("Invalid input option ...");
                  System.out.println(e.getStackTrace()+e.getLocalizedMessage());
                  scanner = new Scanner(System.in);
                  loop = true;
              }
          } while (loop);

      }

}//end sign in page

    private static void availableBook(){
        UtilityDBAdmin.dbavailablebook();
    }

    private static void searchbook(){

        int option = 0;

        System.out.print("""
                                            
                        Choose option to search book!
                        1 : Author name
                        2 : Title name \s""");
        option = new Scanner(System.in).nextInt();

        switch (option) {

            case 1: {
                System.out.println();
                System.out.print("Enter Author name : ");
                String Authorname=new Scanner(System.in).nextLine();
                UtilityDBAdmin.dbsearchbookofAuthor(Authorname);
            };break;
            case 2: { System.out.println();
                System.out.print("Enter Title name: ");
                String Titlename=new Scanner(System.in).nextLine();
                UtilityDBAdmin.dbsearchbookofTitle(Titlename);};break;
            default: {
                System.out.println("\nOption must only be number : 1,2");
            }
        }//switch

    }//end searchbook

    private static void rentbook(String phone_email){
        System.out.println();
        System.out.print("Enter the rental book id :");
        int rentbookid=new Scanner(System.in).nextInt();

        UtilityDBAdmin.Dbrentbook(rentbookid,phone_email);

    }

    private static void returnbook(){
        System.out.println();
        System.out.print("Enter book ID to return: ");
        int returnbookid=new Scanner(System.in).nextInt();

        System.out.print("Enter returner member ID: ");
        int returneriD=new Scanner(System.in).nextInt();

        UtilityDBAdmin.dbreturnbook(returnbookid,returneriD);

    }//end returnbook
    private static void viewbackbookborrow(String phone_email){
        UtilityDBAdmin.dbviewviewbackbookborrow(phone_email);
    }
    private static void extendbookreturn(String phone_email){
        UtilityDBAdmin.dbextendbookreturn(phone_email);
    }
}
