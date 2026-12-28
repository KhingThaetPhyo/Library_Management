import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class Admin {

    Scanner scanner;
    static String url = "jdbc:mysql://localhost:3306/librarymanagementsystem";//database connection
    static String dbuser = "root";
    static String dbpassword = "";

    protected static void adminpage(String inpAdminname){
        String adminname="";
        adminname=inpAdminname;//incoming admin name
        boolean loop = false;
        int option = 0;
        String temp[] = {"Helo","home"};


        if(adminname != null) {
            System.out.println(" \n Welcome "+adminname+".........");

            do {
                System.out.print("""
                                            
                        Choose option to process!
                        1 : Add a new book
                        2 : Delete book
                        3 : Update the book information
                        4 : View the list of book renters information
                        5 : View list of people to return book
                        6 : View Book
                        0: Logout..         : \s""");//go to home


                try {
                    loop = true;
                    option = new  Scanner(System.in).nextInt();
                    switch (option) {
                        case 1:addnewbook();break;
                        case 2: deletebook();break;
                        case 3: updatebookinformation();break;
                        case 4: viewlistofbookrenters();break;
                        case 5: viewlistofpeopletoreturnbook();break;
                        case 6: viewbook();break;
                        case 0:Home.main(temp);loop = false;break;
                        default: {
                            System.out.println("\nOption must only be number : 1,2,3,4,5,6,0.");
                        }
                    }//switch

                } catch (Exception e) {
                    System.out.println("Invalid input option ...");
                    System.out.println(e.getStackTrace()+e.getLocalizedMessage());
                 Scanner   scanner = new Scanner(System.in);
                    loop = true;
                }
            } while (loop);

        }
    }//end Adminpage

    private static void addnewbook(){
        System.out.println();
        System.out.print("Enter Book Title : ");
        String title=new Scanner(System.in).next();
        System.out.println();
        System.out.print("Enter Author name: ");
        String author=new Scanner(System.in).next();
        System.out.println();
        System.out.print("Enter Publication_Year: ");
        String pyear=new Scanner(System.in).next();
        System.out.println();

       int success= UtilityDBAdmin.dbaddnewbook(title, author,pyear);
       if (success>0){
           System.out.print("Successfully added new book........");
       }else {
           System.out.print("Failed to add new book");
       }
    }//end addnewbook

    private static void deletebook(){
        System.out.println();
        System.out.print("Enter the book Id you want to delete");
        int deleteId=new Scanner(System.in).nextInt();
        UtilityDBAdmin.dbdeletebook(deleteId);
    }//end deleyebook

    private static void viewbook(){
        UtilityDBAdmin.dbviewbook();
    }

    private static void updatebookinformation() {
        Scanner scanner = new Scanner(System.in);
        System.out.println();
        System.out.print("Enter the update book Id: ");
        int upbookid = scanner.nextInt();
        scanner.nextLine();  // Consume newline left-over

        if (!bookExists(upbookid)) {
            System.out.println("The book ID you entered does not exist.");
            return;
        }

        System.out.print("""
            Choose option to update!
            1 : Author name
            2 : Title
            3 : Publication_Year : \s""");
        int option = scanner.nextInt();
        scanner.nextLine();  // Consume newline left-over

        switch (option) {
            case 1: {
                System.out.print("Enter Author name: ");
                String name = scanner.nextLine();
                UtilityDBAdmin.dbupdateAuthorofbook(upbookid, name);
                break;
            }
            case 2: {
                System.out.print("Enter Title: ");
                String title = scanner.nextLine();
                UtilityDBAdmin.dbupdateTitleofbook(upbookid, title);
                break;
            }
            case 3: {
                System.out.print("Enter Publication Year: ");
                String pyear = scanner.nextLine();
                UtilityDBAdmin.dbupdatePublicationYearofbook(upbookid, pyear);
                break;
            }
            default: {
                System.out.println("\nOption must only be number: 1, 2, or 3");
            }
        }
    }//end updatebookinformation

    // Check if a book with the given ID exists using Statement
    private static boolean bookExists(int bookId) {
        String query = "SELECT COUNT(*) FROM book WHERE Book_Id = " + bookId;
        try (Connection connection = DriverManager.getConnection(url, dbuser, dbpassword);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {

            if (resultSet.next()) {
                int count = resultSet.getInt(1);
                return count > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private static void viewlistofbookrenters(){
        System.out.println();
        UtilityDBAdmin.dbviewlistofbookrenters();
    }//end

    private static void viewlistofpeopletoreturnbook() {
        UtilityDBAdmin.dbviewlistofpeopletoreturnbook();
    }
}
