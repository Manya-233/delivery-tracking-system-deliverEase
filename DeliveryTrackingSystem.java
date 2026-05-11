package com.project;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DeliveryTrackingSystem extends JFrame implements ActionListener {

    // ============================================================
    // DATABASE VARIABLES
    // ============================================================

    java.sql.Connection con;

    // ============================================================
    // LOGIN COMPONENTS
    // ============================================================

    JComboBox<String> roleBox;

    JTextField loginEmail;
    JPasswordField loginPassword;
    JButton loginButton;
    JButton signupButton;

    // ============================================================
    // SIGNUP COMPONENTS
    // ============================================================

    JFrame signupFrame;
    JTextField signupName;
    JTextField signupEmail;
    JPasswordField signupPassword;
    JButton createAccountButton;
    JButton gotoPlaceOrderButton;

    // ============================================================
    // PLACE ORDER COMPONENTS
    // ============================================================

    JFrame orderFrame;
    JLabel dateLabel;
    JSpinner dateSpin;
    JComboBox<String> productBox;
    JTextField contactField;
    JComboBox<String> addresss;

    JButton orderNowButton;
    JButton showOrdersButton;

    // ============================================================
    // CUSTOMER ORDERS COMPONENTS
    // ============================================================

    JFrame customerOrdersFrame;

    JTable customerTable;
    DefaultTableModel customerModel;

    JButton customerPlaceOrderButton;

    // ============================================================
    // AGENT COMPONENTS
    // ============================================================

    JFrame agentFrame;

    JTextField updateOrderIdField;

    JButton updateStatusButton;

    JTable agentTable;
    DefaultTableModel agentModel;

    // ============================================================
    // ADMIN COMPONENTS
    // ============================================================

    JFrame adminFrame;

    JSpinner adminDatePlacedField;
    JComboBox<String> statusBox;
    JComboBox<String> addressBox;
    
    JButton PendingOrders;
    JSpinner deliveryDateField;

    JButton assignAgentButton;
    JButton refreshButton;
    JButton seeOrdersButton;
    JTable adminTable;
    DefaultTableModel adminModel;

    JButton openAssignPanelButton;

    JFrame assignFrame;

    // ============================================================
    // GLOBAL VARIABLES
    // ============================================================

    String currentAgentName = "";
    String currentCustomerEmail = "";

    // ============================================================
    // CONSTRUCTOR
    // ============================================================

    public DeliveryTrackingSystem() {

        connectDatabase(); 

        setTitle("Delivery Tracking System");
        setSize(500, 400);
        setLayout(null);

        JLabel title = new JLabel("DELIVERY TRACKING SYSTEM : DELIVEREASE");
        title.setBounds(120, 20, 300, 30);
        add(title);

        JLabel roleLabel = new JLabel("Select Role");
        roleLabel.setBounds(50, 80, 100, 30);
        add(roleLabel);

        String roles[] = {"Customer", "Agent", "Admin"};
        roleBox = new JComboBox<>(roles);
        roleBox.setBounds(180, 80, 200, 30);
        add(roleBox);

        JLabel emailLabel = new JLabel("Enter Email");
        emailLabel.setBounds(50, 130, 100, 30);
        add(emailLabel);

        loginEmail = new JTextField();
        loginEmail.setBounds(180, 130, 200, 30);
        add(loginEmail);

        JLabel passwordLabel = new JLabel("Enter Password");
        passwordLabel.setBounds(50, 180, 120, 30);
        add(passwordLabel);

        loginPassword = new JPasswordField();
        loginPassword.setBounds(180, 180, 200, 30);
        add(loginPassword);

        loginButton = new JButton("Login");
        loginButton.setBounds(120, 250, 100, 40);
        add(loginButton);

        signupButton = new JButton("Signup");
        signupButton.setBounds(250, 250, 100, 40);
        add(signupButton);

        loginButton.addActionListener(this);
        signupButton.addActionListener(this);

        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    // ============================================================
    // DATABASE CONNECTION
    // ============================================================

    public void connectDatabase() {

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/delivery_system",
                    "root",
                    "root"
            );

            System.out.println("Database Connected");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ============================================================
    // ACTION PERFORMED
    // ============================================================

    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == loginButton) {
            loginUser();
        }

        if (e.getSource() == signupButton) {
            openSignupPanel();
        }
    }

    // ============================================================
    // LOGIN METHOD
    // ============================================================

    public void loginUser() {

        String role = roleBox.getSelectedItem().toString();

        String email = loginEmail.getText().trim();
        String password = String.valueOf(loginPassword.getPassword()).trim();

        // ========================================================
        // CUSTOMER LOGIN
        // ========================================================

        if (role.equals("Customer")) {

            try {

                String query = "SELECT * FROM customers WHERE email=? AND password=?";

                PreparedStatement pst = con.prepareStatement(query);

                pst.setString(1, email);
                pst.setString(2, password);

                ResultSet rs = pst.executeQuery();

                if (rs.next()) {

                    currentCustomerEmail = email;

                    JOptionPane.showMessageDialog(this, "Customer Login Successful");

                    openCustomerOrdersPanel();

                } else {

                    JOptionPane.showMessageDialog(this, "Invalid Login");
                }

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        // ========================================================
        // AGENT LOGIN
        // ========================================================

        else if (role.equals("Agent")) {

            try {

                String query = "SELECT * FROM agents WHERE email=? AND password=?";

                PreparedStatement pst = con.prepareStatement(query);

                pst.setString(1, email);
                pst.setString(2, password);

                ResultSet rs = pst.executeQuery();

                if(rs.next()) {

                    currentAgentName = rs.getString("agent_name");

                    JOptionPane.showMessageDialog(this, "Agent Login Successful");

                    openAgentDashboard();

                } else {

                    JOptionPane.showMessageDialog(this, "Invalid Agent Login");
                }

            } catch(Exception ex) {

                ex.printStackTrace();
            }
        }

        // ========================================================
        // ADMIN LOGIN
        // ========================================================

        else {

            try {

                String query = "SELECT * FROM admin WHERE email=? AND password=?";

                PreparedStatement pst = con.prepareStatement(query);

                pst.setString(1, email);
                pst.setString(2, password);

                ResultSet rs = pst.executeQuery();

                if (rs.next()) {

                    JOptionPane.showMessageDialog(this, "Admin Login Successful");

                    openAdminDashboard();

                } else {

                    JOptionPane.showMessageDialog(this, "Invalid Admin Login");
                }

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    // ============================================================
    // SIGNUP PANEL
    // ============================================================

    public void openSignupPanel() {

        signupFrame = new JFrame("Signup");
        signupFrame.setSize(400, 400);
        signupFrame.setLayout(null);

        JLabel nameLabel = new JLabel("Enter Name");
        nameLabel.setBounds(50, 50, 100, 30);
        signupFrame.add(nameLabel);

        signupName = new JTextField();
        signupName.setBounds(180, 50, 150, 30);
        signupFrame.add(signupName);

        JLabel emailLabel = new JLabel("Enter Email");
        emailLabel.setBounds(50, 100, 100, 30);
        signupFrame.add(emailLabel);

        signupEmail = new JTextField();
        signupEmail.setBounds(180, 100, 150, 30);
        signupFrame.add(signupEmail);

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setBounds(50, 150, 100, 30);
        signupFrame.add(passwordLabel);

        signupPassword = new JPasswordField();
        signupPassword.setBounds(180, 150, 150, 30);
        signupFrame.add(signupPassword);

        createAccountButton = new JButton("Sign In");
        createAccountButton.setBounds(120, 220, 120, 40);
        signupFrame.add(createAccountButton);

        JLabel message = new JLabel("Place your first order");
        message.setBounds(120, 280, 150, 30);
        signupFrame.add(message);

        gotoPlaceOrderButton = new JButton("Place Order");
        gotoPlaceOrderButton.setBounds(120, 320, 120, 30);
        signupFrame.add(gotoPlaceOrderButton);

        createAccountButton.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {

                try {

                    String query = "INSERT INTO customers(name,email,password) VALUES(?,?,?)";

                    PreparedStatement pst = con.prepareStatement(query);

                    pst.setString(1, signupName.getText().trim());
                    pst.setString(2, signupEmail.getText().trim());
                    pst.setString(3, String.valueOf(signupPassword.getPassword()).trim());

                    pst.executeUpdate();

                    JOptionPane.showMessageDialog(signupFrame, "Account Created");

                    currentCustomerEmail = signupEmail.getText();

                    loginEmail.setText(signupEmail.getText());

                    loginPassword.setText(
                            String.valueOf(signupPassword.getPassword())
                    );

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        gotoPlaceOrderButton.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {

                openPlaceOrderPanel();
            }
        });

        signupFrame.setVisible(true);
    }

    // ============================================================
    // PLACE ORDER PANEL
    // ============================================================

    public void openPlaceOrderPanel() {

        orderFrame = new JFrame("Place Order");
        orderFrame.setSize(500, 500);
        orderFrame.setLayout(null);
        
        JLabel dateLabel = new JLabel("Enter Date");
        dateLabel.setBounds(50, 50, 100, 30);
        orderFrame.add(dateLabel);
  
        SpinnerDateModel model =
        		new SpinnerDateModel();

        		dateSpin =
        		new JSpinner(model);

        		JSpinner.DateEditor editor =
        		new JSpinner.DateEditor(
        		dateSpin,
        		"dd-MM-yyyy");

        		dateSpin.setEditor(editor);

        		dateSpin.setBounds(
        		180,50,200,30);

        		orderFrame.add(dateSpin);

        JLabel productLabel = new JLabel("Select Product");
        productLabel.setBounds(50, 100, 120, 30);
        orderFrame.add(productLabel);

        String products[] = {
                "Clothes",
                "Footwear",
                "Electronics",
                "Appliances",
                "Home Goods",
                "Cosmetics",
                "Books",
                "Groceries"
        };

        productBox = new JComboBox<>(products);
        productBox.setBounds(180, 100, 200, 30);
        orderFrame.add(productBox);

        JLabel contactLabel = new JLabel("Enter Contact");
        contactLabel.setBounds(50, 150, 120, 30);
        orderFrame.add(contactLabel);

        contactField = new JTextField();
        contactField.setBounds(180, 150, 200, 30);
        orderFrame.add(contactField);

        JLabel addressLabel = new JLabel("Select Address");
        addressLabel.setBounds(50, 200, 120, 30);
        orderFrame.add(addressLabel);
        
        String addresses[] = {
                "MP Nagar, Bhopal",
                "Vijay Nagar, Indore",
                "Connaught Place, Delhi",
                "Andheri, Mumbai",
                "Shivaji Nagar, Pune"
        };
        
        addresss = new JComboBox<>(addresses);
        addresss.setBounds(180, 200, 200, 30);
        orderFrame.add(addresss);

        orderNowButton = new JButton("Order Now");
        orderNowButton.setBounds(150, 270, 150, 40);
        orderFrame.add(orderNowButton);

        JLabel ordersMessage = new JLabel("Show My Orders");
        ordersMessage.setBounds(150, 330, 150, 30);
        orderFrame.add(ordersMessage);

        showOrdersButton = new JButton("Orders");
        showOrdersButton.setBounds(170, 370, 120, 30);
        orderFrame.add(showOrdersButton);

        orderNowButton.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {

                try {

                    String query = "INSERT INTO orders(customer_email,product,contact,address,order_date,status,agent_name,delivery_date) VALUES(?,?,?,?,?,?,?,?)";

                    PreparedStatement pst = con.prepareStatement(query);

                    pst.setString(1, currentCustomerEmail);
                    pst.setString(2, productBox.getSelectedItem().toString());
                    pst.setString(3, contactField.getText());
                    pst.setString(4, addresss.getSelectedItem().toString());
                    
                    Date selectedDate =
                    		(Date) dateSpin.getValue();

                    		SimpleDateFormat sdf =
                    		new SimpleDateFormat("dd-MM-yyyy");

                    		String formattedDate =
                    		sdf.format(selectedDate);

                    		pst.setString(5, formattedDate);

                    pst.setString(6, "Pending");
                    pst.setString(7, "Not Assigned");
                    pst.setString(8, "Not Assigned");

                    pst.executeUpdate();

                    JOptionPane.showMessageDialog(orderFrame, "Order Placed Successfully");

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        showOrdersButton.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {

                openCustomerOrdersPanel();
            }
        });

        orderFrame.setVisible(true);
    }

    // ============================================================
    // CUSTOMER ORDERS PANEL
    // ============================================================

    public void openCustomerOrdersPanel() {

        customerOrdersFrame = new JFrame("My Orders");
        customerOrdersFrame.setSize(700, 500);
        customerOrdersFrame.setLayout(new BorderLayout());

        String columns[] = {
                "Order ID",
                "Product",
                "Address",
                "Status",
                "Agent",
                "Delivery Date"
        };

        customerModel = new DefaultTableModel(columns, 0);

        customerTable = new JTable(customerModel);

        JScrollPane scrollPane = new JScrollPane(customerTable);

        customerOrdersFrame.add(scrollPane, BorderLayout.CENTER);

        customerPlaceOrderButton = new JButton("Place Order");

        customerOrdersFrame.add(customerPlaceOrderButton, BorderLayout.SOUTH);

        try {

            String query = "SELECT * FROM orders WHERE customer_email=?";

            PreparedStatement pst = con.prepareStatement(query);

            pst.setString(1, currentCustomerEmail);

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {

                customerModel.addRow(new Object[]{
                        rs.getInt("order_id"),
                        rs.getString("product"),
                        rs.getString("address"),
                        rs.getString("status"),
                        rs.getString("agent_name"),
                        rs.getString("delivery_date")
                });
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }

        customerPlaceOrderButton.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {

                openPlaceOrderPanel();
            }
        });

        customerOrdersFrame.setVisible(true);
    }

    // ============================================================
    // AGENT DASHBOARD
    // ============================================================

    public void openAgentDashboard() {

        agentFrame = new JFrame("Agent Dashboard");
        agentFrame.setSize(700, 500);
        agentFrame.setLayout(null);

        String columns[] = {
                "Order ID",
                "customer_email",
                "Product",
                "Contact",
                "Delivery Date",
                "Status"
        };

        agentModel = new DefaultTableModel(columns, 0);

        agentTable = new JTable(agentModel);

        JScrollPane pane = new JScrollPane(agentTable);

        pane.setBounds(30, 30, 600, 250);

        agentFrame.add(pane);

        try {

            String query =
            "SELECT * FROM orders WHERE agent_name=?";

            PreparedStatement pst =
            con.prepareStatement(query);

            pst.setString(1, currentAgentName);

            ResultSet rs = pst.executeQuery();

            while(rs.next()) {

                agentModel.addRow(new Object[] {

                        rs.getInt("order_id"),
                        rs.getString("customer_email"),
                        rs.getString("product"),
                        rs.getString("Contact"),
                        rs.getString("delivery_date"),
                        rs.getString("status")
                });
            }

        } catch(Exception ex) {

            ex.printStackTrace();
        }

        JLabel orderIdLabel = new JLabel("Enter Order ID");
        orderIdLabel.setBounds(30, 330, 150, 30);
        agentFrame.add(orderIdLabel);

        updateOrderIdField = new JTextField();
        updateOrderIdField.setBounds(180, 330, 150, 30);
        agentFrame.add(updateOrderIdField);

        updateStatusButton = new JButton("Delivered");
        updateStatusButton.setBounds(400, 330, 150, 30);
        agentFrame.add(updateStatusButton);

        updateStatusButton.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {

                try {

                    String query = "UPDATE orders SET status='Delivered' WHERE order_id=? AND agent_name=?";

                    PreparedStatement pst = con.prepareStatement(query);

                    pst.setInt(1, Integer.parseInt(updateOrderIdField.getText()));
                    pst.setString(2, currentAgentName);
                    int r = pst.executeUpdate();
                    System.out.print("rows"+r);
                    JOptionPane.showMessageDialog(agentFrame, "Status Updated");
                    loadAgentOrders();

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });
        agentFrame.setVisible(true);
    }
     public void loadAgentOrders()
    {
        try
        {	
            DefaultTableModel model =
            (DefaultTableModel)agentTable.getModel();

            model.setRowCount(0);

            Connection con =
            DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/delivery_system",
            "root",
            "root");

            PreparedStatement pst =
            		con.prepareStatement(
            		"SELECT * FROM orders WHERE agent_name=? AND status =?");

            		pst.setString(1, currentAgentName);
            		pst.setString(2, "Out For Delivery");

            		ResultSet rs = pst.executeQuery();
            		
            while(rs.next())
            {
                String data[] = {

                    rs.getString("order_id"),
                    rs.getString("customer_email"),
                    rs.getString("product"),
                    rs.getString("contact"),
                    rs.getString("address"),
                    rs.getString("delivery_date"),
                    rs.getString("status")
                };

                model.addRow(data);
            }

            con.close();
        }

        catch(Exception e)
        {
            e.printStackTrace();
        }
    } 

    // ============================================================
    // ADMIN DASHBOARD
    // ============================================================

    public void openAdminDashboard() {

        adminFrame = new JFrame("Admin Dashboard");
        adminFrame.setSize(1400,700);
        adminFrame.setLayout(null);

        String columns[] = {
                "Order ID",
                "Customer Email",
                "Product",
                "Contact",
                "Address",
                "Order Date",
                "Status",
                "Agent",
                "Delivery Date"
        };

        adminModel = new DefaultTableModel(columns, 0);
        adminModel.setRowCount(0);
        adminTable = new JTable(adminModel);

        JScrollPane pane = new JScrollPane(adminTable);
        pane.setBounds(20,20,1320,500);
        adminFrame.add(pane, BorderLayout.CENTER);

        openAssignPanelButton = new JButton("Assign Agent");
        openAssignPanelButton.setBounds(420,560,160,40);
        refreshButton = new JButton("Refresh");
        refreshButton.setBounds(650,560,160,40);
        adminFrame.add(openAssignPanelButton);
        adminFrame.add(refreshButton);
        
        PendingOrders = new JButton("Pending Orders");
        PendingOrders.setBounds(850,560,160,40);
        adminFrame.add(PendingOrders);

        try {

            String query = "SELECT * FROM orders";

            PreparedStatement pst = con.prepareStatement(query);

            ResultSet rs = pst.executeQuery();

            while(rs.next()) {

                adminModel.addRow(new Object[] {

                        rs.getInt("order_id"),
                        rs.getString("customer_email"),
                        rs.getString("product"),
                        rs.getString("Contact"),
                        rs.getString("address"),
                        rs.getString("order_date"),
                        rs.getString("status"),
                        rs.getString("agent_name"),
                        rs.getString("delivery_date")
                });
            }

        } catch(Exception ex) {

            ex.printStackTrace();
        }

        openAssignPanelButton.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {

                openAssignAgentPanel();
            }
        });
        refreshButton.addActionListener(new ActionListener()
        {
            public void actionPerformed(ActionEvent e)
            {
                loadOrders();

                JOptionPane.showMessageDialog(
                adminFrame,
                "Dashboard Refreshed");
            }
        });
        
        PendingOrders.addActionListener(new ActionListener()
        {
            public void actionPerformed(ActionEvent e)
            {
                loadPendingOrders();

            }
        });

        adminFrame.setVisible(true);
    }
    
    public void loadOrders()
    {
        try
        {
            DefaultTableModel model =
            (DefaultTableModel)adminTable.getModel();

            model.setRowCount(0);

            Connection con = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/delivery_system",
            "root",
            "root");

            Statement st = con.createStatement();

            ResultSet rs =
            st.executeQuery("SELECT * FROM orders");

            while(rs.next())
            {
                String data[] = {

                    rs.getString("order_id"),
                    rs.getString("customer_email"),
                    rs.getString("product"),
                    rs.getString("contact"),
                    rs.getString("address"),
                    rs.getString("order_date"),
                    rs.getString("status"),
                    rs.getString("agent_name"),
                    rs.getString("delivery_date")
                };

                model.addRow(data);
            }

            con.close();
        }

        catch(Exception e)
        {
            e.printStackTrace();
        }
    }
    
    public void loadPendingOrders()
    {
        try
        {
            DefaultTableModel modell =
            (DefaultTableModel)adminTable.getModel();

            modell.setRowCount(0);

            Connection con = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/delivery_system",
            "root",
            "root");

            Statement st = con.createStatement();

            ResultSet rs =
            st.executeQuery("SELECT * FROM orders WHERE Status=\"Pending\"");

            while(rs.next())
            {
                String data[] = {

                    rs.getString("order_id"),
                    rs.getString("customer_email"),
                    rs.getString("product"),
                    rs.getString("contact"),
                    rs.getString("address"),
                    rs.getString("order_date"),
                    rs.getString("status"),
                    rs.getString("agent_name"),
                    rs.getString("delivery_date")
                };

                modell.addRow(data);
            }

            con.close();
        }

        catch(Exception e)
        {
            e.printStackTrace();
        }
    }

    // ============================================================
    // ASSIGN AGENT PANEL
    // ============================================================

    public void openAssignAgentPanel() {

        assignFrame = new JFrame("Assign Agent");

        assignFrame.setSize(600,500);

        assignFrame.setLayout(null);

        JLabel datePlacedLabel =
        new JLabel("Enter Date Placed");

        datePlacedLabel.setBounds(30,30,150,30);

        assignFrame.add(datePlacedLabel);
        
        SpinnerDateModel modell = new SpinnerDateModel();
        adminDatePlacedField = new JSpinner(modell);
        JSpinner.DateEditor edit = new JSpinner.DateEditor(adminDatePlacedField,
        		"dd-MM-yyyy");
        adminDatePlacedField.setEditor(edit);
        adminDatePlacedField.setBounds(220,30,200,30);
        assignFrame.add(adminDatePlacedField);

        JLabel statusLabel = new JLabel("Select Status");

        statusLabel.setBounds(30,80,150,30);

        assignFrame.add(statusLabel);

        String statuses[] = {
                "Pending",
                "Out For Delivery",
                "Shipped"
        };

        statusBox = new JComboBox<>(statuses);

        statusBox.setBounds(220,80,200,30);

        assignFrame.add(statusBox);

        JLabel addressLabel = new JLabel("Select Address");

        addressLabel.setBounds(30,130,150,30);

        assignFrame.add(addressLabel);

        String addresses[] = {
                "MP Nagar, Bhopal",
                "Vijay Nagar, Indore",
                "Connaught Place, Delhi",
                "Andheri, Mumbai",
                "Shivaji Nagar, Pune"
        };

        addressBox = new JComboBox<>(addresses);

        addressBox.setBounds(220,130,200,30);

        assignFrame.add(addressBox);

        JLabel deliveryDateLabel = new JLabel("Assign Date");

        deliveryDateLabel.setBounds(30,180,150,30);

        assignFrame.add(deliveryDateLabel);

        SpinnerDateModel mod = new SpinnerDateModel();
        deliveryDateField = new JSpinner(mod);
        JSpinner.DateEditor edito = new JSpinner.DateEditor(deliveryDateField,
        		"dd-MM-yyyy");
        deliveryDateField.setEditor(edito);
        
        deliveryDateField.setBounds(220,180,200,30);
        assignFrame.add(deliveryDateField);

        assignAgentButton = new JButton("Assign Agent");

        assignAgentButton.setBounds(180,260,180,40);

        assignFrame.add(assignAgentButton);
        
        seeOrdersButton = new JButton("See All Orders");

        seeOrdersButton.setBounds(180,320,180,35);

        assignFrame.add(seeOrdersButton);

        assignAgentButton.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {

                try {

                    String query =
                    "UPDATE orders SET status=?, agent_name=?, delivery_date=? WHERE order_date=? AND address=?";

                    PreparedStatement pst = con.prepareStatement(query);

                    pst.setString(1, statusBox.getSelectedItem().toString());

                    String selectedAddress = addressBox.getSelectedItem().toString();

                    String assignedAgent = "";

                    if(selectedAddress.equals("MP Nagar, Bhopal")) {

                        assignedAgent = "Bhavya";
                    }

                    else if(selectedAddress.equals("Vijay Nagar, Indore")) {

                        assignedAgent = "Aman";
                    }

                    else if(selectedAddress.equals("Connaught Place, Delhi")) {

                        assignedAgent = "Vikas";
                    }

                    else if(selectedAddress.equals("Andheri, Mumbai")) {

                        assignedAgent = "Rohan";
                    }

                    else if(selectedAddress.equals("Shivaji Nagar, Pune")) {

                        assignedAgent = "Vivaan";
                    }

                    pst.setString(2, assignedAgent);

                    Date selectedDate =
                    		(Date) adminDatePlacedField.getValue();

                    		SimpleDateFormat sdf =
                    		new SimpleDateFormat("dd-MM-yyyy");

                    		String formattedDate =
                    		sdf.format(selectedDate);

                    		pst.setString(3, formattedDate);
                    		
                    Date selectDte =
                    				(Date) deliveryDateField.getValue();

                    				SimpleDateFormat sd =
                    				new SimpleDateFormat("dd-MM-yyyy");

                    				String formatDte =
                    				sdf.format(selectedDate);

                    				pst.setString(4, formattedDate);

                    pst.setString(5, addressBox.getSelectedItem().toString());

                    pst.executeUpdate();
                    adminModel.setRowCount(0);

                    String refreshQuery = "SELECT * FROM orders";

                    PreparedStatement refreshPst =
                    con.prepareStatement(refreshQuery);

                    ResultSet refreshRs =
                    refreshPst.executeQuery();

                    while(refreshRs.next()) {

                        adminModel.addRow(new Object[] {

                                refreshRs.getInt("order_id"),
                                refreshRs.getString("customer_email"),
                                refreshRs.getString("product"),
                                refreshRs.getString("contact"),
                                refreshRs.getString("address"),
                                refreshRs.getString("order_date"),
                                refreshRs.getString("status"),
                                refreshRs.getString("agent_name"),
                                refreshRs.getString("delivery_date")
                                
                        });
                    }
                    
                    JOptionPane.showMessageDialog(assignFrame, "Orders Assigned to "
                    +assignedAgent);

                } catch(Exception ex) {

                    ex.printStackTrace();
                }
            }
        });
        
        seeOrdersButton.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {

                assignFrame.dispose();
                
                adminFrame.dispose();
                openAdminDashboard();
            }
        });
        
        assignFrame.setVisible(true);
    }  
    
public static void main(String[] args) {

        new DeliveryTrackingSystem();
    }
}


