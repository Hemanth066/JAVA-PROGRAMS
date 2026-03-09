import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class FacultyDashboard extends JFrame {

    private JComboBox<String> branchBox;
    private JComboBox<String> courseBox;
    private JLabel countLabel;
    private int facultyId;

    public FacultyDashboard(int facultyId) {

        this.facultyId = facultyId;

        setTitle("Faculty Dashboard");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ================= SIDEBAR =================
        JPanel sideBar = new JPanel();
        sideBar.setPreferredSize(new Dimension(220, getHeight()));
        sideBar.setBackground(new Color(33, 37, 41));
        sideBar.setLayout(new GridLayout(6, 1, 0, 10));
        sideBar.setBorder(BorderFactory.createEmptyBorder(30, 10, 30, 10));

        JButton manageBtn = createMenuButton("Manage Courses");
        JButton manageBranchBtn = createMenuButton("Manage Branches");
        JButton logoutBtn = createMenuButton("Logout");

        sideBar.add(manageBtn);
        sideBar.add(manageBranchBtn);
        sideBar.add(new JLabel());
        sideBar.add(new JLabel());
        sideBar.add(new JLabel());
        sideBar.add(logoutBtn);

        add(sideBar, BorderLayout.WEST);

        // ================= MAIN PANEL =================
        JPanel mainPanel = new JPanel(new CardLayout());
        mainPanel.setBackground(new Color(240,242,245));
        add(mainPanel, BorderLayout.CENTER);

        // ================= COURSE PANEL =================
        JPanel coursePanel = new JPanel(new GridBagLayout());
        coursePanel.setBackground(new Color(240,242,245));

        JPanel courseBoxPanel = createCardBox();
        courseBoxPanel.setLayout(new GridBagLayout());
        courseBoxPanel.setPreferredSize(new Dimension(750, 400));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);

        branchBox = new JComboBox<>();
        courseBox = new JComboBox<>();
        countLabel = new JLabel("Students Registered: 0");
        countLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JButton loadCoursesBtn = new JButton("Load Courses");
        JButton checkCountBtn = new JButton("Check Count");
        JButton viewStudentsBtn = new JButton("View Students");
        JButton removeStudentBtn = new JButton("Remove Student");

        gbc.gridx = 0; gbc.gridy = 0;
        courseBoxPanel.add(new JLabel("Select Branch:"), gbc);
        gbc.gridx = 1;
        courseBoxPanel.add(branchBox, gbc);
        gbc.gridx = 2;
        courseBoxPanel.add(loadCoursesBtn, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        courseBoxPanel.add(new JLabel("Select Course:"), gbc);
        gbc.gridx = 1;
        courseBoxPanel.add(courseBox, gbc);
        gbc.gridx = 2;
        courseBoxPanel.add(checkCountBtn, gbc);

        gbc.gridx = 1; gbc.gridy = 2;
        courseBoxPanel.add(viewStudentsBtn, gbc);
        
        gbc.gridx = 1; gbc.gridy = 4;
        courseBoxPanel.add(removeStudentBtn, gbc);

        gbc.gridx = 1; gbc.gridy = 3;
        courseBoxPanel.add(countLabel, gbc);

        coursePanel.add(courseBoxPanel);

        // ================= BRANCH PANEL =================
        JPanel branchPanel = new JPanel(new GridBagLayout());
        branchPanel.setBackground(new Color(240,242,245));

        JPanel branchBoxPanel = createCardBox();
        branchBoxPanel.setLayout(new GridLayout(2,3,15,15));
        branchBoxPanel.setPreferredSize(new Dimension(750,300));

        JButton addBranchBtn = new JButton("Add Branch");
        JButton updateBranchBtn = new JButton("Update Branch");
        JButton deleteBranchBtn = new JButton("Delete Branch");

        JButton addCourseBtn = new JButton("Add Course");
        JButton updateCourseBtn = new JButton("Update Course");
        JButton deleteCourseBtn = new JButton("Delete Course");

        branchBoxPanel.add(addBranchBtn);
        branchBoxPanel.add(updateBranchBtn);
        branchBoxPanel.add(deleteBranchBtn);
        branchBoxPanel.add(addCourseBtn);
        branchBoxPanel.add(updateCourseBtn);
        branchBoxPanel.add(deleteCourseBtn);

        branchPanel.add(branchBoxPanel);

        mainPanel.add(coursePanel, "COURSES");
        mainPanel.add(branchPanel, "BRANCHES");

        CardLayout cl = (CardLayout) mainPanel.getLayout();

        manageBtn.addActionListener(e -> cl.show(mainPanel, "COURSES"));
        manageBranchBtn.addActionListener(e -> cl.show(mainPanel, "BRANCHES"));
        logoutBtn.addActionListener(e -> logout());

        // ================= LOAD =================
        loadBranches();

        loadCoursesBtn.addActionListener(e -> loadCourses());
        checkCountBtn.addActionListener(e -> checkStudentCount());
        removeStudentBtn.addActionListener(e -> removeStudentFromCourse());
        viewStudentsBtn.addActionListener(e -> {
            if (courseBox.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "Select course first!");
                return;
            }
            new ViewStudentsFrame(courseBox.getSelectedItem().toString());
        });

        addBranchBtn.addActionListener(e -> addBranch());
        updateBranchBtn.addActionListener(e -> updateBranch());
        deleteBranchBtn.addActionListener(e -> deleteBranch());

        addCourseBtn.addActionListener(e -> addCourse());
        updateCourseBtn.addActionListener(e -> updateCourse());
        deleteCourseBtn.addActionListener(e -> deleteCourse());

        setVisible(true);
    }

    private JPanel createCardBox() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220,220,220)),
                BorderFactory.createEmptyBorder(30,30,30,30)
        ));
        return panel;
    }

    private JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setBackground(new Color(33,37,41));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(10,20,10,10));
        return button;
    }

    private void logout() {
        dispose();
        new LoginFrame("faculty");
    }

    // ================= DATABASE =================

    private void loadBranches() {
        branchBox.removeAllItems();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT branch_name FROM branches ORDER BY branch_name");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                branchBox.addItem(rs.getString("branch_name"));
            }

        } catch (Exception e) { e.printStackTrace(); }
    }

    private void loadCourses() {
        if (branchBox.getSelectedItem() == null) return;
        courseBox.removeAllItems();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT c.course_name FROM courses c " +
                     "JOIN branches b ON c.branch_id=b.branch_id " +
                     "WHERE b.branch_name=?")) {

            ps.setString(1, branchBox.getSelectedItem().toString());
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                courseBox.addItem(rs.getString("course_name"));
            }

        } catch (Exception e) { e.printStackTrace(); }
    }

    private void checkStudentCount() {
        if (courseBox.getSelectedItem() == null) return;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT COUNT(*) FROM registrations r " +
                     "JOIN courses c ON r.course_id=c.course_id " +
                     "WHERE c.course_name=?")) {

            ps.setString(1, courseBox.getSelectedItem().toString());
            ResultSet rs = ps.executeQuery();

            if (rs.next())
                countLabel.setText("Students Registered: " + rs.getInt(1));

        } catch (Exception e) { e.printStackTrace(); }
    }

    private void addBranch() {
        String name = JOptionPane.showInputDialog("Enter Branch Name:");
        if (name == null || name.trim().isEmpty()) return;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO branches VALUES((SELECT NVL(MAX(branch_id),0)+1 FROM branches),?)")) {

            ps.setString(1, name.trim());
            ps.executeUpdate();
            loadBranches();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Branch may already exist!");
        }
    }

    private void updateBranch() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT branch_name FROM branches ORDER BY branch_name");
             ResultSet rs = ps.executeQuery()) {

            JComboBox<String> box = new JComboBox<>();
            while (rs.next()) box.addItem(rs.getString(1));

            if (JOptionPane.showConfirmDialog(this, box, "Select Branch",
                    JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;

            String oldName = box.getSelectedItem().toString();
            String newName = JOptionPane.showInputDialog("Enter New Name:");
            if (newName == null || newName.trim().isEmpty()) return;

            PreparedStatement upd = con.prepareStatement(
                    "UPDATE branches SET branch_name=? WHERE branch_name=?");
            upd.setString(1, newName.trim());
            upd.setString(2, oldName);
            upd.executeUpdate();

            loadBranches();

        } catch (Exception e) { e.printStackTrace(); }
    }

    private void deleteBranch() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT branch_name FROM branches ORDER BY branch_name");
             ResultSet rs = ps.executeQuery()) {

            JComboBox<String> box = new JComboBox<>();
            while (rs.next()) box.addItem(rs.getString(1));

            if (JOptionPane.showConfirmDialog(this, box, "Delete Branch",
                    JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;

            PreparedStatement del = con.prepareStatement(
                    "DELETE FROM branches WHERE branch_name=?");
            del.setString(1, box.getSelectedItem().toString());
            del.executeUpdate();

            loadBranches();

        } catch (Exception e) { e.printStackTrace(); }
    }

    private void addCourse() {
        if (branchBox.getSelectedItem() == null) return;

        String name = JOptionPane.showInputDialog("Enter Course Name:");
        if (name == null || name.trim().isEmpty()) return;

        try (Connection con = DBConnection.getConnection()) {

            PreparedStatement ps1 = con.prepareStatement(
                    "SELECT branch_id FROM branches WHERE branch_name=?");
            ps1.setString(1, branchBox.getSelectedItem().toString());
            ResultSet rs = ps1.executeQuery();
            if (!rs.next()) return;

            int branchId = rs.getInt(1);

            PreparedStatement ps2 = con.prepareStatement(
                    "INSERT INTO courses VALUES((SELECT NVL(MAX(course_id),0)+1 FROM courses),?,?)");
            ps2.setString(1, name.trim());
            ps2.setInt(2, branchId);
            ps2.executeUpdate();

            loadCourses();

        } catch (Exception e) { e.printStackTrace(); }
    }

    private void updateCourse() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT course_name FROM courses ORDER BY course_name");
             ResultSet rs = ps.executeQuery()) {

            JComboBox<String> box = new JComboBox<>();
            while (rs.next()) box.addItem(rs.getString(1));

            if (JOptionPane.showConfirmDialog(this, box, "Update Course",
                    JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;

            String oldName = box.getSelectedItem().toString();
            String newName = JOptionPane.showInputDialog("Enter New Name:");
            if (newName == null || newName.trim().isEmpty()) return;

            PreparedStatement upd = con.prepareStatement(
                    "UPDATE courses SET course_name=? WHERE course_name=?");
            upd.setString(1, newName.trim());
            upd.setString(2, oldName);
            upd.executeUpdate();

            loadCourses();

        } catch (Exception e) { e.printStackTrace(); }
    }
private void deleteCourse() {

    try (Connection con = DBConnection.getConnection()) {

        // Step 1: Load Branch Dropdown
        PreparedStatement psBranch = con.prepareStatement(
                "SELECT branch_name FROM branches ORDER BY branch_name");
        ResultSet rsBranch = psBranch.executeQuery();

        JComboBox<String> branchDropdown = new JComboBox<>();
        while (rsBranch.next()) {
            branchDropdown.addItem(rsBranch.getString("branch_name"));
        }

        int branchOption = JOptionPane.showConfirmDialog(
                this,
                branchDropdown,
                "Select Branch",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (branchOption != JOptionPane.OK_OPTION) return;

        String selectedBranch = branchDropdown.getSelectedItem().toString();

        // Step 2: Get Branch ID
        PreparedStatement psBranchId = con.prepareStatement(
                "SELECT branch_id FROM branches WHERE branch_name=?");
        psBranchId.setString(1, selectedBranch);
        ResultSet rsId = psBranchId.executeQuery();

        if (!rsId.next()) return;
        int branchId = rsId.getInt(1);

        // Step 3: Load Courses of That Branch
        PreparedStatement psCourse = con.prepareStatement(
                "SELECT course_name FROM courses WHERE branch_id=? ORDER BY course_name");
        psCourse.setInt(1, branchId);
        ResultSet rsCourse = psCourse.executeQuery();

        JComboBox<String> courseDropdown = new JComboBox<>();
        while (rsCourse.next()) {
            courseDropdown.addItem(rsCourse.getString("course_name"));
        }

        if (courseDropdown.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this, "No courses available in this branch!");
            return;
        }

        int courseOption = JOptionPane.showConfirmDialog(
                this,
                courseDropdown,
                "Select Course to Delete",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (courseOption != JOptionPane.OK_OPTION) return;

        String selectedCourse = courseDropdown.getSelectedItem().toString();

        // Step 4: Confirm Delete
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete:\n" + selectedCourse + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        // Step 5: Delete
        PreparedStatement deletePs = con.prepareStatement(
                "DELETE FROM courses WHERE course_name=? AND branch_id=?");
        deletePs.setString(1, selectedCourse);
        deletePs.setInt(2, branchId);
        deletePs.executeUpdate();

        JOptionPane.showMessageDialog(this, "Course deleted successfully!");
        loadCourses();

    } catch (Exception e) {
        e.printStackTrace();
    }
}
private void removeStudentFromCourse() {

    if (courseBox.getSelectedItem() == null) {
        JOptionPane.showMessageDialog(this, "Select course first!");
        return;
    }

    String selectedCourse = courseBox.getSelectedItem().toString();

    try (Connection con = DBConnection.getConnection()) {

        // Get Students Registered in that Course
        PreparedStatement ps = con.prepareStatement(
                "SELECT s.student_name, r.reg_id " +
                "FROM registrations r " +
                "JOIN students s ON r.student_id = s.student_id " +
                "JOIN courses c ON r.course_id = c.course_id " +
                "WHERE c.course_name=?");

        ps.setString(1, selectedCourse);
        ResultSet rs = ps.executeQuery();

        JComboBox<String> studentDropdown = new JComboBox<>();
        java.util.Map<String, Integer> regMap = new java.util.HashMap<>();

        while (rs.next()) {
            String name = rs.getString("student_name");
            int regId = rs.getInt("reg_id");

            studentDropdown.addItem(name);
            regMap.put(name, regId);
        }

        if (studentDropdown.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this, "No students registered!");
            return;
        }

        int option = JOptionPane.showConfirmDialog(
                this,
                studentDropdown,
                "Select Student to Remove",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (option != JOptionPane.OK_OPTION) return;

        String selectedStudent = studentDropdown.getSelectedItem().toString();
        int regId = regMap.get(selectedStudent);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Remove " + selectedStudent + " from " + selectedCourse + "?",
                "Confirm Removal",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        PreparedStatement deletePs = con.prepareStatement(
                "DELETE FROM registrations WHERE reg_id=?");
        deletePs.setInt(1, regId);
        deletePs.executeUpdate();

        JOptionPane.showMessageDialog(this, "Student removed successfully!");
        checkStudentCount(); // refresh count

    } catch (Exception e) {
        e.printStackTrace();
    }
}
  
}