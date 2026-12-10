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
    private JTable portfolioTable;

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

            JTabbedPane tabs = new JTabbedPane();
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
            //searchMovies("");                                                // go over
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Could not connect to PostgreSQL:\n" + e.getMessage()
                + "\n\nCheck the connection settings at the top of Portfolio_Management.java.",
                "Connection error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
    

    private JPanel usersTab(boolean users) {
        JPanel p = basePanel();
        JTextField search = new JTextField();
        JButton find = new JButton("Search");
        JTable results = table();
        JButton related = new JButton("Show user's stocks");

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
        related.addActionListener(e -> {
            int row = results.getSelectedRow();
            if (row < 0) { message("Select a user first."); return; }
            row = results.convertRowIndexToModel(row);
            String user_id = results.getValueAt(row, 0).toString();
            String name = results.getValueAt(row, 3) + " " + results.getValueAt(row, 4);
            if (users) userStocks(user_id, name);
        });

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(related);
        p.add(searchBar("User first and/or last name or user_ID", search, find), BorderLayout.NORTH);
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
        Runnable runSearch = () -> query(results,
                    "SELECT user_id, first_name, last_name, total_value, target_value FROM investment_goal " +
                    "WHERE LOWER(COALESCE(first_name,'') || ' ' || COALESCE(last_name,'')) LIKE LOWER(?) " +
                    "ORDER BY last_name, first_name",
                    "%" + search.getText().trim() + "%", "user_id", "first_name", "last_name", "total_value", "target_value");
        find.addActionListener(e -> runSearch.run());
        search.addActionListener(e -> runSearch.run());
        p.add(searchBar("Investment Goal:", search, find), BorderLayout.NORTH);
        p.add(new JScrollPane(results), BorderLayout.CENTER);
        runSearch.run();
        return p;
    }

    private JPanel portfoliosTab() {
        JPanel p = basePanel();
        JTextField search = new JTextField();
        JButton find = new JButton("Search");
        JTable results = table();
        Runnable runSearch = () -> query(results,
                    "SELECT portfolio_id, user_id, portfolio_name, description, total_value, percent_return FROM portfolio " +
                    "WHERE LOWER(COALESCE(portfolio_name,'') || ' ' || COALESCE(description,'')) LIKE LOWER(?) " +
                    "ORDER BY percent_return",
                    "%" + search.getText().trim() + "%", "portfolio_id", "user_id", "portfolio_name", "description", "total_value", "percent_return");
        find.addActionListener(e -> runSearch.run());
        search.addActionListener(e -> runSearch.run());
        p.add(searchBar("Portfolio:", search, find), BorderLayout.NORTH);
        p.add(new JScrollPane(results), BorderLayout.CENTER);
        runSearch.run();
        return p;
    }

    private JPanel stocksTab() {
        JPanel p = basePanel();
        JTextField search = new JTextField();
        JButton find = new JButton("Search"); //only tacks in one arguement 
        JTable results = table();
        Runnable runSearch = () -> query(results,
                    "SELECT ticker_symbol, company_name, current_price, closing_price, sector_id FROM stock " +
                    "WHERE LOWER(COALESCE(company_name,'') || ' ' || COALESCE(ticker_symbol,'')) LIKE LOWER(?) " +
                    "ORDER BY company_name",
                    "%" + search.getText().trim() + "%", "ticker_symbol", "company_name name", "current_price", "closing_price", "sector_id");
        find.addActionListener(e -> runSearch.run());
        search.addActionListener(e -> runSearch.run());
        p.add(searchBar("Stock:", search, find), BorderLayout.NORTH);
        p.add(new JScrollPane(results), BorderLayout.CENTER);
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
                    "WHERE LOWER(COALESCE(sector_name,'')) LIKE LOWER(?) " +
                    "ORDER BY sector_name",
                    "%" + search.getText().trim() + "%", "sector_id", "sector_name", "description");
        find.addActionListener(e -> runSearch.run());
        search.addActionListener(e -> runSearch.run());
        p.add(searchBar("Sector:", search, find), BorderLayout.NORTH);
        p.add(new JScrollPane(results), BorderLayout.CENTER);
        runSearch.run();
        return p;
    }


    private JPanel transactionsTab() {
        JPanel p = basePanel();
        JTextField search = new JTextField();
        JButton find = new JButton("Search");
        JTable results = table();
        Runnable runSearch = () -> query(results,
                    "SELECT transaction_id, portfolio_id, user_id, ticker_symbol, transaction_type, quantity, price_per_share, fee, transaction_date FROM transactions " +
                    "WHERE LOWER(COALESCE(ticker_symbol,'') || ' ' || COALESCE(transaction_type,'')) LIKE LOWER(?) " +
                    "ORDER BY transaction_date",
                    "%" + search.getText().trim() + "%", "transaction_id", "portfolio_id", "user_id", "ticker_symbol", "transaction_type", "quantity", "price_per_share", "fee", "transaction_date");
        find.addActionListener(e -> runSearch.run());
        search.addActionListener(e -> runSearch.run());
        p.add(searchBar("Transaction:", search, find), BorderLayout.NORTH);
        p.add(new JScrollPane(results), BorderLayout.CENTER);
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
