
import java.awt.Color;
import java.awt.Component;
import java.sql.Statement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import java.sql.PreparedStatement;
import javax.swing.table.DefaultTableModel;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import javax.swing.JFrame;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.general.DefaultPieDataset;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.awt.print.Printable;
import java.awt.print.PageFormat;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.io.File;

public class StudentReport extends javax.swing.JFrame {

//    private static final String DATABASE_URL = "jdbc:sqlite:F:/Dear_Database";
    String currentDir = new File(System.getProperty("user.dir")).getAbsolutePath();       
    String DATABASE_URL = "jdbc:sqlite:" + currentDir + "/Dear_Database.sql";
    private Connection connection;
    private DefaultTableModel tableModel;
    public String name, id, percentage;

    public StudentReport() {
        initComponents();
        initDatabase();
        loadTableData();
        initializeTableModel();
        panelGradient2.addColor(new ModelColor(Color.decode("#0f172a"), 1f));

    }

    public StudentReport(String studentId) {
        initComponents();
        initDatabase();
        initializeTableModel();
        loadTableData();
        loadStudentData(studentId);
        panelGradient2.addColor(new ModelColor(Color.decode("#0f172a"), 0f), new ModelColor(Color.decode("#0f172a"), 0.12f), new ModelColor(Color.decode("#0f172b"), 0.35f), new ModelColor(Color.decode("#0f172a"), 1f));
//        panelGradient2.addColor(new ModelColor(Color.decode("#0f172a"), 0f));

    }

