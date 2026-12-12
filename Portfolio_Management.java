import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;


public class Portfolio_Management {
    // Change these settings to match your PostgreSQL database.
    private static final String URL = "jdbc:postgresql://localhost:5432/portfolioManagement";
    private static final String USER = "postgres";
    private static final String PASSWORD = "";

    
    private Connection db;
    private JFrame frame;
    private JTabbedPane tabs;
    private JTable portfolioTable;
    private JTable stockTable;
    private JTable txTable;


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Portfolio_Management().start());
    }
   
    private void start() {
        try {
            db = DriverManager.getConnection(URL, USER, PASSWORD);
            frame = new JFrame("Portfolio Management Database");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(950, 600);
            frame.setLocationRelativeTo(null);
            frame.setLayout(new BorderLayout(8, 8));

            JLabel title = new JLabel("Stock Portfolio Management Database");
            title.setFont(new Font("SansSerif", Font.BOLD, 24));
            title.setBorder(BorderFactory.createEmptyBorder(12, 14, 4, 14));
            frame.add(title, BorderLayout.NORTH);

            tabs = new JTabbedPane();
            tabs.addTab("Main Menu", mainMenuTab());
            tabs.addTab("Users", usersTab(true));
            tabs.addTab("Investment Goal", investmentGoal());
            tabs.addTab("Portfolios", portfoliosTab());
            tabs.addTab("Stocks", stocksTab());
            tabs.addTab("Stock Sectors", sectorTab());
            tabs.addTab("Transactions", transactionsTab());
            frame.add(tabs, BorderLayout.CENTER);

            JLabel status = new JLabel("Connected to " + URL);
            status.setBorder(BorderFactory.createEmptyBorder(4, 14, 10, 14));
            frame.add(status, BorderLayout.SOUTH);

            frame.setVisible(true);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Could not connect to PostgreSQL:\n" + e.getMessage()
                + "\n\nCheck the connection settings at the top of Portfolio_Management.java.",
                "Connection error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
    
    private JPanel mainMenuTab() {
        JPanel p = basePanel();

        JPanel buttons = new JPanel(new GridLayout(0, 2, 10, 10));
        JButton createUser = new JButton("Create User");
        JButton deleteUser = new JButton("Delete User");

        JButton createGoal = new JButton("Create Investment Goal");
        JButton updateGoal = new JButton("Update Investment Goal");
        JButton deleteGoal = new JButton("Delete Investment Goal");

        JButton createPortfolio = new JButton("Create Portfolio");
        JButton updatePortfolio = new JButton("Update Portfolio");
        JButton deletePortfolio = new JButton("Delete Portfolio");

        JButton addStock = new JButton("Add Stock");
        JButton updateStockPrice = new JButton("Update Stock Price");
        JButton addTransaction = new JButton("New Transaction (BUY/SELL)");
        JButton updateTransaction = new JButton("Update Transaction");
        JButton risk = new JButton("Risk Alert (>50% Loss)");

        buttons.add(createUser);
        buttons.add(deleteUser);

        buttons.add(createGoal);
        buttons.add(updateGoal);
        buttons.add(deleteGoal);

        buttons.add(createPortfolio);
        buttons.add(updatePortfolio);
        buttons.add(deletePortfolio);

        buttons.add(addStock);
        buttons.add(updateStockPrice);
        buttons.add(addTransaction);
        buttons.add(updateTransaction);
        buttons.add(risk);

        createUser.addActionListener(e -> createUserInfo());
        deleteUser.addActionListener(e -> { tabs.setSelectedIndex(1); message("Select a user in the Users tab and click Delete."); });
        createGoal.addActionListener(e -> createGoal());
        updateGoal.addActionListener(e -> { tabs.setSelectedIndex(2); message("Select a goal and click Update."); });
        deleteGoal.addActionListener(e -> { tabs.setSelectedIndex(2); message("Select a goal and click Delete."); });
        createPortfolio.addActionListener(e -> createPortfolio());
        updatePortfolio.addActionListener(e -> { tabs.setSelectedIndex(3); message("Select a portfolio and click Update."); });
        deletePortfolio.addActionListener(e -> { tabs.setSelectedIndex(3); message("Select a portfolio and click Delete."); });
        addStock.addActionListener(e -> addStock());
        updateStockPrice.addActionListener(e -> { tabs.setSelectedIndex(4); message("Select a stock and click Update Price."); });
        addTransaction.addActionListener(e -> addTransaction());
        updateTransaction.addActionListener(e -> { tabs.setSelectedIndex(6); message("Select a transaction and click Update."); });
        risk.addActionListener(e -> riskAlert());

        p.add(new JLabel("Select an action below:"), BorderLayout.NORTH);
        p.add(buttons, BorderLayout.CENTER);
        return p;
    }


    private void createUserInfo() {
    
        JTextField idField = new JTextField();
        JTextField pwField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField firstField = new JTextField();
        JTextField lastField = new JTextField();


        JPanel panel = new JPanel(new GridLayout(1, 2, 6, 6));
        panel.add(new JLabel("User ID:"));
        panel.add(idField);
        panel.add(new JLabel("Password:"));
        panel.add(pwField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("First name:"));
        panel.add(firstField);
        panel.add(new JLabel("Last name:"));
        panel.add(lastField);


        int ok = JOptionPane.showConfirmDialog(frame, panel, "Create User", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;


        String id = idField.getText().trim();
        String pw = pwField.getText();
        String email = emailField.getText().trim();
        String first = firstField.getText().trim();
        String last = lastField.getText().trim();


        if (!id.matches("[A-Za-z0-9]+")) {
            message("user_id: only letters and numbers allowed.");
            return;
        }
        if (!pw.matches("[A-Za-z0-9!@#$%&]+")) {
            message("password: only letters, numbers, and !@#$%& allowed.");
            return;
        }
        if (!email.matches("[A-Za-z0-9_.@]+")) {
            message("email: only letters, numbers, and _ . @ allowed.");
            return;
        }
        if (!first.matches("[A-Za-z]+") || !last.matches("[A-Za-z]+")) {
            message("first name and last name: only letters allowed.");
            return;
        }


        try {
            PreparedStatement check = db.prepareStatement(
                "SELECT 1 FROM users WHERE user_id = ? OR password = ? OR email = ?");
            check.setString(1, id);
            check.setString(2, pw);
            check.setString(3, email);
            ResultSet rs = check.executeQuery();
            if (rs.next()) {
                message("Duplicate user_id, password, or email is not allowed.");
                rs.close();
                check.close();
                return;
            }
            rs.close();
            check.close();


            PreparedStatement ps = db.prepareStatement(
                "INSERT INTO users (user_id, password, email, first_name, last_name) VALUES (?, ?, ?, ?, ?)");
            ps.setString(1, id);
            ps.setString(2, pw);
            ps.setString(3, email);
            ps.setString(4, first);
            ps.setString(5, last);
            ps.executeUpdate();
            ps.close();


        message("User added!");
        } catch (SQLException e) {
            sqlError(e);
        }
    }

    private void deleteUser(String userID, String firstName, String lastName) {
        JTextField userIDField = new JTextField(userID);
        JTextField firstNameField = new JTextField(firstName);
        JTextField lastNameField = new JTextField(lastName);


        JPanel panel = new JPanel(new GridLayout(3, 2, 6, 6));


        panel.add(new JLabel("User ID:"));
        panel.add(userIDField);
        panel.add(new JLabel("User's first name':"));
        panel.add(firstNameField);
        panel.add(new JLabel("User's last name:"));
        panel.add(lastNameField);

        int ok = JOptionPane.showConfirmDialog(frame, panel, "Delete User (" + firstName + " " + lastName + ")", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;

        String user_id = userIDField.getText().trim();
        String first_name = firstNameField.getText().trim();
        String last_name = lastNameField.getText().trim();
        

        //DELETING USER IF THEY'RE A PART OF INVESTMENT GOAL TABLE 
        try {
            //check to make sure user exists in investment goal table table before deletion. Case when user is deleted in user table and is part in investment goal table
            PreparedStatement p1 = db.prepareStatement("SELECT 1 FROM investment_goal WHERE user_id = ? AND first_name = ? AND last_name = ?");
            p1.setString(1, user_id);
            p1.setString(2, first_name);
            p1.setString(3, last_name);

            ResultSet r1 = p1.executeQuery();
            //TRUE if user exists in investment goal
            if (r1.next()) {
                    PreparedStatement ps = db.prepareStatement(
                        "DELETE FROM investment_goal WHERE user_id = ? AND first_name = ? AND last_name = ?");
                    ps.setString(1, user_id);
                    ps.setString(2, first_name);
                    ps.setString(3, last_name);
                    int rows = ps.executeUpdate();
                    ps.close();
        
                    if (rows == 0) {message("User deletion failed in Investment Goal table. Try agian");} 
                    else {message("User sucessfully deleted in Investment Goal table.");}
        
                } 
            //False if user does not exists in investment goal
            else {
                message("User doesn't exist in Investment Goal table. Deletion for user in Ivestment Goal table wasn't executed");
            }
            r1.close();
            p1.close();

        }
        catch (SQLException e) {
            sqlError(e);
        }

        //DELETING PORTFOLIO(S) ASSOCIATED WITH DELETED USER
        try { //check to make sure user's portfolio exists in portfolio table before deleting portfolio associated with deleted user. 
            //Case: make sure to delete all portfolios associated with deleted user

            PreparedStatement p2 = db.prepareStatement("SELECT 1 FROM portfolio WHERE user_id = ?");
            p2.setString(1, user_id);
            ResultSet r2 = p2.executeQuery();

            if(r2.next()) { //TRUE if user has portfolios
                PreparedStatement ps = db.prepareStatement(
                    "DELETE FROM portfolio WHERE user_id = ?");
                ps.setString(1, user_id);
                int rows = ps.executeUpdate();
                ps.close();
    
                if (rows == 0) {message("User's portfolio deletion failed. Try agian");} 
                else {message("Portfolio(s) associated with deleted user has been deleted.");}
            }

            else { //FALSE if user has no portfolios to delete
                message("User has no portfolios to delete.");
            }
            r2.close();
            p2.close();

        } catch (SQLException e) {
            sqlError(e);
        }

        //DELETING USER IN USER TABLE
        try { //check to make sure user exists in user table before deleting them.
            PreparedStatement p3 = db.prepareStatement("SELECT 1 FROM users WHERE user_id = ?");
            
            p3.setString(1, user_id);


            ResultSet r3 = p3.executeQuery();

            if (r3.next()) { //user exists in user table
                PreparedStatement ps = db.prepareStatement("DELETE FROM users WHERE user_id = ?");

                ps.setString(1, user_id);
                int rows = ps.executeUpdate();
                ps.close();
    
                if (rows == 0) {message("User deletion failed. Try agian");} 
                else {message("User sucessfully deleted.");}
            }
            else { //False if user does not exists in user table
                message("User didn't exist in database before deletion.");
            }
            r3.close();
            p3.close();
        } catch (SQLException e) {
            sqlError(e);
        }
    }

    private void createGoal() {
        JTextField uidField = new JTextField();
        JTextField targetField = new JTextField();


        JPanel panel = new JPanel(new GridLayout(1, 2, 6, 6));
        panel.add(new JLabel("User ID:"));
        panel.add(uidField);
        panel.add(new JLabel("Target Value:"));
        panel.add(targetField);


        int ok = JOptionPane.showConfirmDialog(frame, panel, "Create Investment Goal", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;


        String uid = uidField.getText().trim();
        String targetStr = targetField.getText().trim();


        if (!uid.matches("[A-Za-z0-9]+")) {
            message("user_id: only letters and numbers allowed.");
            return;
        }
        if (!targetStr.matches("[1-9][0-9]*")) {
            message("target_value: only positive integers allowed (no decimals, commas, or negative numbers).");
            return;
        }


        try {
            PreparedStatement userPs = db.prepareStatement(
                "SELECT first_name, last_name FROM users WHERE user_id = ?");
            userPs.setString(1, uid);
            ResultSet userRs = userPs.executeQuery();
            if (!userRs.next()) {
                message("User does not exist in users table.");
                userRs.close();
                userPs.close();
                return;
            }
            String first = userRs.getString("first_name");
            String last = userRs.getString("last_name");
            userRs.close();
            userPs.close();


            PreparedStatement dupPs = db.prepareStatement(
                "SELECT 1 FROM investment_goal WHERE user_id = ?");
            dupPs.setString(1, uid);
            ResultSet dupRs = dupPs.executeQuery();
            if (dupRs.next()) {
                message("Duplicate investment goal for this user is not allowed.");
                dupRs.close();
                dupPs.close();
                return;
            }
            dupRs.close();
            dupPs.close();


            double totalVal = 0;
            PreparedStatement sumPs = db.prepareStatement(
                "SELECT COALESCE(SUM(total_value), 0) FROM portfolio WHERE user_id = ?");
            sumPs.setString(1, uid);
            ResultSet sumRs = sumPs.executeQuery();
            if (sumRs.next()) {
                totalVal = sumRs.getDouble(1);
            }
            sumRs.close();
            sumPs.close();


            PreparedStatement insPs = db.prepareStatement(
                "INSERT INTO investment_goal (user_id, first_name, last_name, total_value, target_value) VALUES (?, ?, ?, ?, ?)");
            insPs.setString(1, uid);
            insPs.setString(2, first);
            insPs.setString(3, last);
            insPs.setDouble(4, totalVal);
            insPs.setInt(5, Integer.parseInt(targetStr));
            insPs.executeUpdate();
            insPs.close();


            message("Investment goal added.");
        } catch (SQLException e) {
            sqlError(e);
        }
      
    }
private void updateGoal(String userID, String firstName, String lastName, String targetValue) {
    JTextField idField = new JTextField(userID);
    JTextField valueField = new JTextField(targetValue);

    JPanel panel = new JPanel(new GridLayout(2, 2, 6, 6));
    panel.add(new JLabel("User ID:"));
    panel.add(idField);
    // panel.add(new JLabel("First Name:"));
    // panel.add(userID);
    // panel.add(new JLabel("User ID:"));
    // panel.add(userID);
    panel.add(new JLabel("Target Value:"));
    panel.add(valueField);



    int ok = JOptionPane.showConfirmDialog(frame, panel, "Update Target Value for (" + firstName + " " + lastName +")", JOptionPane.OK_CANCEL_OPTION);
    if (ok != JOptionPane.OK_OPTION) return;


    String newTargetValue = valueField.getText().trim();

    if (newTargetValue.isEmpty()) {
        message("Target value cannot be empty.");
        return;
    }

    //validate input target value
    if (!newTargetValue.matches("[1-9][0-9]*")) {
        message("Target value must be a positive value. No '.' or ',' allowed.");
        return;
    }

    try { //check if user already has a user goal. If not make them create a goal first. 
    //Case: User already has a goal

        PreparedStatement p2 = db.prepareStatement("SELECT 1 FROM investment_goal WHERE user_id = ?");
        p2.setString(1,newTargetValue);
        p2.setString(2, userID);
        
        ResultSet r2 = p2.executeQuery();

        if(r2.next()) { //TRUE if user has a goal already
            PreparedStatement ps = db.prepareStatement(
                "UPDATE investment_goal SET target_value = ? WHERE user_id = ?");
            ps.setString(1, newTargetValue);
            ps.setString(2, userID);
            int rows = ps.executeUpdate();
            ps.close();

            if (rows == 0) {message("Update on investment goal failed. Try agian");} 
            else {message("Sucessfully updated user's investment goal.");}
        }

        else { //FALSE if user has no portfolios to delete
            message("User does not have an existing investment goal. Create an investment goal first.");
        }
        r2.close();
        p2.close();

    } catch (SQLException e) {
        sqlError(e);
    }

}

private void deleteGoal(String goalId, String goalTitle) {
        int confirm = JOptionPane.showConfirmDialog(
                frame,
                "Delete investment goal?\nGoal ID: " + goalId + (goalTitle == null || goalTitle.isEmpty() ? "" : "\nGoal: " + goalTitle),
                "Confirm Delete Goal",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            PreparedStatement ps = db.prepareStatement(
                "DELETE FROM investment_goal WHERE goal_id = ?");
            ps.setString(1, goalId);

            int deleted = ps.executeUpdate();
            ps.close();

            if (deleted > 0) {
                message("Investment goal deleted: " + goalId);
            } else {
                message("Investment goal not found: " + goalId);
            }
        } catch (SQLException e) {
            sqlError(e);
        }
}

   private void createPortfolio() {
    JTextField pidField = new JTextField();
    JTextField uidField = new JTextField();
    JTextField nameField = new JTextField();
    JTextField descField = new JTextField();


    JPanel panel = new JPanel(new GridLayout(4, 2, 6, 6));
    panel.add(new JLabel("Portfolio ID:"));
    panel.add(pidField);
    panel.add(new JLabel("User ID:"));
    panel.add(uidField);
    panel.add(new JLabel("Portfolio Name:"));
    panel.add(nameField);
    panel.add(new JLabel("Description:"));
    panel.add(descField);


    int ok = JOptionPane.showConfirmDialog(frame, panel, "Create Portfolio", JOptionPane.OK_CANCEL_OPTION);
    if (ok != JOptionPane.OK_OPTION) return;


    String pid = pidField.getText().trim();
    String uid = uidField.getText().trim();
    String name = nameField.getText().trim();
    String desc = descField.getText().trim();


    if (!pid.matches("[A-Za-z0-9]+")) {
        message("portfolio_id: only letters and numbers allowed.");
        return;
    }
    if (!uid.matches("[A-Za-z0-9]+")) {
        message("user_id: only letters and numbers allowed.");
        return;
    }
    if (name.isEmpty()) {
        message("portfolio name cannot be empty.");
        return;
    }


    try {
        PreparedStatement userPs = db.prepareStatement("SELECT 1 FROM users WHERE user_id = ?");
        userPs.setString(1, uid);
        ResultSet userRs = userPs.executeQuery();
        if (!userRs.next()) {
            message("User does not exist in users table.");
            userRs.close();
            userPs.close();
            return;
        }
        userRs.close();
        userPs.close();


        PreparedStatement dupPs = db.prepareStatement("SELECT 1 FROM portfolio WHERE portfolio_id = ?");
        dupPs.setString(1, pid);
        ResultSet dupRs = dupPs.executeQuery();
        if (dupRs.next()) {
            message("Duplicate portfolio_id is not allowed.");
            dupRs.close();
            dupPs.close();
            return;
        }
        dupRs.close();
        dupPs.close();


        PreparedStatement ps = db.prepareStatement(
            "INSERT INTO portfolio (portfolio_id, user_id, portfolio_name, description, total_value, percent_return) " +
            "VALUES (?, ?, ?, ?, 0, 0)");
        ps.setString(1, pid);
        ps.setString(2, uid);
        ps.setString(3, name);
        ps.setString(4, desc.isEmpty() ? null : desc);
        ps.executeUpdate();
        ps.close();


        message("Portfolio created.");
    } catch (SQLException e) {
        sqlError(e);
    }
}

private void updatePortfolio(String pid, String currentName, String currentDesc) {
    JTextField nameField = new JTextField(currentName);
    JTextField descField = new JTextField(currentDesc);


    JPanel panel = new JPanel(new GridLayout(2, 2, 6, 6));
    panel.add(new JLabel("Portfolio Name:"));
    panel.add(nameField);
    panel.add(new JLabel("Description:"));
    panel.add(descField);


    int ok = JOptionPane.showConfirmDialog(frame, panel, "Update Portfolio (" + pid + ")", JOptionPane.OK_CANCEL_OPTION);
    if (ok != JOptionPane.OK_OPTION) return;


    String name = nameField.getText().trim();
    String desc = descField.getText().trim();
    if (name.isEmpty()) {
        message("portfolio name cannot be empty.");
        return;
    }


    try {
        PreparedStatement ps = db.prepareStatement(
            "UPDATE portfolio SET portfolio_name = ?, description = ? WHERE portfolio_id = ?");
        ps.setString(1, name);
        ps.setString(2, desc.isEmpty() ? null : desc);
        ps.setString(3, pid);
        ps.executeUpdate();
        ps.close();


        message("Portfolio updated.");
    } catch (SQLException e) {
        sqlError(e);
    }
}



    private void deletePortfolio(String portfolioID, String userID, String currPortfolioName) {
        JTextField portfolioIDField = new JTextField(portfolioID == null ? "" : portfolioID);
        portfolioIDField.setEditable(false);
        JTextField userIDField = new JTextField(userID == null ? "" : userID);
        userIDField.setEditable(false);
        JTextField nameField = new JTextField(currPortfolioName == null ? "" : currPortfolioName);
        nameField.setEditable(false);

        JPanel panel = new JPanel(new GridLayout(3, 2, 6, 6));
        panel.add(new JLabel("Portfolio ID:"));
        panel.add(portfolioIDField);
        panel.add(new JLabel("User ID:"));
        panel.add(userIDField);
        panel.add(new JLabel("Portfolio Name:"));
        panel.add(nameField);

        int ok = JOptionPane.showConfirmDialog(frame, panel,
                "Delete Portfolio (" + portfolioID + ")", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;

        String portfolio_id = portfolioIDField.getText().trim();
        if (portfolio_id.isEmpty()) {
            message("Portfolio ID cannot be empty.");
            return;
        }

        try {
            PreparedStatement ps = db.prepareStatement(
                "DELETE FROM portfolio WHERE portfolio_id = ?");
            ps.setString(1, portfolio_id);

            int rows = ps.executeUpdate();
            ps.close();

            if (rows == 0) {
                message("Portfolio wasn't deleted.");
            } else {
                message("Portfolio deleted.");
            }
        } catch (SQLException e) {
            sqlError(e);
        }
    }


private void addStock() {
    JTextField idField = new JTextField();
    JTextField nameField = new JTextField();
    JTextField sectorField = new JTextField();
    JTextField priceField = new JTextField();


    JPanel panel = new JPanel(new GridLayout(4, 2, 6, 6));
    panel.add(new JLabel("Stock Ticker / ID:"));
    panel.add(idField);
    panel.add(new JLabel("Company Name:"));
    panel.add(nameField);
    panel.add(new JLabel("Sector Name:"));
    panel.add(sectorField);
    panel.add(new JLabel("Current Price:"));
    panel.add(priceField);


    int ok = JOptionPane.showConfirmDialog(frame, panel, "Add Stock", JOptionPane.OK_CANCEL_OPTION);
    if (ok != JOptionPane.OK_OPTION) return;


    String stockId = idField.getText().trim().toUpperCase();
    String company = nameField.getText().trim();
    String sector = sectorField.getText().trim();
    String priceStr = priceField.getText().trim();


    if (!stockId.matches("[A-Z0-9.-]+")) {
        message("stock_id: invalid ticker format.");
        return;
    }
    if (company.isEmpty()) {
        message("company name cannot be empty.");
        return;
    }
    if (!priceStr.matches("[0-9]+(\\.[0-9]+)?") || Double.parseDouble(priceStr) <= 0) {
        message("current_price: enter a positive number.");
        return;
    }


    try {
        PreparedStatement dupPs = db.prepareStatement("SELECT 1 FROM stock WHERE stock_id = ?");
        dupPs.setString(1, stockId);
        ResultSet dupRs = dupPs.executeQuery();
        if (dupRs.next()) {
            message("Duplicate stock_id is not allowed.");
            dupRs.close();
            dupPs.close();
            return;
        }
        dupRs.close();
        dupPs.close();


        PreparedStatement ps = db.prepareStatement(
            "INSERT INTO stock (stock_id, company_name, sector_name, current_price) VALUES (?, ?, ?, ?)");
        ps.setString(1, stockId);
        ps.setString(2, company);
        ps.setString(3, sector.isEmpty() ? null : sector);
        ps.setDouble(4, Double.parseDouble(priceStr));
        ps.executeUpdate();
        ps.close();


        message("Stock added.");
    } catch (SQLException e) {
        sqlError(e);
    }
}
private void updateStockPrice(String ticker, String curName, double curPrice) {
        JTextField nameField = new JTextField(curName == null ? "" : curName);
        JTextField priceField = new JTextField(String.valueOf(curPrice));

        JPanel panel = new JPanel(new GridLayout(2, 2, 6, 6));
        panel.add(new JLabel("Company / Stock Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Current Price:"));
        panel.add(priceField);

        int ok = JOptionPane.showConfirmDialog(frame, panel,
                "Update Stock (" + ticker + ")", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;

        String name = nameField.getText().trim();
        String priceStr = priceField.getText().trim();

        if (name.isEmpty()) {
            message("stock name: cannot be empty.");
            return;
        }
        if (!priceStr.matches("[0-9]+(\\.[0-9]+)?") || Double.parseDouble(priceStr) <= 0) {
            message("price: enter a positive number.");
            return;
        }

        double price = Double.parseDouble(priceStr);

        try {
            PreparedStatement ps = db.prepareStatement(
                "UPDATE stock SET company_name = ?, current_price = ? WHERE ticker_symbol = ?");
            ps.setString(1, name);
            ps.setDouble(2, price);
            ps.setString(3, ticker);

            int updated = ps.executeUpdate();
            ps.close();

            if (updated > 0) {
                message("Stock updated: " + ticker);
            } else {
                message("Stock not found: " + ticker);
            }
        } catch (SQLException e) {
            sqlError(e);
        }
}




private void addTransaction() {
    JTextField transactionField = new JTextField();
    JTextField pidField = new JTextField();
    JTextField sidField = new JTextField();
    JTextField tickerSymbolField = new JTextField();
    JComboBox<String> typeBox = new JComboBox<>(new String[]{"BUY", "SELL"});
    JTextField quantityField = new JTextField();
    JTextField priceField = new JTextField();
    JTextField feeField = new JTextField();
    JTextField dateField = new JTextField();


    JPanel panel = new JPanel(new GridLayout(5, 2, 6, 6));
    panel.add(new JLabel("Transaction ID:"));
    panel.add(transactionField);
    panel.add(new JLabel("Portfolio ID:"));
    panel.add(pidField);
    panel.add(new JLabel("Stock ticker symbol:"));
    panel.add(sidField);
    panel.add(new JLabel("Type (BUY/SELL):"));
    panel.add(typeBox);
    panel.add(new JLabel("Quantity:"));
    panel.add(quantityField);
    panel.add(new JLabel("Price per share:"));
    panel.add(priceField);
    panel.add(new JLabel("Fee:"));
    panel.add(feeField);
    panel.add(new JLabel("Transaction Date:"));
    panel.add(dateField);


    int ok = JOptionPane.showConfirmDialog(frame, panel, "Add Transaction", JOptionPane.OK_CANCEL_OPTION);
    if (ok != JOptionPane.OK_OPTION) return;

    String transaction_id = transactionField.getText().toUpperCase();
    String portfolio_id = pidField.getText().trim().toUpperCase();
    String user_id = sidField.getText().trim().toUpperCase();
    String ticker_symbol = tickerSymbolField.getText().trim().toUpperCase();
    String transaction_type = typeBox.getSelectedItem().toString();
    String quantity = quantityField.getText().trim();
    String price_per_share = priceField.getText().trim();
    String fee = feeField.getText().trim();
    String transaction_date = dateField.getText().trim();


    
    if (!transaction_id.matches("[A-Za-z0-9]+")) {
        message("transaction_id: letters and numbers allowed.");
        return;
    }
    if (!portfolio_id.matches("[A-Za-z0-9]+")) {
        message("portfolio_id: only letters and numbers allowed.");
        return;
    }
    if (!user_id.matches("[A-Za-z0-9]+")) {
        message("user_id: only letters and numbers allowed.");
        return;
    }
    if (!ticker_symbol.matches("[A-Z0-9.-]+")) {
        message("Ticker symbol: invalid stock ticker.");
        return;
    }
    if (!transaction_type.matches("[A-Z]+")) {
        message("Transaction type: invalid input. Must input 'BUY' or 'SELL'.");
        return;
    }
    if (!quantity.matches("[0-9]+(\\.[0-9]+)?") || Double.parseDouble(quantity) <= 0) {
        message("Quantity: enter a positive number.");
        return;
    }
    if (!price_per_share.matches("[0-9]+(\\.[0-9]+)?") || Double.parseDouble(price_per_share) <= 0) {
        message("Price per share: enter a positive number.");
        return;
    }
    if (!fee.matches("[0-9]+(\\.[0-9]+)?") || Double.parseDouble(fee) <= 0) {
        message("fee: enter a positive number or 0.");
        return;
    }
    if (!transaction_date.matches("[0-9]\\-+")) {
        message("transaction_date: only numbers and '-' allowed.");
        return;
    }
    if (!transaction_date.matches("\\d{4}-\\d{2}-\\d{2}")) {
        message("transaction_date: wrong format. acceptable format is YYYY-MM-DD.");
        return;
    }


    try {
        PreparedStatement portPs = db.prepareStatement("SELECT 1 FROM portfolio WHERE portfolio_id = ?");
        portPs.setString(1, portfolio_id);
        ResultSet portRs = portPs.executeQuery();
        if (!portRs.next()) {
            message("Portfolio does not exist in portfolio table.");
            portRs.close();
            portPs.close();
            return;
        }
        portRs.close();
        portPs.close();


        PreparedStatement stockPs = db.prepareStatement("SELECT 1 FROM stock WHERE ticker_symbol = ?");
        stockPs.setString(4, ticker_symbol);
        ResultSet stockRs = stockPs.executeQuery();
        if (!stockRs.next()) {
            message("Stock does not exist in stock table.");
            stockRs.close();
            stockPs.close();
            return;
        }
        stockRs.close();
        stockPs.close();


        PreparedStatement ps = db.prepareStatement(
            "INSERT INTO transactions (transaction_id, portfolio_id, user_id, ticker_symbol, transaction_type, quantity, price_per_share, fee, transaction_date) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, CURRENT_DATE)");
        ps.setString(1, transaction_id);
        ps.setString(2, portfolio_id);
        ps.setString(3, user_id);
        ps.setString(4, ticker_symbol);
        ps.setString(5, transaction_type);
        ps.setString(6, quantity);
        ps.setDouble(7, Double.parseDouble(price_per_share));
        ps.setDouble(8, Double.parseDouble(fee));
        ps.setDate(9, java.sql.Date.valueOf(transaction_date));


        ps.executeUpdate();
        ps.close();


        message("Transaction added.");
    } catch (SQLException e) {
        sqlError(e);
    }
}

private void updateTransaction(String txId, String curType, double curShares, double curPrice, String curDate) {
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"BUY", "SELL"});
        if (curType != null && curType.equalsIgnoreCase("SELL")) {
            typeBox.setSelectedItem("SELL");
        } else {
            typeBox.setSelectedItem("BUY");
        }

        JTextField sharesField = new JTextField(String.valueOf(curShares));
        JTextField priceField = new JTextField(String.valueOf(curPrice));
        JTextField dateField = new JTextField(curDate == null ? "" : curDate);

        JPanel panel = new JPanel(new GridLayout(4, 2, 6, 6));
        panel.add(new JLabel("Type (BUY/SELL):"));
        panel.add(typeBox);
        panel.add(new JLabel("Shares:"));
        panel.add(sharesField);
        panel.add(new JLabel("Price:"));
        panel.add(priceField);
        panel.add(new JLabel("Date (YYYY-MM-DD):"));
        panel.add(dateField);

        int ok = JOptionPane.showConfirmDialog(frame, panel,
                "Update Transaction (" + txId + ")", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;

        String type = typeBox.getSelectedItem().toString();
        String sharesStr = sharesField.getText().trim();
        String priceStr = priceField.getText().trim();
        String txDate = dateField.getText().trim();

        if (!sharesStr.matches("[0-9]+(\\.[0-9]+)?") || Double.parseDouble(sharesStr) <= 0) {
            message("shares: enter a positive number.");
            return;
        }
        if (!priceStr.matches("[0-9]+(\\.[0-9]+)?") || Double.parseDouble(priceStr) <= 0) {
            message("price: enter a positive number.");
            return;
        }
        if (!txDate.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
            message("date: enter YYYY-MM-DD.");
            return;
        }

        double shares = Double.parseDouble(sharesStr);
        double price = Double.parseDouble(priceStr);

        try {
            PreparedStatement ps = db.prepareStatement(
                "UPDATE transactions SET transaction_type = ?, shares = ?, price = ?, transaction_date = ?::date " +
                "WHERE transaction_id = ?");
            ps.setString(1, type);
            ps.setDouble(2, shares);
            ps.setDouble(3, price);
            ps.setString(4, txDate);
            ps.setString(5, txId);

            int updated = ps.executeUpdate();
            ps.close();

            if (updated > 0) {
                message("Transaction updated: " + txId);
            } else {
                message("Transaction not found: " + txId);
            }
        } catch (SQLException e) {
            sqlError(e);
        }
    }
    

    private void riskAlert() {
        JTextField thresholdField = new JTextField("-10");


        JPanel panel = new JPanel(new GridLayout(1, 2, 6, 6));
        panel.add(new JLabel("Min % Return Alert:"));
        panel.add(thresholdField);


        int ok = JOptionPane.showConfirmDialog(frame, panel, "Risk Alert", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;


        String valStr = thresholdField.getText().trim();
        if (!valStr.matches("-?[0-9]+(\\.[0-9]+)?")) {
            message("threshold: enter a valid number (e.g. -10).");
            return;
        }


        double limit = Double.parseDouble(valStr);


        try {
            PreparedStatement ps = db.prepareStatement(
                "SELECT portfolio_id, user_id, portfolio_name, total_value, percent_return " +
                "FROM portfolio WHERE percent_return <= ? ORDER BY percent_return ASC");
            ps.setDouble(1, limit);
            ResultSet rs = ps.executeQuery();


            StringBuilder sb = new StringBuilder();
            while (rs.next()) {
                sb.append(rs.getString("portfolio_id"))
                  .append(" (")
                  .append(rs.getString("portfolio_name"))
                  .append(", user: ")
                  .append(rs.getString("user_id"))
                  .append(") -> return: ")
                  .append(rs.getDouble("percent_return"))
                  .append("%, value: ")
                  .append(rs.getDouble("total_value"))
                  .append("\n");
            }
            rs.close();
            ps.close();


            if (sb.length() == 0) {
                message("No portfolios at or below " + limit + "% return.");
            } else {
                JTextArea area = new JTextArea(sb.toString(), 10, 42);
                area.setEditable(false);
                JOptionPane.showMessageDialog(frame, new JScrollPane(area),
                    "Risk Alert (<= " + limit + "%)", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            sqlError(e);
        }
    }

    private JPanel usersTab(boolean users) {
        JPanel p = basePanel();
        JTextField search = new JTextField();
        JButton find = new JButton("Search");
        JTable results = table();
        JButton related = new JButton("Show user's stocks");

        JButton deleteUser = new JButton("Delete User");

        Runnable runSearch = () -> {
            if (users) {
                query(results,
                    "SELECT user_id, password, email, first_name, last_name FROM users " +
                    "WHERE LOWER(COALESCE(first_name,'') || ' ' || COALESCE(last_name,'') || ' ' || COALESCE(user_id,'')) LIKE LOWER(?) " +
                    "ORDER BY first_name, last_name",
                    "%" + search.getText().trim() + "%", "user_id", "password", "email", "first_name", "last_name");
            }
        };

        find.addActionListener(e -> runSearch.run());
        search.addActionListener(e -> runSearch.run());

        find.addActionListener(e -> {
            String searchText = search.getText().trim();
            System.out.println("Search User Text = [" + searchText + "]");
            if (!searchText.matches("[\\p{L}0-9 ]+")) {
                System.out.println("Search validation for user failed.");
                message("Invalid search input. Enter first and/or last name or user_id.");
                 return;
            }
        });
    
        related.addActionListener(e -> {
            int row = results.getSelectedRow();
            if (row < 0) { message("Select a user first."); return; }
            row = results.convertRowIndexToModel(row);
            String user_id = results.getValueAt(row, 0).toString();
            String name = results.getValueAt(row, 3) + " " + results.getValueAt(row, 4);
            if (users) userStocks(user_id, name);
        });

        deleteUser.addActionListener(e -> {
            int row = results.getSelectedRow();
            if (row < 0) { message("Select a user to delete first."); return; }
            row = results.convertRowIndexToModel(row);
            String userID = results.getValueAt(row, 0).toString();
            String firstName = results.getValueAt(row, 1) == null ? "" : results.getValueAt(row, 1).toString();
            String lastName = results.getValueAt(row, 2) == null ? "" : results.getValueAt(row, 2).toString();
            deleteUser(userID, firstName, lastName);
            runSearch.run();
        });

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(related);
        bottom.add(deleteUser);
        p.add(searchBar("User:", search, find), BorderLayout.NORTH);
        p.add(new JScrollPane(results), BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);
        runSearch.run();
        return p;
    }
                                                   
    private JPanel investmentGoal() {
        JPanel p = basePanel();
        JTextField search = new JTextField();
        JButton find = new JButton("Search");
        JTable results = table();

        JButton updateGoal = new JButton("Update Goal");
        JButton deleteGoal = new JButton("Delete Goal");


        Runnable runSearch = () -> query(results,
                    "SELECT user_id, first_name, last_name, total_value, target_value FROM investment_goal " +
                    "WHERE LOWER(COALESCE(first_name,'') || ' ' || COALESCE(last_name,'') || ' ' || COALESCE(user_id,'')) LIKE LOWER(?) " +
                    "ORDER BY last_name, first_name",
                    "%" + search.getText().trim() + "%", "user_id", "first_name", "last_name", "total_value", "target_value");
        find.addActionListener(e -> runSearch.run());
        search.addActionListener(e -> runSearch.run());
        p.add(searchBar("Investment Goal:", search, find), BorderLayout.NORTH);

        find.addActionListener(e -> {
            String searchText = search.getText().trim();
            System.out.println("Search Investment Goal Text = [" + searchText + "]");
            if (!searchText.matches("[\\p{L}0-9 ]+")) {
                System.out.println("Search validation for investment goal failed.");
                message("Invalid search input. Enter first and/or last name or user_id.");
                 return;
            }
        });

        updateGoal.addActionListener(e -> {
            int row = results.getSelectedRow();
            if (row == 0) { message("Select a portfolio first."); return; }
            row = results.convertRowIndexToModel(row);
            String userID = results.getValueAt(row, 0).toString();
            String firstName = results.getValueAt(row, 1) == null ? "" : results.getValueAt(row, 1).toString();
            String lastName = results.getValueAt(row, 2) == null ? "" : results.getValueAt(row, 2).toString();
            String targetValue = results.getValueAt(row, 4).toString();
            updateGoal(userID, firstName, lastName, targetValue);
            runSearch.run();
        });


    deleteGoal.addActionListener(e -> {
    int row = results.getSelectedRow();
    if (row < 0) {
        message("Select a goal first.");
        return;
    }
    int modelRow = results.convertRowIndexToModel(row);
    String goalId = results.getModel().getValueAt(modelRow, 0).toString();
    String goalTitle = results.getModel().getColumnCount() > 1 && results.getModel().getValueAt(modelRow, 1) != null
            ? results.getModel().getValueAt(modelRow, 1).toString()
            : "";
    deleteGoal(goalId, goalTitle);
    runSearch.run();
    });


        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(updateGoal);
        bottom.add(deleteGoal);
        p.add(new JScrollPane(results), BorderLayout.CENTER);
        runSearch.run();
        return p;
    }

    private JPanel portfoliosTab() {
        JPanel p = basePanel();
        JTextField search = new JTextField();
        JButton find = new JButton("Search");
        portfolioTable = table();
        JButton addPort = new JButton("Create Portfolio");
        JButton updPort = new JButton("Update Portfolio");
        JButton delPort = new JButton("Delete Portfolio");
    
    
        Runnable runSearch = () -> {
            String s = search.getText().trim();
            if (!s.isEmpty() && !s.matches("[A-Za-z0-9 _-]+")) {
                message("Search error: invalid characters.");
                return;
            }
            query(portfolioTable,
                "SELECT portfolio_id, user_id, portfolio_name, description, total_value, percent_return FROM portfolio " +
                "WHERE LOWER(COALESCE(portfolio_id,'') || ' ' || COALESCE(user_id,'') || ' ' || COALESCE(portfolio_name,'')) LIKE LOWER(?) " +
                "ORDER BY percent_return",
                "%" + s + "%", "portfolio_id", "user_id", "portfolio_name", "description", "total_value", "percent_return");
        };
    
    
        find.addActionListener(e -> runSearch.run());
        search.addActionListener(e -> runSearch.run());

        find.addActionListener(e -> {
            String searchText = search.getText().trim();
            System.out.println("Search Portfolio Text = [" + searchText + "]");
            if (!searchText.matches("[\\p{L}0-9 ]+")) {
                System.out.println("Search validation for portfolio failed.");
                message("Invalid search input. Enter portfolio name and/or portfolio id and/or user id.");
                 return;
            }
        });
 
    
        addPort.addActionListener(e -> {
            createPortfolio();
            runSearch.run();
        });
    
    
        updPort.addActionListener(e -> {
            int row = portfolioTable.getSelectedRow();
            if (row < 0) { message("Select a portfolio first."); return; }
            row = portfolioTable.convertRowIndexToModel(row);
            String pid = portfolioTable.getValueAt(row, 0).toString();
            String curName = portfolioTable.getValueAt(row, 2) == null ? "" : portfolioTable.getValueAt(row, 2).toString();
            String curDesc = portfolioTable.getValueAt(row, 3) == null ? "" : portfolioTable.getValueAt(row, 3).toString();
            updatePortfolio(pid, curName, curDesc);
            runSearch.run();
        });


        delPort.addActionListener(e -> {
            int row = portfolioTable.getSelectedRow();
            if (row < 0) { message("Select a portfolio first."); return; }
            row = portfolioTable.convertRowIndexToModel(row);
            String pid = portfolioTable.getValueAt(row, 0).toString();
            String userID = portfolioTable.getValueAt(row, 2) == null ? "" : portfolioTable.getValueAt(row, 2).toString();
            String curName = portfolioTable.getValueAt(row, 3) == null ? "" : portfolioTable.getValueAt(row, 3).toString();
            deletePortfolio(pid, userID, curName);
            runSearch.run();
        });
    
    
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(addPort);
        bottom.add(updPort);
        bottom.add(delPort);
        p.add(searchBar("Portfolio:", search, find), BorderLayout.NORTH);
        p.add(new JScrollPane(portfolioTable), BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);
        runSearch.run();
        return p;
    }
    

    private JPanel stocksTab() {
        JPanel p = basePanel();
        JTextField search = new JTextField();
        JButton find = new JButton("Search");
        stockTable = table();

        Runnable runSearch = () -> {
            String searchText = search.getText().trim();
            System.out.println("Search Stock Text = [" + searchText + "]");
            if (!searchText.isEmpty() && !searchText.matches("[\\p{L}0-9 '\\-_.]+")) {
                System.out.println("Search validation for stocks failed.");
                message("Invalid search input. Enter ticker symbol and/or company name.");
                return;
            }
            query(stockTable,
                "SELECT ticker_symbol, company_name, current_price, closing_price, sector_id FROM stock " +
                "WHERE LOWER(COALESCE(company_name,'') || ' ' || COALESCE(ticker_symbol,'')) LIKE LOWER(?) " +
                "ORDER BY company_name",
                "%" + searchText + "%",
                "ticker_symbol", "company_name", "current_price", "closing_price", "sector_id");
        };

        find.addActionListener(e -> runSearch.run());
        search.addActionListener(e -> runSearch.run());
        p.add(searchBar("Stock:", search, find), BorderLayout.NORTH);

        JButton updStock = new JButton("Update Stock");
        updStock.addActionListener(e -> {
            int row = stockTable.getSelectedRow();
            if (row < 0) {
                message("Select a stock first.");
                return;
            }
            int modelRow = stockTable.convertRowIndexToModel(row);
            String ticker = stockTable.getModel().getValueAt(modelRow, 0).toString();
            String curName = stockTable.getModel().getValueAt(modelRow, 1) == null ? "" : stockTable.getModel().getValueAt(modelRow, 1).toString();
            double curPrice = stockTable.getModel().getValueAt(modelRow, 2) == null ? 0.0 : Double.parseDouble(stockTable.getModel().getValueAt(modelRow, 2).toString());

            updateStockPrice(ticker, curName, curPrice);
            runSearch.run();
        });

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(updStock);

        p.add(new JScrollPane(stockTable), BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);
        runSearch.run();
        return p;
    }

    private JPanel sectorTab() {
        JPanel p = basePanel();
        JTextField search = new JTextField();
        JButton find = new JButton("Search");
        JTable results = table();
        Runnable runSearch = () -> query(results,
                    "SELECT sector_id, sector_name, description FROM sector " +
                    "WHERE LOWER(COALESCE(sector_name,'') || ' ' || COALESCE(sector_name,'')) LIKE LOWER(?) " +
                    "ORDER BY sector_name",
                    "%" + search.getText().trim() + "%", "sector_id", "sector_name", "description");
        find.addActionListener(e -> runSearch.run());
        search.addActionListener(e -> runSearch.run());
        p.add(searchBar("Stock Sector:", search, find), BorderLayout.NORTH);

        find.addActionListener(e -> {
            String searchText = search.getText().trim();
            System.out.println("Search Stock Sector Text = [" + searchText + "]");
            if (!searchText.matches("[\\p{L} ]+")) {
                System.out.println("Search validation for stock sectorfailed.");
                message("Invalid search input. Enter sector id and/or sector name.");
                 return;
            }
        });

        p.add(new JScrollPane(results), BorderLayout.CENTER);
        runSearch.run();
        return p;
    }


    private JPanel transactionsTab() {
        JPanel p = basePanel();
        JTextField search = new JTextField();
        JButton find = new JButton("Search");
        txTable = table();

        Runnable runSearch = () -> {
            String searchText = search.getText().trim();
            System.out.println("Search Transaction Text = [" + searchText + "]");
            if (!searchText.isEmpty() && !searchText.matches("[\\p{L}0-9 ]+")) {
                System.out.println("Search validation for transaction failed.");
                message("Invalid search input. Enter transaction id and/or portfolio id and/or user id.");
                return;
            }
            query(txTable,
                "SELECT transaction_id, portfolio_id, user_id, ticker_symbol, transaction_type, quantity, price_per_share, fee, transaction_date FROM transactions " +
                "WHERE LOWER(COALESCE(transaction_id,'') || ' ' || COALESCE(portfolio_id,'') || ' ' || COALESCE(user_id,'')) LIKE LOWER(?) " +
                "ORDER BY transaction_date",
                "%" + searchText + "%",
                "transaction_id", "portfolio_id", "user_id", "ticker_symbol", "transaction_type", "quantity", "price_per_share", "fee", "transaction_date");
        };

        find.addActionListener(e -> runSearch.run());
        search.addActionListener(e -> runSearch.run());
        p.add(searchBar("Transaction:", search, find), BorderLayout.NORTH);

        JButton updTx = new JButton("Update Transaction");
        updTx.addActionListener(e -> {
            int row = txTable.getSelectedRow();
            if (row < 0) {
                message("Select a transaction first.");
                return;
            }
            int modelRow = txTable.convertRowIndexToModel(row);
            String txId = txTable.getModel().getValueAt(modelRow, 0).toString();
            String curType = txTable.getModel().getValueAt(modelRow, 4) == null ? "BUY" : txTable.getModel().getValueAt(modelRow, 4).toString();
            double curShares = txTable.getModel().getValueAt(modelRow, 5) == null ? 0.0 : Double.parseDouble(txTable.getModel().getValueAt(modelRow, 5).toString());
            double curPrice = txTable.getModel().getValueAt(modelRow, 6) == null ? 0.0 : Double.parseDouble(txTable.getModel().getValueAt(modelRow, 6).toString());
            String curDate = txTable.getModel().getValueAt(modelRow, 8) == null ? "" : txTable.getModel().getValueAt(modelRow, 8).toString();

            updateTransaction(txId, curType, curShares, curPrice, curDate);
            runSearch.run();
        });

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(updTx);

        p.add(new JScrollPane(txTable), BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);
        runSearch.run();
        return p;

    }

    private JPanel basePanel() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return p;
    }

    private JPanel searchBar(String label, JTextField field, JButton button) {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.add(new JLabel(label), BorderLayout.WEST);
        p.add(field, BorderLayout.CENTER);
        p.add(button, BorderLayout.EAST);
        return p;
    }

    private JTable table() {
        JTable t = new JTable();
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setAutoCreateRowSorter(true);
        return t;
    }

    private void setRows(JTable table, String[] columns, java.util.List<Object[]> rows) {
        table.setModel(new DefaultTableModel(rows.toArray(new Object[0][]), columns) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });
        table.setFillsViewportHeight(true);
    }

    private void query(JTable table, String sql, String parameter, String... columns) {
        try (PreparedStatement ps = db.prepareStatement(sql)) {
            ps.setString(1, parameter);
            try (ResultSet rs = ps.executeQuery()) {
                java.util.List<Object[]> rows = new java.util.ArrayList<>();
                while (rs.next()) {
                    Object[] row = new Object[columns.length];
                    for (int i = 0; i < columns.length; i++) row[i] = rs.getObject(i + 1);
                    rows.add(row);
                }
                setRows(table, columns, rows);
            }
        } catch (SQLException e) { sqlError(e); }
    }

    private void userStocks(String userId, String name) {
        showRelated("Stocks in " + name + "'s portfolio",
            "SELECT u.first_name, u.last_name, t.ticker_symbol " +
            "FROM users u JOIN transactions t ON u.user_id = t.user_id " +
            "WHERE u.user_id = ?", userId, "first_name", "last_name", "Stock(s)");
    }

    private void showRelated(String title, String sql, String id, String... columns) {
        try (PreparedStatement ps = db.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                java.util.List<Object[]> rows = new java.util.ArrayList<>();
                while (rs.next()) {
                    Object[] row = new Object[columns.length];
                    for (int i = 0; i < columns.length; i++) row[i] = rs.getObject(i + 1);
                    rows.add(row);
                }
                JTable t = table();
                setRows(t, columns, rows);
                JScrollPane scroll = new JScrollPane(t);
                scroll.setPreferredSize(new Dimension(650, 350));
                JOptionPane.showMessageDialog(frame, scroll, title, JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) { sqlError(e); }
    }

    private void message(String text) {
        JOptionPane.showMessageDialog(frame, text);
    }

    private void sqlError(SQLException e) {
        JOptionPane.showMessageDialog(frame,
            "Query failed:\n" + e.getMessage() +
            "\n\nCheck that your table and column names match the expected schema.",
            "Database error", JOptionPane.ERROR_MESSAGE);
    }
}
