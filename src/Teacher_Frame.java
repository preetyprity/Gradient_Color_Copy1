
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
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.io.File;

public class Teacher_Frame extends javax.swing.JFrame {

    String currentDir = new File(System.getProperty("user.dir")).getAbsolutePath();        
    String DATABASE_URL = "jdbc:sqlite:" + currentDir + "/Dear_Database.sql";
    private Connection connection;
    private DefaultTableModel tableModel;
    
    public Teacher_Frame() {
        initComponents();
        initDatabase();
        panelGradient1.addColor(new ModelColor(Color.decode("#42047E"), 0f), new ModelColor(Color.decode("#334086"), 0.12f), new ModelColor(Color.decode("#27728D"), 0.35f), new ModelColor(Color.decode("#07F49E"), 1f));
        initializeTableModel();
        loadTableData();
        //refreshTable();
    }

    private void initDatabase() {
//        String currentDir = new File(System.getProperty("user.dir")).getAbsolutePath();
//        String DATABASE_URL = "jdbc:sqlite:" + currentDir + "/Dear_Database.db";
//        System.out.println(url);
        try {
            connection = DriverManager.getConnection(DATABASE_URL);
            System.out.println("Connected to the database.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database connection failed: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void initializeTableModel() {
        tableModel = new DefaultTableModel();
        TableMain.setModel(tableModel);
        tableModel.addTableModelListener(e -> {
            int row = e.getFirstRow();
            int column = e.getColumn();

            // Check if the modified column is a lecture column
            if (column >= 5) { // Lecture columns start from index 5
                updateMarksAndPercentage(row);
            }
        });
        TableMain.setDefaultRenderer(Object.class, new LectureCellRenderer());
    }
    public DefaultTableModel getTableModel() {
    return tableModel; // Return the table model used in Teacher_Frame
}

    private void updateMarksAndPercentage(int row) {
        int lectureCount = 0;
        int totalMarks = 0;

        // Calculate marks: Count cells with value "1" in lecture columns
        for (int col = 5; col < tableModel.getColumnCount(); col++) { // Lecture columns start from index 5
            Object value = tableModel.getValueAt(row, col);
            if (value != null && value.toString().equals("1")) {
                totalMarks++;
            }
        }

        // Update marks
        tableModel.setValueAt(totalMarks, row, 2); // Marks column is at index 2

        // Calculate percentage
        lectureCount = tableModel.getColumnCount() - 5; // Total lecture columns
        double percentage = (lectureCount > 0) ? (totalMarks * 100.0 / lectureCount) : 0;

        // Update percentage
        tableModel.setValueAt(String.format("%.2f%%", percentage), row, 4); // Percentage column is at index 4
    }

//Color Cell
    private class LectureCellRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {

            Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            if (value != null && value instanceof String) {
                String cellValue = value.toString();
                if (cellValue.equals("1")) {
                    cell.setBackground(Color.GREEN);
                    cell.setForeground(Color.BLACK); // Adjust text color for visibility
                } else if (cellValue.equals("0")) {
                    cell.setBackground(Color.RED);
                    cell.setForeground(Color.WHITE); // Adjust text color for visibility
                } else if (cellValue.equals("0.5")) {
                    cell.setBackground(Color.YELLOW);
                    cell.setForeground(Color.WHITE);
                } else {
                    cell.setBackground(Color.WHITE);
                    cell.setForeground(Color.BLACK);
                }
            } else {
                cell.setBackground(Color.WHITE);
                cell.setForeground(Color.BLACK);
            }
            return cell;
        }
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

    //load table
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
    } //load Table
    //Add New Lec Column

    private void addNewLectureColumn() {
        try (Statement statement = connection.createStatement()) {
            int lectureCount = 0;
            for (String columnName : getColumnNames()) {
                if (columnName.startsWith("L")) {
                    lectureCount++;
                }
            }

            String newColumnName = "Lecture" + (lectureCount + 1);
            String displayName = newColumnName + " (" + new SimpleDateFormat("MM-dd-yyyy").format(new Date()) + ")";
            //String displayName = newColumnName + " (" + new SimpleDateFormat("MM-dd-yyyy").format(new Date()) + ")";
            ResultSet rs = statement.executeQuery("PRAGMA table_info(Dear_database)");
            boolean columnExists = false;

            while (rs.next()) {
                if (rs.getString("name").equals(newColumnName)) {
                    columnExists = true;
                    break;
                }
            }

            if (!columnExists) {
                statement.executeUpdate("ALTER TABLE Dear_Database ADD COLUMN " + newColumnName);
                System.out.println("New column added to the database: " + newColumnName);
                tableModel.addColumn(displayName);
                System.out.println("Table a add done");
                loadTableData();
                System.out.println("New table got");
            } else {
                JOptionPane.showMessageDialog(this, "Column already exists: " + newColumnName,
                        "Warning", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    //Add New Lec Column
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jDialog1 = new javax.swing.JDialog();
        panelGradient1 = new PanelGradient();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        TableMain = new javax.swing.JTable();
        AddLecture = new Button_Gradient();
        DeleteStudent = new Button_Gradient();
        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        NameField = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        IdField = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        EmailField = new javax.swing.JTextField();
        AddStudent = new Button_Gradient();
        jPanel2 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        SearchStudent = new Button_Gradient();
        Update = new Button_Gradient();
        button_Gradient1 = new Button_Gradient();

        javax.swing.GroupLayout jDialog1Layout = new javax.swing.GroupLayout(jDialog1.getContentPane());
        jDialog1.getContentPane().setLayout(jDialog1Layout);
        jDialog1Layout.setHorizontalGroup(
            jDialog1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        jDialog1Layout.setVerticalGroup(
            jDialog1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Teacher's Frame");

        TableMain.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Name", "Marks", "Report", "Percentage", "Lecture1"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane1.setViewportView(TableMain);

        AddLecture.setText("Add Lecture");
        AddLecture.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                AddLectureActionPerformed(evt);
            }
        });

        DeleteStudent.setText("Delete Student");
        DeleteStudent.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                DeleteStudentActionPerformed(evt);
            }
        });

        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(102, 0, 102), 10));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setBackground(new java.awt.Color(0, 153, 153));
        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("Add  New  Student");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 6, 264, 56));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel3.setText("Name:");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 80, 70, 24));

        NameField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                NameFieldActionPerformed(evt);
            }
        });
        jPanel1.add(NameField, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 80, 176, -1));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel4.setText("ID:");
        jPanel1.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 150, 55, -1));

        IdField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                IdFieldActionPerformed(evt);
            }
        });
        jPanel1.add(IdField, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 150, 176, -1));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel5.setText("Email:");
        jPanel1.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 220, 73, -1));

        EmailField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                EmailFieldActionPerformed(evt);
            }
        });
        jPanel1.add(EmailField, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 220, 176, -1));

        AddStudent.setText("Add Student");
        AddStudent.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                AddStudentActionPerformed(evt);
            }
        });
        jPanel1.add(AddStudent, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 280, 177, -1));

        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(102, 0, 102), 10));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel7.setText("Search Student");

        SearchStudent.setForeground(new java.awt.Color(0, 0, 0));
        SearchStudent.setText("Press Search");
        SearchStudent.setColor1(new java.awt.Color(0, 153, 0));
        SearchStudent.setColor2(new java.awt.Color(0, 102, 0));
        SearchStudent.setFont(new java.awt.Font("Segoe UI Black", 3, 36)); // NOI18N
        SearchStudent.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                SearchStudentActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel7, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 279, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(SearchStudent, javax.swing.GroupLayout.PREFERRED_SIZE, 271, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(SearchStudent, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(103, 103, 103))
        );

        Update.setText("Update to Database");
        Update.setColor1(new java.awt.Color(0, 51, 0));
        Update.setColor2(new java.awt.Color(51, 204, 0));
        Update.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                UpdateActionPerformed(evt);
            }
        });

        button_Gradient1.setForeground(new java.awt.Color(0, 0, 0));
        button_Gradient1.setText("Previous Page");
        button_Gradient1.setColor1(new java.awt.Color(51, 0, 51));
        button_Gradient1.setColor2(new java.awt.Color(204, 0, 0));
        button_Gradient1.setFont(new java.awt.Font("Segoe UI", 3, 24)); // NOI18N
        button_Gradient1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                button_Gradient1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelGradient1Layout = new javax.swing.GroupLayout(panelGradient1);
        panelGradient1.setLayout(panelGradient1Layout);
        panelGradient1Layout.setHorizontalGroup(
            panelGradient1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelGradient1Layout.createSequentialGroup()
                .addGap(84, 84, 84)
                .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(82, 82, 82))
            .addGroup(panelGradient1Layout.createSequentialGroup()
                .addGroup(panelGradient1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, panelGradient1Layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addComponent(button_Gradient1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(panelGradient1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(panelGradient1Layout.createSequentialGroup()
                            .addGap(7, 7, 7)
                            .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(panelGradient1Layout.createSequentialGroup()
                            .addContainerGap()
                            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGroup(panelGradient1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, panelGradient1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jScrollPane1)
                        .addContainerGap())
                    .addGroup(panelGradient1Layout.createSequentialGroup()
                        .addGap(216, 216, 216)
                        .addComponent(Update, javax.swing.GroupLayout.DEFAULT_SIZE, 387, Short.MAX_VALUE)
                        .addGap(176, 176, 176))
                    .addGroup(panelGradient1Layout.createSequentialGroup()
                        .addGap(57, 57, 57)
                        .addComponent(AddLecture, javax.swing.GroupLayout.PREFERRED_SIZE, 179, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(DeleteStudent, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(125, 125, 125))))
        );
        panelGradient1Layout.setVerticalGroup(
            panelGradient1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelGradient1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelGradient1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelGradient1Layout.createSequentialGroup()
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 335, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(panelGradient1Layout.createSequentialGroup()
                        .addGap(8, 8, 8)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 569, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(Update, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 9, Short.MAX_VALUE)))
                .addGroup(panelGradient1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelGradient1Layout.createSequentialGroup()
                        .addGap(26, 26, 26)
                        .addGroup(panelGradient1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(AddLecture, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(DeleteStudent, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(panelGradient1Layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(button_Gradient1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelGradient1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelGradient1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void NameFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_NameFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_NameFieldActionPerformed

    private void IdFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_IdFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_IdFieldActionPerformed

    private void EmailFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_EmailFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_EmailFieldActionPerformed

    private void AddStudentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AddStudentActionPerformed
        // TODO add your handling code here:
        String name = NameField.getText();
        String id = IdField.getText();

        // Check if fields are not empty
        if (name.isEmpty() || id.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Please fill in both Name and ID fields", "Input Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Add data to the table
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) TableMain.getModel();
         for (int i = 0; i < model.getRowCount(); i++) {
        String existingId = model.getValueAt(i, 0).toString(); // Assuming ID is in the first column (index 0)
        if (existingId.equals(id)) {
            javax.swing.JOptionPane.showMessageDialog(this, "Student ID already exists!", "Duplicate ID", javax.swing.JOptionPane.WARNING_MESSAGE);
            return; // Stop adding duplicate entry
        }
    }
        
        
        
        
        
        
        
        model.addRow(new Object[]{id, name, null, null, null, null}); // Add a new row with ID and Name; other columns are null for now

        //Clear input fields
        NameField.setText("");
        IdField.setText("");
        EmailField.setText("");

    }//GEN-LAST:event_AddStudentActionPerformed

    private void AddLectureActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AddLectureActionPerformed
        // TODO add your handling code here:
        addNewLectureColumn();

    }//GEN-LAST:event_AddLectureActionPerformed

    private void deleteStudentById() {
        String idToDelete = JOptionPane.showInputDialog(this, "Enter the ID of the student to delete:",
                "Delete Student", JOptionPane.QUESTION_MESSAGE);

        // Check if input is valid
        if (idToDelete == null || idToDelete.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Remove from table
        boolean found = false;
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            if (tableModel.getValueAt(row, 0).toString().equals(idToDelete)) { // Assuming ID is in column 0
                tableModel.removeRow(row);
                found = true;
                break;
            }
        }

        if (!found) {
            JOptionPane.showMessageDialog(this, "No student found with ID: " + idToDelete,
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Remove from database
        try (PreparedStatement stmt = connection.prepareStatement("DELETE FROM Dear_Database WHERE ID = ?")) {
            stmt.setString(1, idToDelete);
            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, "Student with ID " + idToDelete + " deleted successfully.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete student from database. Please try again.",
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void DeleteStudentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DeleteStudentActionPerformed
        // TODO add your handling code here:
        deleteStudentById();
    }//GEN-LAST:event_DeleteStudentActionPerformed
//Save

    private void saveTableDataToDatabase() {
        try {
            connection.setAutoCommit(false); // Start transaction

            String[] columnNames = getColumnNames(); // Fetch the column names dynamically

            for (int row = 0; row < tableModel.getRowCount(); row++) {
                String studentId = tableModel.getValueAt(row, 0).toString(); // Assuming column 0 is the ID column

                // Check if the row exists in the database
                boolean rowExists;
                try (PreparedStatement checkStmt = connection.prepareStatement(
                        "SELECT COUNT(*) FROM Dear_Database WHERE ID = ?")) {
                    checkStmt.setString(1, studentId);
                    ResultSet rs = checkStmt.executeQuery();
                    rowExists = rs.next() && rs.getInt(1) > 0;
                }

                if (rowExists) {
                    // Update existing record
                    StringBuilder updateSQL = new StringBuilder("UPDATE Dear_Database SET ");
                    for (int col = 1; col < columnNames.length; col++) {
                        updateSQL.append(columnNames[col]).append(" = ?");
                        if (col < columnNames.length - 1) {
                            updateSQL.append(", ");
                        }
                    }
                    updateSQL.append(" WHERE ID = ?");

                    try (PreparedStatement updateStmt = connection.prepareStatement(updateSQL.toString())) {
                        for (int col = 1; col < columnNames.length; col++) {
                            updateStmt.setObject(col, tableModel.getValueAt(row, col));
                        }
                        updateStmt.setString(columnNames.length, studentId);
                        updateStmt.executeUpdate();
                    }
                } else {
                    // Insert new record
                    StringBuilder insertSQL = new StringBuilder("INSERT INTO Dear_Database (");
                    StringBuilder values = new StringBuilder(" VALUES (");
                    for (int col = 0; col < columnNames.length; col++) {
                        insertSQL.append(columnNames[col]);
                        values.append("?");
                        if (col < columnNames.length - 1) {
                            insertSQL.append(", ");
                            values.append(", ");
                        }
                    }
                    insertSQL.append(")").append(values).append(")");

                    try (PreparedStatement insertStmt = connection.prepareStatement(insertSQL.toString())) {
                        for (int col = 0; col < columnNames.length; col++) {
                            insertStmt.setObject(col + 1, tableModel.getValueAt(row, col));
                        }
                        insertStmt.executeUpdate();
                    }
                }
            }

            connection.commit(); // Commit transaction
            JOptionPane.showMessageDialog(this, "Table data saved to database successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            try {
                connection.rollback(); // Rollback transaction on error
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
            JOptionPane.showMessageDialog(this, "Error saving table data to database: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                connection.setAutoCommit(true); // Restore default auto-commit behavior
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    //save  
    private void UpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UpdateActionPerformed
        // TODO add your handling code here:
        saveTableDataToDatabase();
    }

    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
//    //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
//    /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
//         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
//     */
//    try {
//        for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
//            if ("Nimbus".equals(info.getName())) {
//                javax.swing.UIManager.setLookAndFeel(info.getClassName());
//                break;
//            }
//        }
//    } catch (ClassNotFoundException ex) {
//        java.util.logging.Logger.getLogger(Teacher_Frame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
//    } catch (InstantiationException ex) {
//        java.util.logging.Logger.getLogger(Teacher_Frame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
//    } catch (IllegalAccessException ex) {
//        java.util.logging.Logger.getLogger(Teacher_Frame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
//    } catch (javax.swing.UnsupportedLookAndFeelException ex) {
//        java.util.logging.Logger.getLogger(Teacher_Frame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
//    }
//    //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Teacher_Frame().setVisible(true);
            }
        });


    }//GEN-LAST:event_UpdateActionPerformed

    class VioletCellRenderer extends DefaultTableCellRenderer {
    private String highlightedId;

    public void setHighlightedId(String id) {
        this.highlightedId = id;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, 
                                                   boolean hasFocus, int row, int column) {
        Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        // Check if this is the ID column (column 0) and the ID matches
        if (column == 0 && value != null && value.toString().equals(highlightedId)) {
            cell.setBackground(new Color(148, 0, 211)); // Violet color
            cell.setForeground(Color.WHITE); // Set text color to white for contrast
        } else {
            cell.setBackground(Color.WHITE); // Reset to default background
            cell.setForeground(Color.BLACK); // Reset to default text color
        }

        return cell;
    }
}
    private void searchStudentById() {
        String idToSearch = JOptionPane.showInputDialog(this, "Enter the ID of the student to search:",
                "Search Student", JOptionPane.QUESTION_MESSAGE);

        // Check if input is valid
        if (idToSearch == null || idToSearch.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Locate the row with the specified ID
        boolean found = false;
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            if (tableModel.getValueAt(row, 0).toString().equals(idToSearch)) { // Assuming ID is in column 0
                TableMain.setRowSelectionInterval(row, row); // Highlight the row
                TableMain.scrollRectToVisible(TableMain.getCellRect(row, 0, true)); // Ensure the row is visible
                found = true;
                break;
            }
        }

        if (!found) {
            JOptionPane.showMessageDialog(this, "No student found with ID: " + idToSearch,
                    "Not Found", JOptionPane.WARNING_MESSAGE);
        }
        
        // Apply custom renderer to the ID column (column index 0)
    VioletCellRenderer renderer = new VioletCellRenderer();
    renderer.setHighlightedId(idToSearch);
    TableMain.getColumnModel().getColumn(0).setCellRenderer(renderer);

    // Refresh the table to apply the new color
    TableMain.repaint();
        
        
        
        
        
        
        
        
        
        
        
        
    }
    private void SearchStudentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SearchStudentActionPerformed
        // TODO add your handling code here:
        searchStudentById();
    }//GEN-LAST:event_SearchStudentActionPerformed

    private void button_Gradient1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_button_Gradient1ActionPerformed
        // TODO add your handling code here:
        TeachersLoginPage tlp=new TeachersLoginPage();
        tlp.show();
        dispose();
    }//GEN-LAST:event_button_Gradient1ActionPerformed

    /**
     * @param args the command line arguments
     */

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private Button_Gradient AddLecture;
    private Button_Gradient AddStudent;
    private Button_Gradient DeleteStudent;
    private javax.swing.JTextField EmailField;
    private javax.swing.JTextField IdField;
    private javax.swing.JTextField NameField;
    private Button_Gradient SearchStudent;
    private javax.swing.JTable TableMain;
    private Button_Gradient Update;
    private Button_Gradient button_Gradient1;
    private javax.swing.JDialog jDialog1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private PanelGradient panelGradient1;
    // End of variables declaration//GEN-END:variables

}
