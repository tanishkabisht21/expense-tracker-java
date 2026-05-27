import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Scanner;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

// ================= USER =================

class User {

    String username;
    String password;

    User(String u, String p) {

        username = u;
        password = p;
    }
}

// ================= EXPENSE =================

class Expense {

    String username;
    String category;
    double amount;
    String date;
    String description;

    Expense(
            String u,
            String c,
            double a,
            String d,
            String desc
    ) {

        username = u;
        category = c;
        amount = a;
        date = d;
        description = desc;
    }
}

// ================= BACKEND =================

class Backend {

    static ArrayList<User> users =
            new ArrayList<>();

    static ArrayList<Expense> expenses =
            new ArrayList<>();

    static String currentUser = null;

    static double monthlyBudget = 0;

    // ================= LOAD USERS =================

    static void loadUsers() {

        try {

            File file =
                    new File("users.txt");

            if (!file.exists())
                return;

            Scanner sc =
                    new Scanner(file);

            while (sc.hasNextLine()) {

                String[] d =
                        sc.nextLine().split(",");

                users.add(
                        new User(d[0], d[1])
                );
            }

            sc.close();

        } catch (Exception e) {

            System.out.println(
                    "Error Loading Users"
            );
        }
    }

    // ================= SAVE USERS =================

    static void saveUsers() {

        try {

            FileWriter fw =
                    new FileWriter("users.txt");

            for (User u : users) {

                fw.write(
                        u.username
                                + ","
                                + u.password
                                + "\n"
                );
            }

            fw.close();

        } catch (Exception e) {

            System.out.println(
                    "Error Saving Users"
            );
        }
    }

    // ================= SIGNUP =================

    static boolean signup(
            String u,
            String p
    ) {

        for (User user : users) {

            if (
                    user.username.equals(u)
            ) {

                return false;
            }
        }

        users.add(new User(u, p));

        saveUsers();

        return true;
    }

    // ================= LOGIN =================

    static boolean login(
            String u,
            String p
    ) {

        for (User user : users) {

            if (

                    user.username.equals(u)

                            &&

                            user.password.equals(p)
            ) {

                currentUser = u;

                return true;
            }
        }

        return false;
    }

    // ================= LOAD EXPENSES =================

    static void loadExpenses() {

        try {

            File file =
                    new File("expenses.txt");

            if (!file.exists())
                return;

            Scanner sc =
                    new Scanner(file);

            while (sc.hasNextLine()) {

                String[] d =
                        sc.nextLine().split(",");

                expenses.add(

                        new Expense(
                                d[0],
                                d[1],
                                Double.parseDouble(d[2]),
                                d[3],
                                d[4]
                        )
                );
            }

            sc.close();

        } catch (Exception e) {

            System.out.println(
                    "Error Loading Expenses"
            );
        }
    }

    // ================= SAVE EXPENSES =================

    static void saveExpenses() {

        try {

            FileWriter fw =
                    new FileWriter("expenses.txt");

            for (Expense e : expenses) {

                fw.write(

                        e.username
                                + ","
                                + e.category
                                + ","
                                + e.amount
                                + ","
                                + e.date
                                + ","
                                + e.description
                                + "\n"
                );
            }

            fw.close();

        } catch (Exception e) {

            System.out.println(
                    "Error Saving Expenses"
            );
        }
    }

    // ================= SAVE BUDGET =================

    static void saveBudget() {

        try {

            FileWriter fw =
                    new FileWriter("budget.txt");

            fw.write(
                    String.valueOf(
                            monthlyBudget
                    )
            );

            fw.close();

        } catch (Exception e) {

            System.out.println(
                    "Error Saving Budget"
            );
        }
    }

    // ================= LOAD BUDGET =================

