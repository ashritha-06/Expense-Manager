import java.sql.*;
import java.util.Scanner;
public class Main{

    private static final String URL = "jdbc:oracle:thin:@localhost:1521/XEPDB1";
    private static final String USER = "expense_user";
    private static final String PASS = "exp123";

    public static void main(String[] args) {
        try(Connection conn=DriverManager.getConnection(URL,USER,PASS);
            Scanner sc=new Scanner(System.in)){
                System.out.println("connected to Oracle Database");
                boolean running=true;

                while(running){
                    System.out.println("\n=== Expense Manager===");
                    System.out.println("1.View Categories");
                    System.out.println("2. View Expenses");
                    System.out.println("3. Add Expense");
                    System.out.println("4. Update Expense");
                    System.out.println("5. Delete Expense");
                    System.out.println("6. Summarize by Category");
                    System.out.println("7. Summarize by Month");
                    System.out.println("8. Exit");
                    System.out.print("Choose an option: ");
                    int choice = sc.nextInt();

                    switch(choice){
                        case 1 -> viewCategories(conn);
                        case 2 -> viewExpenses(conn);
                        case 3 -> addExpense(conn, sc);
                        case 4 -> updateExpense(conn, sc);
                        case 5 -> deleteExpense(conn, sc);
                        case 6 -> summarizeByCategory(conn);
                        case 7 -> summarizeByMonth(conn);
                        case 8 -> {
                            running=false;
                            System.out.println("Exiting");
                        }
                        default -> System.out.println("Invalid choice. Try again");
                    }
                }

            }catch (SQLException e) {
            System.out.println("Database error:");
            e.printStackTrace();
            }
    }
    private static void viewCategories(Connection conn) throws SQLException {
        Statement stmt=null;
        ResultSet rs=null;
        try{
            stmt=conn.createStatement();
            rs=stmt.executeQuery("SELECT * FROM categories");
            System.out.println("\n Category ID | Category Name");
            while(rs.next()){
                System.out.println(rs.getInt("category_id")+ " | "+rs.getString("category_name"));
            }
        } finally{
            if(rs!=null) rs.close();
            if(stmt!=null) stmt.close();
        }
        
    }
    private static void viewExpenses(Connection conn) throws SQLException{
        Statement stmt=null;
        ResultSet rs=null;
        try{
            stmt=conn.createStatement();
            String sql="SELECT e.expense_id, e.expense_date, c.category_name, e.amount, e.description "+
                       "FROM expenses e JOIN categories c ON e.category_id = c.category_id";
            rs=stmt.executeQuery(sql);
            System.out.println( "\n ID | Date | Category | Amount | Description");
            while(rs.next()){
                System.out.println(rs.getInt("expense_id") + " | " +
                rs.getDate("expense_date") + " | " +
                rs.getString("category_name") + " | "+
                rs.getDouble("amount") + " | " +
                rs.getString("description"));
            }
        }finally{
            if(rs!=null) rs.close();
            if(stmt!=null) stmt.close();
        }
    }
    private static void addExpense(Connection conn, Scanner sc) throws SQLException{
        PreparedStatement ptsmt=null;
        try{
            System.out.println("enter the category Id :");
            int categoryID= sc.nextInt();
            sc.nextLine();
            System.out.println("enter the amount :");
            Double amount=sc.nextDouble();
            sc.nextLine();
            System.out.println("enter the description :");
            String desc= sc.nextLine();
            String sql = "INSERT INTO expenses (expense_date, category_id, amount, description) VALUES (SYSDATE,?, ?, ?)";
            ptsmt= conn.prepareStatement(sql);
            ptsmt.setInt(1,categoryID);
            ptsmt.setDouble(2,amount);
            ptsmt.setString(3,desc);
            int rows = ptsmt.executeUpdate();
            System.out.println(rows + " expense added!");
        } finally{
            if(ptsmt!=null) ptsmt.close();
        }


    }
    private static void updateExpense(Connection conn, Scanner scanner) throws SQLException {
        PreparedStatement pstmt = null;
        try {
            System.out.print("Expense ID to update: ");
            int id = scanner.nextInt();
            scanner.nextLine();
            System.out.print("New amount: ");
            double amount = scanner.nextDouble();
            scanner.nextLine();
            System.out.print("New description: ");
            String desc = scanner.nextLine();

            String sql = "UPDATE expenses SET amount = ?, description = ? WHERE expense_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setDouble(1, amount);
            pstmt.setString(2, desc);
            pstmt.setInt(3, id);

            int rows = pstmt.executeUpdate();
            System.out.println(rows + " expense updated!");
        } finally {
            if (pstmt != null) pstmt.close();
        }
    }
    private static void deleteExpense(Connection conn, Scanner sc) throws SQLException{
        PreparedStatement pstmt= null;
        try{
            System.out.println("enter id to be deleted");
            int id=sc.nextInt();
            sc.nextLine();
            String sql="DELETE FROM expenses WHERE expense_id = ?";
            pstmt=conn.prepareStatement(sql);
            pstmt.setInt(1,id);
            int row=pstmt.executeUpdate();
            System.out.println(row + " expense deleted");

        }finally{
            if(pstmt!=null) pstmt.close();
        }
    }
    private static void summarizeByCategory(Connection conn) throws SQLException{
        ResultSet rs=null;
        Statement stmt=null;
        try{
            stmt=conn.createStatement();
            String sql="SELECT c.category_name, SUM(e.amount) AS total "+
            "FROM categories c JOIN  expenses e ON c.category_id = e.category_id" +
            " GROUP BY c.category_name";
            rs=stmt.executeQuery(sql);
            System.out.println("Category" + " | " + "amount");
            while(rs.next()){
                System.out.println(rs.getString("category_name")+ " | " + rs.getDouble("amount"));
            }

        }finally{
            if(rs!=null) rs.close();
            if(stmt!=null) stmt.close();
        }
    }

    private static void summarizeByMonth(Connection conn) throws SQLException{
        ResultSet rs=null;
        Statement stmt=null;
        try{
            stmt=conn.createStatement();
            String sql="SELECT TO_CHAR(expense_date, 'YYYY-MM') AS month, SUM(amount) AS Total " +
            "FROM expenses GROUP BY TO_CHAR(expense_date, 'YYYY-MM') ORDER BY month";
            rs=stmt.executeQuery(sql);
            System.out.println("MONTH " + " | " + " TOTAL ");
            while(rs.next()){
                System.out.println(rs.getString("month") + " | "+ rs.getDouble("Total"));
            }

        } finally{
            if(rs!=null) rs.close();
            if(stmt!=null) stmt.close();
        }
    }

}