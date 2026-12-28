import java.sql.*;
import java.util.Calendar;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.Scanner;

public class UtilityDBAdmin {


    static String url = "jdbc:mysql://localhost:3306/librarymanagementsystem";//database connection
    static String dbuser = "root";
    static String dbpassword = "";

    private static String patternPhone = "^09\\d{9}$";
    private static String GmailPattern = "^[a-zA-Z0-9._%+-]+@gmail\\.com$";
    private static boolean checkDbData(String column, String inputData) {
        try {
            Connection connection = DriverManager.getConnection(url, dbuser, dbpassword);
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("select * from admin;");//all column all row

            String dbData;
            while (resultSet.next()) {//each row all column
                //Data type Inversion
                if (column.equals("age") || column.equals("idnumber")) {
                    int dbDataInt = resultSet.getInt(column);
                    dbData = Integer.toString(dbDataInt);
                } else {
                    dbData = resultSet.getString(column);
                }

//                System.out.println(name);
                if (dbData.equals(inputData)) {
                    return true;
                }
            }
            return false;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }//end checkdbData

    public static boolean checkPhNumber(String inpPhone) {
        return checkDbData("Phone", inpPhone);
    }


    public static boolean checkAdminLogIn(String phone_email, String password) {

        boolean checkphone_email = false;

        String sql="select * from admin where Phone like'%"+phone_email+"%' or Email like'%"+phone_email+"%'";
        try {
            Connection connection = DriverManager.getConnection(url, dbuser, dbpassword);
            Statement statement = connection.createStatement();
            ResultSet resultSet=statement.executeQuery(sql);
            if (phone_email.matches(patternPhone)){
                checkphone_email= checkDbData("Phone",phone_email);
            }else if (phone_email.matches(GmailPattern)){
                checkphone_email= checkDbData("Email",phone_email);
            }
            while (resultSet.next()) {
                String dbPassword = resultSet.getString("Password");
                return password.equals(dbPassword) && checkphone_email;//true
            }

        }catch (SQLException E){
            System.out.println(E.getLocalizedMessage());
            User.userpage();
        }
        return false;
    }//end checkUserLogIn

    public static String checkSignInData(String phone_email, String password) {
        ResultSet singleData = retrieveData(phone_email);

        if (singleData == null) {
            return null; // Return null if there was an error retrieving data
        }

        try {
            while (singleData.next()) {
                String phoneDb = singleData.getString("phone");
                String passwordDb = singleData.getString("password");
                String nameDb = singleData.getString("name");
                String emailDb = singleData.getString("Email");

                if ((phone_email.equals(phoneDb) || phone_email.equals(emailDb)) && password.equals(passwordDb)) {
                    return nameDb;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error processing result set: " + e.getLocalizedMessage());
            return null;
        }
        return null;
    }//end checkSignInData


    public static int dbaddnewbook(String title, String author, String pyear) {
        try {
            Connection connection = DriverManager.getConnection(url, dbuser, dbpassword);
            Statement statement = connection.createStatement();
            String query = String.format(
                    "INSERT INTO book (Author,Title,Publication_Year) VALUES ('%s', '%s', '%s')",
                    author, title, pyear
            );
           int success= statement.executeUpdate(query);
            return success; // 1 ok , 0 fail
        } catch (SQLException e) {
            System.out.println(e.getLocalizedMessage());
            return 0;
        }
    }//end dbnewbook



    public static void dbviewbook() {

        try (Connection connection = DriverManager.getConnection(url, dbuser, dbpassword);
             Statement statement = connection.createStatement()) {

            String query = "SELECT * FROM book ";
            ResultSet resultSet = statement.executeQuery(query);

            // Print header with appropriate formatting
            System.out.printf("%-10s %-40s %-30s %-20s %-12s%n", "Book_ID", "Title", "Author", "Publication_Year", "Availability");
            System.out.println("-----------------------------------------------------------------------------------------");

            while (resultSet.next()) {
                int bookId = resultSet.getInt("Book_Id");
                String title = resultSet.getString("Title");
                String author = resultSet.getString("Author");
                String publicationYear = resultSet.getString("Publication_Year");
                boolean availability = resultSet.getBoolean("Availability");

                // Print each row with appropriate formatting
                System.out.printf("%-10d %-40s %-30s %-20s %-12b%n", bookId, title, author, publicationYear, availability);
            }

        } catch (SQLException e) {
            System.out.println("SQL Error: " + e.getMessage());
        }
    }
//end dbviewbook


    public static ResultSet retrieveData(String phone_email) {
        Connection connection = null;
        Statement statement = null;
        ResultSet resultSet = null;
        try {
            connection = DriverManager.getConnection(url, dbuser, dbpassword);

            String query = "SELECT * FROM admin WHERE phone = '" + phone_email + "' OR Email = '" + phone_email + "'";
            statement = connection.createStatement();
            resultSet = statement.executeQuery(query);
        } catch (SQLException e) {
            System.out.println("Error retrieving data: " + e.getLocalizedMessage());
        }
        return resultSet;
    }//end retrieveData


    public static void dbavailablebook() {
        try {
            Connection connection = DriverManager.getConnection(url, dbuser, dbpassword);
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("select * from book where Availability is true"); // all column all row

            // Define column widths
            String headerFormat = "%-12s %-40s %-30s %-18s %-10s%n";
            String rowFormat = "%-12d %-40s %-30s %-18s %-10s%n";

            // Print the header
            System.out.print(String.format(headerFormat, "Book ID", "Title", "Author", "Publication_Year", " Availability\n"));

            // Process the result set
            while (resultSet.next()) {
                int bookId = resultSet.getInt("Book_Id");
                String title = resultSet.getString("Title");
                String author = resultSet.getString("Author");
                String publicationYear = resultSet.getString("Publication_Year");
                boolean availability = resultSet.getBoolean("Availability");

                // Print book details
                System.out.print(String.format(rowFormat, bookId, title, author, publicationYear, availability ? "true" : "false"));
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
//end Availablebook

    public static void dbsearchbookofAuthor(String inpsearchbook) {
        String sql = "SELECT * FROM book WHERE Author = '" + inpsearchbook + "'";
        try {
            Connection connection = DriverManager.getConnection(url, dbuser, dbpassword);
            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery(sql);

            boolean foundBook = false; // Flag to track if any book is found

            // Adjust column widths for better alignment
            String headerFormat = "%-12s %-40s %-30s %-18s %-12s%n";
            String rowFormat = "%-12d %-40s %-30s %-18s %-12s%n";

            // Process the result set
            while (rs.next()) {
                if (!foundBook) {
                    // Print table header
                    System.out.print(String.format(headerFormat, "Book ID", "Title", "Author", "Publication_Year", "Availability\n"));
                    foundBook = true; // At least one book is found
                }

                int bookId = rs.getInt("Book_Id");
                String title = rs.getString("Title");
                String author = rs.getString("Author");
                String publicationYear = rs.getString("Publication_Year");
                boolean availability = rs.getBoolean("Availability");

                // Print book details
                System.out.println(String.format(rowFormat, bookId, title, author, publicationYear, availability ? "true" : "false"));

                // Print availability status
                if (!availability) {

                    System.out.println("Note: This book is currently not available.");
                }
            }

            // Print message if no books were found
            if (!foundBook) {
                System.out.println();
                System.out.print("Sorry, there are no books by this author yet.");
                System.out.println();
            }

            // Close resources
            rs.close();
            statement.close();
            connection.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }//end  dbsearchbookofAuthor



    public static void dbsearchbookofTitle(String inpsearchbook) {
        String sql = "SELECT * FROM book WHERE Title = '" + inpsearchbook + "'";
        try {
            Connection connection = DriverManager.getConnection(url, dbuser, dbpassword);
            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery(sql);

            boolean foundBook = false; // Flag to track if any book is found
            String headerFormat = "%-12s %-30s %-30s %-30s %-15s%n";
            String rowFormat = "%-12d %-30s %-30s %-30s %-15s%n";

            // Process the result set
            while (rs.next()) {
                if (!foundBook) {
                    // Print table header
                    System.out.print(String.format(headerFormat,"Book ID","Title","Author","Publication_Year","Availability\n"));
                    foundBook = true; // At least one book is found
                }

                int bookId = rs.getInt("Book_Id");
                String title = rs.getString("Title");
                String author = rs.getString("Author");
                String publicationYear = rs.getString("Publication_Year");
                boolean availability = rs.getBoolean("Availability");

                // Print book details
                System.out.println(String.format(rowFormat,bookId, title, author,publicationYear,availability));

                // Print availability status
                if (!availability) {
                    System.out.println();
                    System.out.println("Note: This book is currently not available.");
                }
            }//end while

            // Print message if no books were found
            if (!foundBook) {
                System.out.println();
                System.out.print("Sorry, there are no books on this topic yet.");
                System.out.println();
            }

            // Close resources
            rs.close();
            statement.close();
            connection.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }//end dbsearchbookofTitle



    public static void Dbrentbook(int inprentbookid, String inpphone_email) {
        int memberId = 0;
        String member_name = "";
        String bookname = "";



        Connection connection = null;
        Statement statement = null;
        ResultSet resultSet = null;
        ResultSet bookResultSet = null;
        ResultSet availabilityResultSet = null;

        try {
            connection = DriverManager.getConnection(url, dbuser, dbpassword);
            statement = connection.createStatement();

            // Retrieve user data based on phone or email
            resultSet = UtilityDBUser.retrieveData(inpphone_email);
            if (!resultSet.next()) {
                System.out.println("User not found.");
                return;
            }
            memberId = resultSet.getInt("Member_Id");
            member_name = resultSet.getString("Name");

            // Check if the book exists
            bookResultSet = statement.executeQuery("SELECT Title FROM book WHERE Book_Id=" + inprentbookid);
            if (!bookResultSet.next()) {
                System.out.println("This book has no ID yet.");
                return;
            }
            bookname = bookResultSet.getString("Title");

            // Check if the book is available
            availabilityResultSet = statement.executeQuery("SELECT Availability FROM book WHERE Book_Id=" + inprentbookid);
            if (availabilityResultSet.next()) {
                boolean isAvailable = availabilityResultSet.getBoolean("Availability");
                if (!isAvailable) {
                    System.out.println("The book is currently unavailable.");
                    return;
                }
            } else {
                System.out.println("Error checking book availability.");
                return;
            }

            // Set the borrowing dates
            Date borrowDate = new Date();
            Date dueDate = new Date(borrowDate.getTime() + (1000 * 60 * 60 * 24 * 7)); // Example due date one week later
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String borrowDateStr = sdf.format(borrowDate);
            String dueDateStr = sdf.format(dueDate);

            // Insert rent record into borrowing table
            String insertSql = String.format(
                    "INSERT INTO borrowing (Member_Id, Book_Id, BorrowDate, DueDate, Renter_Name) VALUES (%d, %d, '%s', '%s', '%s')",
                    memberId, inprentbookid, borrowDateStr, dueDateStr, member_name
            );
            statement.executeUpdate(insertSql);

            // Update book availability in Book table
            String updateSql = String.format(
                    "UPDATE Book SET Availability = false WHERE Book_Id = %d",
                    inprentbookid
            );
            statement.executeUpdate(updateSql);

            System.out.println("You have successfully rented **" + bookname + "** book\nDue date is " + dueDateStr);

        } catch (SQLException e) {
            System.out.println("An error occurred: " + e.getMessage());
        } finally {
            // Clean up resources
            try {
                if (resultSet != null) resultSet.close();
                if (bookResultSet != null) bookResultSet.close();
                if (availabilityResultSet != null) availabilityResultSet.close();
                if (statement != null) statement.close();
                if (connection != null) connection.close();
            } catch (SQLException e) {
                System.out.println("An error occurred during cleanup: " + e.getMessage());
            }
        }
    }
//end  Dbrentbook



    public static void dbupdateAuthorofbook(int upbookid, String Authorname) {
        // Escape single quotes in the Authorname to prevent SQL injection
        String safeAuthorName = Authorname.replace("'", "''");

        // Create the SQL update query with proper quoting
        String updateAuthorQuery = String.format(
                "UPDATE book SET Author = '%s' WHERE Book_Id = %d",
                safeAuthorName, upbookid
        );

        try (Connection connection = DriverManager.getConnection(url, dbuser, dbpassword);
             Statement statement = connection.createStatement()) {

            // Execute the update
            int up = statement.executeUpdate(updateAuthorQuery);
            if (up > 0) {
                System.out.println("Correction successful");
            } else {
                System.out.println("Correction failed");
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
//end dbupdateAuthorofbook


    public static void dbupdateTitleofbook(int upbookid, String Title) {
        // Escape single quotes in the Title to prevent SQL injection
        String safeTitle = Title.replace("'", "''");

        // Create the SQL update query with proper quoting
        String updateTitleQuery = String.format(
                "UPDATE book SET Title = '%s' WHERE Book_Id = %d",
                safeTitle, upbookid
        );

        try (Connection connection = DriverManager.getConnection(url, dbuser, dbpassword);
             Statement statement = connection.createStatement()) {

            // Execute the update
            int up = statement.executeUpdate(updateTitleQuery);
            if (up > 0) {
                System.out.println("Correction successful");
            } else {
                System.out.println("Correction failed");
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }//end dbupdateTitleofbook


    public static void dbupdatePublicationYearofbook(int upbookid, String PublicationYear) {
        // Escape single quotes in the PublicationYear to prevent SQL injection
        String safePublicationYear = PublicationYear.replace("'", "''");

        // Create the SQL update query with proper quoting
        String updatePublicationYearQuery = String.format(
                "UPDATE book SET Publication_Year = '%s' WHERE Book_Id = %d",
                safePublicationYear, upbookid
        );

        try (Connection connection = DriverManager.getConnection(url, dbuser, dbpassword);
             Statement statement = connection.createStatement()) {

            // Execute the update
            int up = statement.executeUpdate(updatePublicationYearQuery);
            if (up > 0) {
                System.out.println("Correction successful");
            } else {
                System.out.println("Correction failed");
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }//end dbupdatePublicatioofbook


    public static void  dbreturnbook(int returnbookid,int returnerid){

        try {
            Connection connection = DriverManager.getConnection(url, dbuser, dbpassword);
            Statement statement = connection.createStatement();

            Date ReturnDate = new Date();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String ReturnDateStr = sdf.format(ReturnDate);

            int rowsUpdated = statement.executeUpdate(String.format(
                    "UPDATE borrowing SET ReturnDate = '%s' WHERE ReturnDate IS NULL AND Book_Id = %d AND Member_Id = %d",
                    ReturnDateStr, returnbookid, returnerid
            ));

            if (rowsUpdated>0) {
                String updateborrowSql = String.format(
                        "UPDATE book SET Availability = true WHERE Book_id = %d",
                        returnbookid
                );

                statement.executeUpdate(updateborrowSql);

                System.out.println("Book returned successfully.");
            } else {
                System.out.println("No matching rental found to return.");
            }


        }catch (SQLException E){
            System.out.print(E.getMessage());

        }
    }//end return book


    public static void dbviewviewbackbookborrow(String phone_email) {
        int member_id = 0;
        Connection connection = null;
        Statement retrieveStatement = null;
        Statement borrowingStatement = null;
        Statement bookStatement = null;
        ResultSet retrieveResultSet = null;
        ResultSet borrowingResultSet = null;
        ResultSet bookResultSet = null;

        try {
            connection = DriverManager.getConnection(url, dbuser, dbpassword);

            retrieveStatement = connection.createStatement();
            retrieveResultSet=UtilityDBUser.retrieveData(phone_email);

            if (retrieveResultSet.next()) {
                member_id = retrieveResultSet.getInt("Member_Id");
            } else {
                System.out.println("No member found with the provided phone/email.");
                return;
            }

            //  to retrieve book IDs borrowed by the member
            String borrowingQuery = "SELECT Book_Id FROM borrowing WHERE Member_Id = " + member_id + " AND ReturnDate IS NULL";
            borrowingStatement = connection.createStatement();
            borrowingResultSet = borrowingStatement.executeQuery(borrowingQuery);

            if (!borrowingResultSet.next()) {
                System.out.println("You have no borrowed books.");
                return;
            }
            System.out.println("Book ID\t\t\t\tTitle\t\t\t\t\t\tAuthor\t\t\t\t\t\tPublication Year\n");

            // Retrieve and display details of each borrowed book
            do {
                int bookId = borrowingResultSet.getInt("Book_Id");

                //  to retrieve book details
                String bookQuery = "SELECT * FROM book WHERE Book_Id = " + bookId;
                bookStatement = connection.createStatement();
                bookResultSet = bookStatement.executeQuery(bookQuery);

                if (bookResultSet.next()) {
                    // Print book details
                    System.out.print(bookResultSet.getInt("Book_Id") + "\t\t\t\t\t" +
                            bookResultSet.getString("Title") + "\t\t\t\t\t" +
                            bookResultSet.getString("Author") + "\t\t\t\t\t\t" +
                            bookResultSet.getString("Publication_Year"));
                    // Add other fields as needed
                    System.out.println();
                } else {
                    System.out.println("Book details not found for Book ID: " + bookId);
                }

            } while (borrowingResultSet.next());

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        } finally {
            // Close resources in reverse order of their creation
            try {
                if (bookResultSet != null) bookResultSet.close();
                if (bookStatement != null) bookStatement.close();
                if (borrowingResultSet != null) borrowingResultSet.close();
                if (borrowingStatement != null) borrowingStatement.close();
                if (retrieveResultSet != null) retrieveResultSet.close();
                if (retrieveStatement != null) retrieveStatement.close();
                if (connection != null) connection.close();
            } catch (SQLException e) {
                System.out.println("Error closing resources: " + e.getMessage());
            }
        }
    }//end  dbviewrentbook


    public static void dbextendbookreturn(String phone_email) {
        System.out.println("Enter book ID to extend return date:");
        int bookId = new Scanner(System.in).nextInt();

        Connection connection = null;
        Statement statement = null;
        ResultSet rs = null;

        try {
            connection = DriverManager.getConnection(url, dbuser, dbpassword);
            statement = connection.createStatement();


            String fetchDueDateSql = String.format(
                    "SELECT DueDate FROM borrowing WHERE Book_id = %d AND ReturnDate IS NULL",
                    bookId
            );

            rs = statement.executeQuery(fetchDueDateSql);

            if (rs.next()) {
                Date currentDueDate = rs.getDate("DueDate");

                // Calculate new due date by adding 1 week to DueDate
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(currentDueDate);
                calendar.add(Calendar.DAY_OF_MONTH, 7);
                Date newDueDate = new Date(calendar.getTimeInMillis());

                // Format the newDueDate to 'yyyy-MM-dd' format
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                String newDueDateStr = sdf.format(newDueDate);

                // Update the borrowing table with the new DueDate
                String updateDueDateSql = String.format(
                        "UPDATE borrowing SET DueDate = '%s' WHERE Book_id = %d AND ReturnDate IS NULL",
                        newDueDateStr, // New due date
                        bookId
                );

                int rowsUpdated = statement.executeUpdate(updateDueDateSql);
                if (rowsUpdated > 0) {
                    System.out.println("Due date extended successfully to " + newDueDateStr);
                } else {
                    System.out.println("Failed to extend due date.");
                }
            } else {
                System.out.println("No matching rental found or book already returned.");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        } finally {
            // Close resources
            try {
                if (rs != null) rs.close();
                if (statement != null) statement.close();
                if (connection != null) connection.close();
            } catch (SQLException e) {
                System.out.println("Error closing resources: " + e.getMessage());
            }
        }}//end

    public static void dbdeletebook(int deleteId) {
        Connection connection = null;
        Statement statement = null;
        try {
            connection = DriverManager.getConnection(url, dbuser, dbpassword);
            statement = connection.createStatement();

            String deleteBookSql = String.format("DELETE FROM book WHERE Book_Id = %d", deleteId);
            int rowsAffectedBook = statement.executeUpdate(deleteBookSql);

            // Check if any row was affected in the book table
            if (rowsAffectedBook > 0) {
                System.out.println("Successful Delete");
            } else {
                System.out.println("No book found with ID: " + deleteId);
            }

        } catch (SQLException e) {
            // Print SQL exception details
            System.err.println("SQL Exception: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Ensure resources are closed
            try {
                if (statement != null) statement.close();
                if (connection != null) connection.close();
            } catch (SQLException e) {
                System.out.print(e.getMessage());
            }
        }
    }//end dbdeletebook

    public static void dbviewlistofbookrenters() {
        String queryBorrowing = "SELECT DISTINCT(Member_Id) FROM borrowing";

        try (Connection connection = DriverManager.getConnection(url, dbuser, dbpassword);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(queryBorrowing)) {

            boolean hasBorrowers = false;

            // Use String.format to align columns
            String headerFormat = "%-12s %-30s %-30s %-30s %-15s%n";
            String rowFormat = "%-12d %-30s %-30s %-30s %-15s%n";

            // Iterate over all borrower records
            while (resultSet.next()) {
                int memberId = resultSet.getInt("Member_Id");
                String queryMember = "SELECT * FROM member WHERE Member_Id = " + memberId;

                try (Statement memberStatement = connection.createStatement();
                     ResultSet memberResultSet = memberStatement.executeQuery(queryMember)) {

                    if (memberResultSet.next()) {
                        if (!hasBorrowers) {
                            // Print header if there are results
                            System.out.print(String.format(headerFormat,
                                    "Member_Id", "Name", "Email", "Address", "Phone"));
                            hasBorrowers = true;
                        }
                        // Print member data
                        System.out.print(String.format(rowFormat,
                                memberResultSet.getInt("Member_Id"),
                                memberResultSet.getString("Name"),
                                memberResultSet.getString("Email"),
                                memberResultSet.getString("Address"),
                                memberResultSet.getString("Phone")));
                    }
                }
            }

            if (!hasBorrowers) {
                System.out.print("No people have borrowed books.\n");
            }

        } catch (SQLException e) {
            System.out.print("Database error: " + e.getMessage());
        }
    }

//end dbviewlistofbookrenters
public static void dbviewlistofpeopletoreturnbook() {
    String queryBorrowing = "SELECT DISTINCT Member_Id FROM borrowing WHERE ReturnDate IS NULL";

    try (Connection connection = DriverManager.getConnection(url, dbuser, dbpassword);
         Statement statement = connection.createStatement();
         ResultSet resultSet = statement.executeQuery(queryBorrowing)) {

        boolean returngive = false;

        // Define format strings for header and rows
        String headerFormat = "%-12s %-30s %-30s %-30s %-15s%n";
        String rowFormat = "%-12d %-30s %-30s %-30s %-15s%n";

        // Check if there are any results before printing the header
        while (resultSet.next()) {
            int memberId = resultSet.getInt("Member_Id");
            String queryMember = "SELECT * FROM member WHERE Member_Id = " + memberId;

            try (Statement memberStatement = connection.createStatement();
                 ResultSet memberResultSet = memberStatement.executeQuery(queryMember)) {

                if (memberResultSet.next()) {
                    if (!returngive) {
                        // Print header if there are results
                        System.out.print(String.format(headerFormat,
                                "Member_Id", "Name", "Email", "Address", "Phone"));
                        returngive = true;
                    }
                    // Print member data
                    System.out.print(String.format(rowFormat,
                            memberResultSet.getInt("Member_Id"),
                            memberResultSet.getString("Name"),
                            memberResultSet.getString("Email"),
                            memberResultSet.getString("Address"),
                            memberResultSet.getString("Phone")));
                }
            }
        }

        if (!returngive) {
            System.out.print("There is no one left to return the book.\n");
        }

    } catch (SQLException e) {
        System.out.print("Database error: " + e.getMessage());
    }
}


}