    static void loadBudget() {

        try {

            File file =
                    new File("budget.txt");

            if (!file.exists())
                return;

            Scanner sc =
                    new Scanner(file);

            monthlyBudget =
                    Double.parseDouble(
                            sc.nextLine()
                    );

            sc.close();

        } catch (Exception e) {

            System.out.println(
                    "Error Loading Budget"
            );
        }
    }

    // ================= ADD EXPENSE =================

    static void addExpense(

            String category,
            double amount,
            String date,
            String desc

    ) {

        expenses.add(

                new Expense(
                        currentUser,
                        category,
                        amount,
                        date,
                        desc
                )
        );

        saveExpenses();
    }

    // ================= DELETE =================

    static void deleteExpense(
            int row
    ) {

        ArrayList<Expense> userExpenses =
                new ArrayList<>();

        for (Expense e : expenses) {

            if (
                    e.username.equals(
                            currentUser
                    )
            ) {

                userExpenses.add(e);
            }
        }

        if (

                row >= 0

                        &&

                        row < userExpenses.size()
        ) {

            Expense ex =
                    userExpenses.get(row);

            expenses.remove(ex);

            saveExpenses();
        }
    }

    // ================= TABLE DATA =================

    static String[][] getExpenseData() {

        ArrayList<String[]> rows =
                new ArrayList<>();

        for (Expense e : expenses) {

            if (
                    e.username.equals(
                            currentUser
                    )
            ) {

                rows.add(

                        new String[]{

                                e.category,
                                "₹" + e.amount,
                                e.date,
                                e.description
                        }
                );
            }
        }

        return rows.toArray(
                new String[0][]
        );
    }

    // ================= TOTAL =================

    static double getTotalExpense() {

        double total = 0;

        for (Expense e : expenses) {

            if (
                    e.username.equals(
                            currentUser
                    )
            ) {

                total += e.amount;
            }
        }

        return total;
    }

    // ================= TRANSACTION COUNT =================

    static int getTransactionCount() {

        int count = 0;

        for (Expense e : expenses) {

            if (
                    e.username.equals(
                            currentUser
                    )
            ) {

                count++;
            }
        }

        return count;
    }

    // ================= TOP CATEGORY =================

    static String getTopCategory() {

        HashMap<String, Double> map =
                new HashMap<>();

        for (Expense e : expenses) {

            if (
                    e.username.equals(
                            currentUser
                    )
            ) {

                map.put(

                        e.category,

                        map.getOrDefault(
                                e.category,
                                0.0
                        ) + e.amount
                );
            }
        }

        String top = "None";

        double max = 0;

        for (String cat : map.keySet()) {

            if (map.get(cat) > max) {

                max = map.get(cat);

                top = cat;
            }
        }

        return top;
    }

    // ================= SUMMARY =================

    static String getSummary() {

        HashMap<String, Double> map =
                new HashMap<>();

        double total = 0;

        for (Expense e : expenses) {

            if (
                    e.username.equals(
                            currentUser
                    )
            ) {

                map.put(

                        e.category,

                        map.getOrDefault(
                                e.category,
                                0.0
                        ) + e.amount
                );

                total += e.amount;
            }
        }

        StringBuilder sb =
                new StringBuilder();

        for (String cat : map.keySet()) {

            double amt = map.get(cat);

            double percent =
                    (amt / total) * 100;

            sb.append(cat)
                    .append(" : ₹")
                    .append(amt)
                    .append(" (")
                    .append(
                            String.format(
                                    "%.2f",
                                    percent
                            )
                    )
                    .append("%)\n");
        }

        return sb.toString();
    }

    // ================= BUDGET =================

    static void setBudget(
            double budget
    ) {

        monthlyBudget = budget;

        saveBudget();
    }

    static String getBudgetStatus() {

        double total =
                getTotalExpense();

        double remain =
                monthlyBudget - total;

        if (remain >= 0) {

            return "Remaining Budget = ₹"
                    + remain;

        } else {

            return "Budget Exceeded By = ₹"
                    + Math.abs(remain);
        }
    }

    // ================= MONTH COMPARE =================