    private void initDatabase() {
        try {
            connection = DriverManager.getConnection(DATABASE_URL);
            System.out.println("Connected to the database.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database connection failed: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadStudentData(String studentId) {
        String query = "SELECT * FROM Dear_Database WHERE ID = ?";
        DefaultTableModel model = (DefaultTableModel) studentTable.getModel();
        model.setRowCount(0); // Clear existing rows

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, studentId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                // Replace column names with your actual database column names
                Object[] row = {
                    rs.getString("ID"),
                    rs.getString("Name"),
                    rs.getString("Marks"),
                    rs.getString("Report"),
                    rs.getString("Percentage")
                };
                model.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading student data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        name = (String) model.getValueAt(0, 0); // Column 0 is "Name"
        id = (String) model.getValueAt(0, 1); // Column 1 is "ID"
        percentage = (String) model.getValueAt(0, 4); // Column 2 is "Percentage"
        System.out.println(name);
        System.out.println(id);
        System.out.println(percentage);
        Name_Field.setText(name);
        Id_Field.setText(id);
        PercentageField.setText(percentage);

    }

    // GUI initialization and other methods here...
    private void initializeTableModel() {
        tableModel = new DefaultTableModel();
        ST_Table.setModel(tableModel);
    }

    private String[] getColumnNames() {
        try (Statement statement = connection.createStatement()) {
            ResultSet rs = statement.executeQuery("PRAGMA table_info(Dear_Database)");
            ArrayList<String> columnNames = new ArrayList<>();
            while (rs.next()) {
                columnNames.add(rs.getString("name"));
            }
            System.out.println("Array names collected");
            return columnNames.toArray(new String[0]);
        } catch (SQLException e) {
            e.printStackTrace();
            return new String[]{};
        }
        //System.out.println("Array names collected");
    }

    private void loadTableData() {
        tableModel.setRowCount(0);
        tableModel.setColumnCount(0);
        String[] columnNames = getColumnNames();

        for (String columnName : columnNames) {
            tableModel.addColumn(columnName);
        }

        try (Statement statement = connection.createStatement()) {
            ResultSet rs = statement.executeQuery("SELECT * FROM Dear_Database");
            while (rs.next()) {
                Object[] row = new Object[columnNames.length];
                for (int i = 0; i < columnNames.length; i++) {
                    row[i] = rs.getObject(columnNames[i]);
                }
                tableModel.addRow(row);
            }
            System.out.println("Table data loaded");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelGradient1 = new PanelGradient();
        jScrollPane1 = new javax.swing.JScrollPane();
        St_table = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        panelGradient2 = new PanelGradient();
        jScrollPane2 = new javax.swing.JScrollPane();
        ST_Table = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        PercentageField = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        CreateChart = new Button_Gradient();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        Name_Field = new javax.swing.JTextField();
        Id_Field = new javax.swing.JTextField();
        PrintReport = new Button_Gradient();
        jScrollPane3 = new javax.swing.JScrollPane();
        studentTable = new javax.swing.JTable();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        button_Gradient1 = new Button_Gradient();

        javax.swing.GroupLayout panelGradient1Layout = new javax.swing.GroupLayout(panelGradient1);
        panelGradient1.setLayout(panelGradient1Layout);
        panelGradient1Layout.setHorizontalGroup(
            panelGradient1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1072, Short.MAX_VALUE)
        );
        panelGradient1Layout.setVerticalGroup(
            panelGradient1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 588, Short.MAX_VALUE)
        );

        St_table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Name", "Marks", "Report", "Percentage", "Lecture"
            }
        ));
        jScrollPane1.setViewportView(St_table);

        jLabel1.setText("jLabel1");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        ST_Table.setBackground(new java.awt.Color(24, 35, 65));
        ST_Table.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(48, 101, 141), 2));
        ST_Table.setForeground(new java.awt.Color(255, 255, 255));
        ST_Table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Name", "Marks", "Report", "Percentage", "Lecture1"
            }
        ));
        jScrollPane2.setViewportView(ST_Table);

        jLabel2.setBackground(new java.awt.Color(255, 255, 255));
        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("My Report");
        jLabel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 153), 20));

        PercentageField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                PercentageFieldActionPerformed(evt);
            }
        });

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("Percentage:");

        CreateChart.setText("Create Pie Chart");
        CreateChart.setColor1(new java.awt.Color(0, 0, 102));
        CreateChart.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        CreateChart.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                CreateChartActionPerformed(evt);
            }
        });

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("Roll:");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("Name:");

        Name_Field.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                Name_FieldActionPerformed(evt);
            }
        });

        Id_Field.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                Id_FieldActionPerformed(evt);
            }
        });

        PrintReport.setText("PrintReport");
        PrintReport.setActionCommand("");
        PrintReport.setColor1(new java.awt.Color(0, 0, 204));
        PrintReport.setColor2(new java.awt.Color(0, 153, 153));
        PrintReport.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        PrintReport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                PrintReportActionPerformed(evt);
            }
        });

        studentTable.setBackground(new java.awt.Color(24, 35, 65));
        studentTable.setForeground(new java.awt.Color(255, 255, 255));
        studentTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Name", "Marks", "Report", "Percentage"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane3.setViewportView(studentTable);

        jLabel6.setFont(new java.awt.Font("Segoe UI", 3, 24)); // NOI18N
        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel6.setText("Your Report");

        jLabel7.setFont(new java.awt.Font("Segoe UI", 3, 24)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel7.setText("Combined Report");

        button_Gradient1.setText("Back");
        button_Gradient1.setColor1(new java.awt.Color(0, 102, 102));
        button_Gradient1.setColor2(new java.awt.Color(0, 51, 51));
        button_Gradient1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        button_Gradient1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                button_Gradient1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelGradient2Layout = new javax.swing.GroupLayout(panelGradient2);
        panelGradient2.setLayout(panelGradient2Layout);
        panelGradient2Layout.setHorizontalGroup(
            panelGradient2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelGradient2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(panelGradient2Layout.createSequentialGroup()
                .addGap(59, 59, 59)
                .addComponent(button_Gradient1, javax.swing.GroupLayout.PREFERRED_SIZE, 225, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(90, 90, 90)
                .addComponent(CreateChart, javax.swing.GroupLayout.DEFAULT_SIZE, 280, Short.MAX_VALUE)
                .addGap(152, 152, 152)
                .addComponent(PrintReport, javax.swing.GroupLayout.PREFERRED_SIZE, 222, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelGradient2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelGradient2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, 582, Short.MAX_VALUE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(panelGradient2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(Id_Field, javax.swing.GroupLayout.DEFAULT_SIZE, 228, Short.MAX_VALUE)
                    .addComponent(Name_Field)
                    .addComponent(PercentageField))
                .addGap(86, 86, 86))
            .addGroup(panelGradient2Layout.createSequentialGroup()
                .addComponent(jScrollPane3)
                .addContainerGap())
            .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(panelGradient2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(panelGradient2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2)
                .addContainerGap())
        );
        panelGradient2Layout.setVerticalGroup(
            panelGradient2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelGradient2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel7)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel6)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(65, 65, 65)
                .addGroup(panelGradient2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, 45, Short.MAX_VALUE)
                    .addComponent(Name_Field))
                .addGap(18, 18, 18)
                .addGroup(panelGradient2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(Id_Field)
                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, 43, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(panelGradient2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(PercentageField, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(35, 35, 35)
                .addGroup(panelGradient2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelGradient2Layout.createSequentialGroup()
                        .addComponent(PrintReport, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(panelGradient2Layout.createSequentialGroup()
                        .addGroup(panelGradient2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(button_Gradient1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(CreateChart, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(22, 22, 22))))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(panelGradient2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelGradient2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void PercentageFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_PercentageFieldActionPerformed
        // TODO add your handling code here:
    PercentageField.setText(percentage);
    }//GEN-LAST:event_PercentageFieldActionPerformed

    private void CreateChartActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CreateChartActionPerformed
        // TODO add your handling code here:
        try {
            // Read the input percentage from the text field
            // Read and clean the input
        String percentageText = PercentageField.getText().trim();  // Trim to remove extra spaces

        // Remove percentage sign if present
        if (percentageText.endsWith("%")) {
            percentageText = percentageText.substring(0, percentageText.length() - 1).trim();
        }
            double givenPercentage = Double.parseDouble(percentageText);

            // Validate the percentage
            if (givenPercentage < 0 || givenPercentage > 100) {
                JOptionPane.showMessageDialog(this, "Please enter a percentage between 0 and 100.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Calculate the remainder percentage
            double remainingPercentage = 100 - givenPercentage;

            // Create the pie chart dataset
            DefaultPieDataset dataset = new DefaultPieDataset();
            dataset.setValue("Present Percentage", givenPercentage);
            dataset.setValue("Absent Percentage", remainingPercentage);

            // Generate the pie chart
            JFreeChart chart = ChartFactory.createPieChart(
                    "Percentage Pie Chart",
                    dataset,
                    true, // Include legend
                    true, // Include tooltips
                    false // No URLs
            );

            // Display the chart in a new JFrame
            ChartPanel chartPanel = new ChartPanel(chart);
            JFrame chartFrame = new JFrame("Pie Chart");
            chartFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            chartFrame.add(chartPanel);
            chartFrame.pack();
            chartFrame.setVisible(true);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid numeric percentage.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_CreateChartActionPerformed

    private void PrintReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_PrintReportActionPerformed
        // TODO add your handling code here
        PrinterJob printerJob = PrinterJob.getPrinterJob();
        printerJob.setPrintable((graphics, pageFormat, pageIndex) -> {
            if (pageIndex > 0) {
                return Printable.NO_SUCH_PAGE;
            }
            Graphics2D g2d = (Graphics2D) graphics;
            g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
            
 // Get the panel size
        double panelWidth = panelGradient2.getWidth();
        double panelHeight = panelGradient2.getHeight();

        // Get printable area size
        double printableWidth = pageFormat.getImageableWidth();
        double printableHeight = pageFormat.getImageableHeight();

        // Calculate scale to fit the panel into the printable area
        double scaleX = printableWidth / panelWidth;
        double scaleY = printableHeight / panelHeight;
        double scale = Math.min(scaleX, scaleY); // Keep aspect ratio

        g2d.scale(scale, scale); // Apply scaling










// Print the entire panel
            panelGradient2.printAll(g2d);
            return Printable.PAGE_EXISTS;
        });

        boolean doPrint = printerJob.printDialog();
        if (doPrint) {
            try {
                printerJob.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Print failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_PrintReportActionPerformed

    
    private void Name_FieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_Name_FieldActionPerformed
        
//    DefaultTableModel model = (DefaultTableModel) studentTable.getModel();
//    String name = (String) model.getValueAt(0, 0); // Assuming it's the first column
//    System.out.println(name);    
//    Name_Field.setText(name);
    
    
    }//GEN-LAST:event_Name_FieldActionPerformed

    private void Id_FieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_Id_FieldActionPerformed
        // TODO add your handling code here:
        Id_Field.setText(id);

    }//GEN-LAST:event_Id_FieldActionPerformed

    private void button_Gradient1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_button_Gradient1ActionPerformed
        // TODO add your handling code here:
        StudentsFrame sf=new StudentsFrame();
        sf.show();
        dispose();
    }//GEN-LAST:event_button_Gradient1ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(StudentReport.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(StudentReport.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(StudentReport.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(StudentReport.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new StudentReport().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private Button_Gradient CreateChart;
    private javax.swing.JTextField Id_Field;
    private javax.swing.JTextField Name_Field;
    private javax.swing.JTextField PercentageField;
    private Button_Gradient PrintReport;
    private javax.swing.JTable ST_Table;
    private javax.swing.JTable St_table;
    private Button_Gradient button_Gradient1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private PanelGradient panelGradient1;
    private PanelGradient panelGradient2;
    private javax.swing.JTable studentTable;
    // End of variables declaration//GEN-END:variables
}
