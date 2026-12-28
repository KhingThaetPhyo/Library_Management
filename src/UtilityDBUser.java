import java.sql.*;

public class UtilityDBUser {

    static String url = "jdbc:mysql://localhost:3306/librarymanagementsystem";
    static String dbuser = "root";
    static String dbpassword = "";

    private static String patternPhone = "^09\\d{9}$";
    private static String GmailPattern = "^[a-zA-Z0-9._%+-]+@gmail\\.com$";

    private static boolean checkDbData(String column, String inputData) {
        try {
            Connection connection = DriverManager.getConnection(url, dbuser, dbpassword);
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("select * from member;");//all column all row

            String dbData="";
            while (resultSet.next()) {//each row all column
                //Data type Inversion
                if (column.equals("Name") || column.equals("Password") || column.equals("Address") || column.equals("Phone") ||column.equals("Email")) {
                    dbData = resultSet.getString(column);//

                }

                if (dbData.equals(inputData)) {
                    return true;
                }
            }//end while
            return false;// inputdata not equal dbdata
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static boolean checkPhNumber(String inpPhone) {
        return checkDbData("Phone", inpPhone);
    }

    public static boolean registerUser(String name, String password, String address, String phone,String email) {
        try {
            Connection connection = DriverManager.getConnection(url, dbuser, dbpassword);
            Statement statement = connection.createStatement();
            String query = String.format(
                    "INSERT INTO member (Name, Password, Address, Phone,Email) VALUES ('%s', '%s', '%s', '%s','%s')",
                    name, password, address, phone,email
            );
            statement.executeUpdate(query);
            return true; // 1 ok , 0 fail
        } catch (SQLException e) {
            System.out.println(e.getLocalizedMessage());
            return false;
        }
    }


    public static boolean checkUserLogIn(String phone_email, String password) {

        boolean checkphone_email = false;
//        if (!checkPhNumber(phone))
//          return false;
//        boolean checkphnum=checkPhNumber(phone);
        String sql="select * from member where Phone like'%"+phone_email+"%' or Email like'%"+phone_email+"%'";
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

    public static ResultSet retrieveData(String phone_email) {
        String sql="select * from member where Phone like'%"+phone_email+"%' or Email like'%"+phone_email+"%'";
        try {
            Connection connection = DriverManager.getConnection(url, dbuser, dbpassword);
            Statement statement = connection.createStatement();
            ResultSet resultSet=statement.executeQuery(sql);
            return resultSet;//resultset return
        } catch (SQLException e) {
            System.out.println(e.getLocalizedMessage());
            return null;
        }
    }//end retrieveData

    public static String checkSignInData(String phone_email, String password) {
        ResultSet singleData ;
        if (phone_email.matches(patternPhone)){
            singleData = retrieveData(phone_email);
        }else {
            singleData = retrieveData(phone_email);
        }

        while (true) {
            try {
                if (!singleData.next())
                    return null;
                else {
                    String phoneDb = singleData.getString("phone");
                    String passwordDb = singleData.getString("password");
                    String nameDb = singleData.getString("name");
                    String emailDb=singleData.getString("Email");

                    if ((phone_email.equals(phoneDb) || phone_email.equals(emailDb) ) && password.equals(passwordDb))
                        return nameDb;
                }
            } catch (SQLException e) {
                System.out.println(e.getLocalizedMessage());
                return null;
            }
        }
    }

  public static boolean checkemail(String inpemail){
       return checkDbData("Email",inpemail);
  }
}