    static String compareMonths(
            String month1,
            String month2
    ) {

        double total1 = 0;
        double total2 = 0;

        for (Expense e : expenses) {

            if (
                    e.username.equals(
                            currentUser
                    )
            ) {

                if (
                        e.date.contains(month1)
                ) {

                    total1 += e.amount;
                }

                if (
                        e.date.contains(month2)
                ) {

                    total2 += e.amount;
                }
            }
        }

        double diff =
                total2 - total1;

        if (diff > 0) {

            return
                    "Expenses Increased By ₹"
                            + diff;

        } else if (diff < 0) {

            return
                    "Expenses Decreased By ₹"
                            + Math.abs(diff);
        }

        return "No Change";
    }
}

// ================= MAIN =================

public class ExpenseTracker {

    // ================= COLORS =================

    static Color bg =
            new Color(18, 18, 30);

    static Color panel =
            new Color(30, 30, 50);

    static Color accent =
            new Color(0, 173, 181);

    static Color cardColor =
            new Color(40, 40, 60);

    // ================= FONT =================

    static Font font =
            new Font(
                    "Segoe UI",
                    Font.PLAIN,
                    18
            );

    static JTable table;

    static DefaultTableModel model;

    static JPanel cardsPanel;

    static JProgressBar progressBar;

    // ================= MAIN =================

    public static void main(
            String[] args
    ) {

        Backend.loadUsers();

        Backend.loadExpenses();

        Backend.loadBudget();

        loginScreen();
    }

    // ================= BUTTON =================

    static JButton createButton(
            String text
    ) {

        JButton btn =
                new JButton(text);

        btn.setFocusPainted(false);

        btn.setFont(

                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        18
                )
        );

        btn.setBackground(accent);

        btn.setForeground(Color.WHITE);

        btn.setCursor(

                new Cursor(
                        Cursor.HAND_CURSOR
                )
        );

        btn.addMouseListener(
                new MouseAdapter() {

                    public void mouseEntered(
                            MouseEvent e
                    ) {

                        btn.setBackground(

                                new Color(
                                        0,
                                        200,
                                        220
                                )
                        );
                    }

                    public void mouseExited(
                            MouseEvent e
                    ) {

                        btn.setBackground(
                                accent
                        );
                    }
                }
        );

