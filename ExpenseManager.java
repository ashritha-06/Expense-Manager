import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.*;
//import java.time.LocalDate;

public class ExpenseManager extends Application {

    private static final String URL = "jdbc:oracle:thin:@localhost:1521/XEPDB1";
    private static final String USER = "expense_user";
    private static final String PASS = "exp123";

    private Connection conn;
    private TextArea output;

    public static void main(String[] args) {
        launch();
    }

    @Override
    public void start(Stage stage) {
        try {
            conn = DriverManager.getConnection(URL, USER, PASS);
        } catch (Exception e) {
            showError("DB Connection failed: " + e.getMessage());
            return;
        }

        output = new TextArea();
        output.setPrefHeight(400);
        Button b1 = new Button("View Categories");
        Button b2 = new Button("View Expenses");
        Button b3 = new Button("Add Expense");
        Button b4 = new Button("Update Expense");
        Button b5 = new Button("Delete Expense");
        Button b6 = new Button("Summarize by Category");
        Button b7 = new Button("Summarize by Month");

        b1.setOnAction(e -> viewCategoriesFX());
        b2.setOnAction(e -> viewExpensesFX());
        b3.setOnAction(e -> showAddExpenseForm());
        b4.setOnAction(e -> showUpdateExpenseForm());
        b5.setOnAction(e -> showDeleteExpenseForm());
        b6.setOnAction(e -> summarizeByCategoryFX());
        b7.setOnAction(e -> summarizeByMonthFX());

        VBox menu = new VBox(10, b1, b2, b3, b4, b5, b6, b7);
        menu.setPadding(new Insets(10));
        menu.setPrefWidth(200);

        BorderPane root = new BorderPane();
        root.setLeft(menu);
        root.setCenter(output);

        stage.setScene(new Scene(root, 900, 500));
        stage.setTitle("Expense Manager - JavaFX");
        stage.show();
    }

    // -----------------------------------------
    // VIEW CATEGORIES (uses your SQL)
    // -----------------------------------------
    private void viewCategoriesFX() {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM categories")) {

            output.clear();
            output.appendText("Category ID | Category Name\n");

            while (rs.next()) {
                output.appendText(rs.getInt("category_id") + " | " +
                        rs.getString("category_name") + "\n");
            }

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    // VIEW EXPENSES
    private void viewExpensesFX() {
        String sql = """
                SELECT e.expense_id, e.expense_date, c.category_name, e.amount, e.description
                FROM expenses e JOIN categories c ON e.category_id = c.category_id
                """;

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            output.clear();
            output.appendText("ID | Date | Category | Amount | Description\n");

            while (rs.next()) {
                output.appendText(
                        rs.getInt("expense_id") + " | " +
                        rs.getDate("expense_date") + " | " +
                        rs.getString("category_name") + " | " +
                        rs.getDouble("amount") + " | " +
                        rs.getString("description") + "\n"
                );
            }

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    // -----------------------------------------
    // ADD EXPENSE (GUI)
    // -----------------------------------------
    private void showAddExpenseForm() {
        Stage s = new Stage();
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));

        TextField category = new TextField();
        category.setPromptText("Category ID");

        TextField amount = new TextField();
        amount.setPromptText("Amount");

        TextField desc = new TextField();
        desc.setPromptText("Description");

        Button submit = new Button("Add");

        submit.setOnAction(e -> {
            try {
                String sql = "INSERT INTO expenses (expense_date, category_id, amount, description) VALUES (SYSDATE, ?, ?, ?)";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, Integer.parseInt(category.getText()));
                ps.setDouble(2, Double.parseDouble(amount.getText()));
                ps.setString(3, desc.getText());
                ps.executeUpdate();

                output.appendText("\nExpense Added Successfully!\n");
                s.close();
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        box.getChildren().addAll(category, amount, desc, submit);
        s.setScene(new Scene(box, 300, 200));
        s.setTitle("Add Expense");
        s.show();
    }

    // -----------------------------------------
    // UPDATE EXPENSE
    // -----------------------------------------
    private void showUpdateExpenseForm() {
        Stage s = new Stage();
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));

        TextField id = new TextField();
        id.setPromptText("Expense ID");

        TextField amount = new TextField();
        amount.setPromptText("New Amount");

        TextField desc = new TextField();
        desc.setPromptText("New Description");

        Button submit = new Button("Update");

        submit.setOnAction(e -> {
            try {
                String sql = "UPDATE expenses SET amount=?, description=? WHERE expense_id=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setDouble(1, Double.parseDouble(amount.getText()));
                ps.setString(2, desc.getText());
                ps.setInt(3, Integer.parseInt(id.getText()));

                ps.executeUpdate();
                output.appendText("Updated!\n");
                s.close();

            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        box.getChildren().addAll(id, amount, desc, submit);
        s.setScene(new Scene(box, 300, 200));
        s.setTitle("Update Expense");
        s.show();
    }

    // -----------------------------------------
    // DELETE EXPENSE
    // -----------------------------------------
    private void showDeleteExpenseForm() {
        Stage s = new Stage();
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));

        TextField id = new TextField();
        id.setPromptText("Expense ID");

        Button submit = new Button("Delete");

        submit.setOnAction(e -> {
            try {
                String sql = "DELETE FROM expenses WHERE expense_id=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, Integer.parseInt(id.getText()));
                ps.executeUpdate();

                output.appendText("Deleted.\n");
                s.close();
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        box.getChildren().addAll(id, submit);
        s.setScene(new Scene(box, 300, 150));
        s.setTitle("Delete Expense");
        s.show();
    }

    // -----------------------------------------
    // SUMMARY BY CATEGORY
    // -----------------------------------------
    private void summarizeByCategoryFX() {
        String sql = """
                SELECT c.category_name, SUM(e.amount) AS total
                FROM categories c JOIN expenses e
                ON c.category_id = e.category_id
                GROUP BY c.category_name
                """;

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            output.clear();
            output.appendText("Category | Total\n");

            while (rs.next()) {
                output.appendText(
                        rs.getString("category_name") + " | " +
                        rs.getDouble("total") + "\n"
                );
            }

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    // SUMMARY BY MONTH
    private void summarizeByMonthFX() {
        String sql = """
                SELECT TO_CHAR(expense_date,'YYYY-MM') AS month, SUM(amount) AS total
                FROM expenses
                GROUP BY TO_CHAR(expense_date,'YYYY-MM')
                ORDER BY 1
                """;

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            output.clear();
            output.appendText("Month | Total\n");

            while (rs.next()) {
                output.appendText(
                        rs.getString("month") + " | " +
                        rs.getDouble("total") + "\n"
                );
            }

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    // ERROR POPUP
    private void showError(String message) {
        Alert a = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        a.show();
    }
}