        return btn;
    }

    // ================= CARD =================

    static JPanel createCard(
            String title,
            String value
    ) {

        JPanel card =
                new JPanel();

        card.setLayout(
                new BorderLayout()
        );

        card.setBackground(cardColor);

        card.setBorder(

                new EmptyBorder(
                        20,
                        20,
                        20,
                        20
                )
        );

        JLabel t =
                new JLabel(title);

        t.setForeground(
                Color.LIGHT_GRAY
        );

        t.setFont(

                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        18
                )
        );

        JLabel v =
                new JLabel(value);

        v.setForeground(Color.WHITE);

        v.setFont(

                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        28
                )
        );

        card.add(
                t,
                BorderLayout.NORTH
        );

        card.add(
                v,
                BorderLayout.CENTER
        );

        return card;
    }

    // ================= REFRESH =================

    static void refreshCards() {

        cardsPanel.removeAll();

        cardsPanel.add(

                createCard(
                        "Total Expense",
                        "₹" +
                                Backend.getTotalExpense()
                )
        );

        cardsPanel.add(

                createCard(
                        "Budget",
                        "₹" +
                                Backend.monthlyBudget
                )
        );

        cardsPanel.add(

                createCard(
                        "Top Category",
                        Backend.getTopCategory()
                )
        );

        cardsPanel.add(

                createCard(
                        "Transactions",
                        String.valueOf(
                                Backend.getTransactionCount()
                        )
                )
        );

        progressBar.setMaximum(
                (int) Backend.monthlyBudget
        );

        progressBar.setValue(
                (int) Backend.getTotalExpense()
        );

        cardsPanel.revalidate();

        cardsPanel.repaint();
    }

    // ================= LOGIN =================

    static void loginScreen() {

        JFrame frame =
                new JFrame(
                        "Expense Tracker"
                );

        frame.setSize(650, 450);

        frame.setLocationRelativeTo(null);

        frame.setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
        );

        JPanel main =
                new JPanel(
                        new BorderLayout()
                );

        main.setBackground(bg);

        JLabel title =
                new JLabel(

                        "Expense Tracker",

                        SwingConstants.CENTER
                );

        title.setFont(

                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        38
                )
        );

        title.setForeground(Color.WHITE);

        title.setBorder(

                new EmptyBorder(
                        40,
                        0,
                        20,
                        0
                )
        );

        JPanel loginPanel =
                new JPanel(

                        new GridLayout(
                                5,
                                1,
                                15,
                                15
                        )
                );

        loginPanel.setBackground(panel);

        loginPanel.setBorder(

                new EmptyBorder(
                        30,
                        50,
                        30,
                        50
                )
        );

        JTextField userField =
                new JTextField();

        JPasswordField passField =
                new JPasswordField();

        userField.setFont(font);

        passField.setFont(font);

        JButton loginBtn =
                createButton("Login");

        JButton signupBtn =
                createButton("Signup");

        JLabel u =
                new JLabel("Username");

        JLabel p =
                new JLabel("Password");

        u.setForeground(Color.WHITE);

        p.setForeground(Color.WHITE);

        u.setFont(font);

        p.setFont(font);

        loginPanel.add(u);

        loginPanel.add(userField);

        loginPanel.add(p);

        loginPanel.add(passField);

        JPanel btnPanel =
                new JPanel(

                        new GridLayout(
                                1,
                                2,
                                10,
                                10
                        )
                );

        btnPanel.setBackground(panel);

        btnPanel.add(loginBtn);

        btnPanel.add(signupBtn);

        loginPanel.add(btnPanel);

        main.add(
                title,
                BorderLayout.NORTH
        );

        main.add(
                loginPanel,
                BorderLayout.CENTER
        );

        frame.add(main);

        // LOGIN

        loginBtn.addActionListener(e -> {

            String uName =
                    userField.getText();

            String pass =
                    new String(
                            passField.getPassword()
                    );

            if (

                    Backend.login(
                            uName,
                            pass
                    )
            ) {

                frame.dispose();

                dashboard();

            } else {

                JOptionPane.showMessageDialog(
                        frame,
                        "Invalid Login"
                );
            }
        });

        // SIGNUP

        signupBtn.addActionListener(e -> {

            boolean ok =

                    Backend.signup(

                            userField.getText(),

                            new String(
                                    passField.getPassword()
                            )
                    );

            if (ok) {

                JOptionPane.showMessageDialog(
                        frame,
                        "User Registered"
                );

            } else {

                JOptionPane.showMessageDialog(
                        frame,
                        "Username Exists"
                );
            }
        });

        frame.setVisible(true);
    }

    // ================= DASHBOARD =================

    static void dashboard() {

        JFrame frame =
                new JFrame(

                        "Dashboard - "

                                + Backend.currentUser
                );

        frame.setSize(1500, 850);

        frame.setLocationRelativeTo(null);

        frame.setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
        );

        frame.setLayout(
                new BorderLayout()
        );

        // ================= SIDEBAR =================

        JPanel sidebar =
                new JPanel();

        sidebar.setPreferredSize(

                new Dimension(
                        260,
                        850
                )
        );

        sidebar.setBackground(panel);

        sidebar.setLayout(

                new GridLayout(
                        10,
                        1,
                        10,
                        10
                )
        );

        sidebar.setBorder(

                new EmptyBorder(
                        20,
                        15,
                        20,
                        15
                )
        );

        JButton addBtn =
                createButton(
                        "Add Expense"
                );

        JButton deleteBtn =
                createButton(
                        "Delete Expense"
                );

        JButton summaryBtn =
                createButton(
                        "Summary"
                );

        JButton compareBtn =
                createButton(
                        "Compare Months"
                );

        JButton budgetBtn =
                createButton(
                        "Set Budget"
                );

        JButton budgetStatusBtn =
                createButton(
                        "Budget Status"
                );

        JButton logoutBtn =
                createButton(
                        "Logout"
                );

        sidebar.add(addBtn);
        sidebar.add(deleteBtn);
        sidebar.add(summaryBtn);
        sidebar.add(compareBtn);
        sidebar.add(budgetBtn);
        sidebar.add(budgetStatusBtn);
        sidebar.add(logoutBtn);

        // ================= MAIN =================

        JPanel mainPanel =
                new JPanel(
                        new BorderLayout()
                );

        mainPanel.setBackground(bg);

        JLabel welcome =
                new JLabel(

                        "Welcome, "
                                + Backend.currentUser
                );

        welcome.setForeground(Color.WHITE);

        welcome.setFont(

                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        36
                )
        );

        welcome.setBorder(

                new EmptyBorder(
                        20,
                        25,
                        10,
                        20
                )
        );

        mainPanel.add(
                welcome,
                BorderLayout.NORTH
        );

        JPanel centerPanel =
                new JPanel(
                        new BorderLayout()
                );

        centerPanel.setBackground(bg);

        JPanel topArea =
                new JPanel(
                        new BorderLayout()
                );

        topArea.setBackground(bg);

        // ================= CARDS =================

        cardsPanel =
                new JPanel(

                        new GridLayout(
                                1,
                                4,
                                20,
                                20
                        )
                );

        cardsPanel.setBackground(bg);

        cardsPanel.setBorder(

                new EmptyBorder(
                        20,
                        20,
                        20,
                        20
                )
        );

        // ================= PROGRESS BAR =================

        JPanel progressPanel =
                new JPanel(
                        new BorderLayout()
                );

        progressPanel.setBackground(bg);

        progressPanel.setBorder(

                new EmptyBorder(
                        0,
                        20,
                        20,
                        20
                )
        );

        JLabel progressLabel =
                new JLabel(
                        "Monthly Budget Usage"
                );

        progressLabel.setForeground(
                Color.WHITE
        );

        progressLabel.setFont(font);

        progressBar =
                new JProgressBar();

        progressBar.setStringPainted(true);

        progressBar.setFont(font);

        progressBar.setForeground(accent);

        progressPanel.add(
                progressLabel,
                BorderLayout.NORTH
        );

        progressPanel.add(
                progressBar,
                BorderLayout.CENTER
        );

        topArea.add(
                cardsPanel,
                BorderLayout.NORTH
        );

        topArea.add(
                progressPanel,
                BorderLayout.SOUTH
        );

        refreshCards();

        centerPanel.add(
                topArea,
                BorderLayout.NORTH
        );

        // ================= TABLE =================

        String[] columns = {

                "Category",
                "Amount",
                "Date",
                "Description"
        };

        model =
                new DefaultTableModel(
                        columns,
                        0
                );

        table =
                new JTable(model);

        table.setRowHeight(40);

        table.setFont(font);

        table.getTableHeader()
                .setFont(

                        new Font(
                                "Segoe UI",
                                Font.BOLD,
                                20
                        )
                );

        JScrollPane pane =
                new JScrollPane(table);

        pane.setBorder(

                new EmptyBorder(
                        10,
                        20,
                        20,
                        20
                )
        );

        centerPanel.add(
                pane,
                BorderLayout.CENTER
        );

        mainPanel.add(
                centerPanel,
                BorderLayout.CENTER
        );

        frame.add(
                sidebar,
                BorderLayout.WEST
        );

        frame.add(
                mainPanel,
                BorderLayout.CENTER
        );

        // ================= AUTO LOAD TABLE =================

        model.setRowCount(0);

        String[][] data =
                Backend.getExpenseData();

        for (String[] row : data) {

            model.addRow(row);
        }

        // ================= ADD =================

        addBtn.addActionListener(e -> {

            String[] categories = {

                    "Food",
                    "Travel",
                    "Shopping",
                    "Bills",
                    "Health",
                    "Entertainment",
                    "Education",
                    "Other"
            };

            JComboBox<String> category =
                    new JComboBox<>(categories);

            category.setFont(font);

            JTextField amount =
                    new JTextField();

            JTextField date =
                    new JTextField(

                            new SimpleDateFormat(
                                    "dd-MM-yyyy"
                            ).format(
                                    new Date()
                            )
                    );

            JTextField desc =
                    new JTextField();

            Object[] fields = {

                    "Category", category,
                    "Amount", amount,
                    "Date", date,
                    "Description", desc
            };

            int option =

                    JOptionPane.showConfirmDialog(

                            frame,
                            fields,
                            "Add Expense",
                            JOptionPane.OK_CANCEL_OPTION
                    );

            if (
                    option ==
                            JOptionPane.OK_OPTION
            ) {

                try {

                    Backend.addExpense(

                            (String)
                                    category.getSelectedItem(),

                            Double.parseDouble(
                                    amount.getText()
                            ),

                            date.getText(),

                            desc.getText()
                    );

                    model.setRowCount(0);

                    String[][] d =
                            Backend.getExpenseData();

                    for (String[] row : d) {

                        model.addRow(row);
                    }

                    refreshCards();

                    JOptionPane.showMessageDialog(
                            frame,
                            "Expense Added"
                    );

                } catch (Exception ex) {

                    JOptionPane.showMessageDialog(
                            frame,
                            "Invalid Input"
                    );
                }
            }
        });

        // ================= DELETE =================

        deleteBtn.addActionListener(e -> {

            int row =
                    table.getSelectedRow();

            if (row == -1) {

                JOptionPane.showMessageDialog(
                        frame,
                        "Select A Row First"
                );

                return;
            }

            Backend.deleteExpense(row);

            model.removeRow(row);

            refreshCards();

            JOptionPane.showMessageDialog(
                    frame,
                    "Expense Deleted"
            );
        });

        // ================= SUMMARY =================

        summaryBtn.addActionListener(e -> {

            JOptionPane.showMessageDialog(

                    frame,

                    Backend.getSummary(),

                    "Expense Summary",

                    JOptionPane.INFORMATION_MESSAGE
            );
        });

        // ================= COMPARE =================

        compareBtn.addActionListener(e -> {

            String m1 =
                    JOptionPane.showInputDialog(
                            frame,
                            "Enter Previous Month\nExample: 05"
                    );

            String m2 =
                    JOptionPane.showInputDialog(
                            frame,
                            "Enter Current Month\nExample: 06"
                    );

            String result =

                    Backend.compareMonths(
                            m1,
                            m2
                    );

            JOptionPane.showMessageDialog(
                    frame,
                    result
            );
        });

        // ================= BUDGET =================

        budgetBtn.addActionListener(e -> {

            try {

                double budget =

                        Double.parseDouble(

                                JOptionPane.showInputDialog(
                                        frame,
                                        "Enter Monthly Budget"
                                )
                        );

                Backend.setBudget(budget);

                refreshCards();

                JOptionPane.showMessageDialog(
                        frame,
                        "Budget Saved"
                );

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        frame,
                        "Invalid Input"
                );
            }
        });

        // ================= BUDGET STATUS =================

        budgetStatusBtn.addActionListener(e -> {

            JOptionPane.showMessageDialog(

                    frame,

                    Backend.getBudgetStatus()
            );
        });

        // ================= LOGOUT =================

        logoutBtn.addActionListener(e -> {

            frame.dispose();

            loginScreen();
        });

        frame.setVisible(true);
    }
}