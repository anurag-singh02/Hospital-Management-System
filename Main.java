import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;


public class Main {

    static DefaultTableModel patientModel;
    static DefaultTableModel doctorModel;
    static DefaultTableModel appointmentModel;
    static DefaultTableModel billingModel;

    static int nextBillID = 1;
    static JFrame frame;

    public static void main(String[] args) {
        DBConnection.getConnection();
        
        SwingUtilities.invokeLater(() -> createDashboard());
    }

    // MAIN DASHBOARD

    static void createDashboard() {

        frame = new JFrame("Hospital Management System");

        frame.setSize(1100, 700);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        frame.setLayout(new BorderLayout());

        // Header

        JPanel header = new JPanel();

        header.setBackground(new Color(0, 102, 153));

        JLabel title = new JLabel("HOSPITAL MANAGEMENT SYSTEM");

        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 27));

        header.add(title);

        // Menu

        JPanel menu = new JPanel(new GridLayout(6, 1, 10, 10));

        menu.setBackground(new Color(230, 240, 245));

        JButton patientBtn = new JButton("Patient Management");
        JButton doctorBtn = new JButton("Doctor Management");
        JButton appointmentBtn = new JButton("Appointment Management");
        JButton billingBtn = new JButton("Billing Management");
        JButton staffBtn = new JButton("Staff Management");
        JButton exitBtn = new JButton("Exit");

        menu.add(patientBtn);
        menu.add(doctorBtn);
        menu.add(appointmentBtn);
        menu.add(billingBtn);
        menu.add(staffBtn);
        menu.add(exitBtn);

        // Welcome Screen

        JLabel welcome = new JLabel(
                "<html><center>Welcome to Hospital Management System"
                + "<br><br>Manage Patients, Doctors and Appointments"
                + "</center></html>",
                SwingConstants.CENTER
        );

        welcome.setFont(new Font("Arial", Font.BOLD, 22));

        frame.add(header, BorderLayout.NORTH);
        frame.add(menu, BorderLayout.WEST);
        frame.add(welcome, BorderLayout.CENTER);

        // Button Actions

        patientBtn.addActionListener(e -> openPatientManagement());

        doctorBtn.addActionListener(e -> openDoctorManagement());

        appointmentBtn.addActionListener(e -> openAppointmentManagement());
        billingBtn.addActionListener(e -> openBillingManagement());

        staffBtn.addActionListener(e ->
                JOptionPane.showMessageDialog(frame,
                        "Staff Management Coming Soon!"));

        exitBtn.addActionListener(e -> System.exit(0));

        frame.setVisible(true);
    }

    // PATIENT MANAGEMENT

    static void openPatientManagement() {

        if (patientModel == null) {

            patientModel = new DefaultTableModel(
                    new String[]{"Patient ID", "Name", "Age", "Gender", "Disease"}, 0
            );
        }

        JFrame window = new JFrame("Patient Management");

        window.setSize(900, 600);
        window.setLocationRelativeTo(frame);

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));

        JTextField id = new JTextField();
        JTextField name = new JTextField();
        JTextField age = new JTextField();
        JTextField disease = new JTextField();

        JComboBox<String> gender = new JComboBox<>(
                new String[]{"Male", "Female", "Other"}
        );

        form.add(new JLabel("Patient ID:"));
        form.add(id);

        form.add(new JLabel("Patient Name:"));
        form.add(name);

        form.add(new JLabel("Age:"));
        form.add(age);

        form.add(new JLabel("Gender:"));
        form.add(gender);

        form.add(new JLabel("Disease:"));
        form.add(disease);

        JButton add = new JButton("Add Patient");
        JButton update = new JButton("Update Patient");
        JButton delete = new JButton("Delete Patient");
        JButton clear = new JButton("Clear");

        JPanel buttons = new JPanel();

        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(clear);

        JTable table = new JTable(patientModel);
        
        patientModel.setRowCount(0);

String sql = "SELECT patient_id, name, age, gender, disease FROM patients";

try (Connection con = DBConnection.getConnection();
     PreparedStatement pst = con.prepareStatement(sql);
     ResultSet rs = pst.executeQuery()) {

    while (rs.next()) {
        patientModel.addRow(new Object[]{
            rs.getInt("patient_id"),
            rs.getString("name"),
            rs.getInt("age"),
            rs.getString("gender"),
            rs.getString("disease")
        });
    }

} catch (SQLException ex) {
    JOptionPane.showMessageDialog(window,
            "Error loading patients: " + ex.getMessage());
}

        JScrollPane scroll = new JScrollPane(table);

        Runnable reset = () -> {

            id.setText("");
            name.setText("");
            age.setText("");
            disease.setText("");
            gender.setSelectedIndex(0);

            table.clearSelection();
        };

        // Add Patient

        add.addActionListener(e -> {

            try {

                if (id.getText().trim().isEmpty()
                        || name.getText().trim().isEmpty()
                        || age.getText().trim().isEmpty()
                        || disease.getText().trim().isEmpty()) {

                    JOptionPane.showMessageDialog(window,
                            "Please fill all fields!");

                    return;
                }

                int patientAge = Integer.parseInt(age.getText());

                if (patientAge < 0 || patientAge > 120) {

                    JOptionPane.showMessageDialog(window,
                            "Enter a valid age!");

                    return;
                }

                if (findRow(patientModel, id.getText()) != -1) {

                    JOptionPane.showMessageDialog(window,
                            "Patient ID already exists!");

                    return;
                }

            try {
    String insertsql = "INSERT INTO patients "
            + "(patient_id, name, age, gender, disease) "
            + "VALUES (?, ?, ?, ?, ?)";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(insertsql)) {

        pst.setInt(1, Integer.parseInt(id.getText().trim()));
        pst.setString(2, name.getText().trim());
        pst.setInt(3, patientAge);
        pst.setString(4, gender.getSelectedItem().toString());
        pst.setString(5, disease.getText().trim());

        pst.executeUpdate();
    }

    patientModel.addRow(new Object[]{
        id.getText().trim(),
        name.getText().trim(),
        patientAge,
        gender.getSelectedItem(),
        disease.getText().trim()
    });

    JOptionPane.showMessageDialog(window,
            "Patient Added Successfully!");

    reset.run();

} catch (SQLException ex) {
    JOptionPane.showMessageDialog(window,
            "Database Error: " + ex.getMessage());
}

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(window,
                        "Age must be a number!");
            }
        });

        // Select Patient

        table.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && table.getSelectedRow() != -1) {

                int r = table.getSelectedRow();

                id.setText(patientModel.getValueAt(r, 0).toString());
                name.setText(patientModel.getValueAt(r, 1).toString());
                age.setText(patientModel.getValueAt(r, 2).toString());

                gender.setSelectedItem(
                        patientModel.getValueAt(r, 3).toString());

                disease.setText(
                        patientModel.getValueAt(r, 4).toString());
            }
        });

        // Update Patient

        update.addActionListener(e -> {

            int r = table.getSelectedRow();

            if (r == -1) {

                JOptionPane.showMessageDialog(window,
                        "Select a patient first!");

                return;
            }

            try {

                if (id.getText().trim().isEmpty()
                        || name.getText().trim().isEmpty()
                        || age.getText().trim().isEmpty()
                        || disease.getText().trim().isEmpty()) {

                    JOptionPane.showMessageDialog(window,
                            "Please fill all fields!");

                    return;
                }

                int patientAge = Integer.parseInt(age.getText());

                if (patientAge < 0 || patientAge > 120) {
                    JOptionPane.showMessageDialog(window,
                            "Enter a valid age!");
                    return;
                }

                int existing = findRow(patientModel, id.getText());

                if (existing != -1 && existing != r) {

                    JOptionPane.showMessageDialog(window,
                            "Patient ID already exists!");

                    return;
                }

                Object[] data = {
                    id.getText().trim(),
                    name.getText().trim(),
                    patientAge,
                    gender.getSelectedItem(),
                    disease.getText().trim()
                };

                int oldPatientId = Integer.parseInt(
    patientModel.getValueAt(r, 0).toString()
);

String updateSql = "UPDATE patients SET patient_id=?, name=?, age=?, gender=?, disease=? WHERE patient_id=?";

try (Connection con = DBConnection.getConnection();
     PreparedStatement pst = con.prepareStatement(updateSql)) {

    pst.setInt(1, Integer.parseInt(id.getText().trim()));
    pst.setString(2, name.getText().trim());
    pst.setInt(3, patientAge);
    pst.setString(4, gender.getSelectedItem().toString());
    pst.setString(5, disease.getText().trim());
    pst.setInt(6, oldPatientId);

    pst.executeUpdate();

} catch (SQLException ex) {
    JOptionPane.showMessageDialog(window,
        "Database Error: " + ex.getMessage());
    return;
}

for (int i = 0; i < data.length; i++) {
    patientModel.setValueAt(data[i], r, i);
}

                JOptionPane.showMessageDialog(window,
                        "Patient Updated Successfully!");

                reset.run();

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(window,
                        "Invalid Age!");
            }
        });

        // Delete Patient

        delete.addActionListener(e -> {

            int r = table.getSelectedRow();

            if (r == -1) {

                JOptionPane.showMessageDialog(window,
                        "Select a patient first!");

                return;
            }

            int choice = JOptionPane.showConfirmDialog(
                    window,
                    "Are you sure you want to delete this patient?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {

                String patientID = patientModel.getValueAt(r, 0).toString();

                if (hasAppointments(patientID, true)) {

                    JOptionPane.showMessageDialog(window,
                            "Delete this patient's appointments first!");

                    return;
                }

               try {
    String deletesql = "DELETE FROM patients WHERE patient_id = ?";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(deletesql)) {

        pst.setInt(1, Integer.parseInt(patientID));
        pst.executeUpdate();
    }

    patientModel.removeRow(r);

    JOptionPane.showMessageDialog(window,
        "Patient Deleted Successfully!");

    reset.run();

} catch (SQLException ex) {
    JOptionPane.showMessageDialog(window,
        "Database Error: " + ex.getMessage());
}
            }
        });

        clear.addActionListener(e -> reset.run());

        JPanel top = new JPanel(new BorderLayout());

        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        window.setLayout(new BorderLayout(10, 10));

        window.add(top, BorderLayout.NORTH);
        window.add(scroll, BorderLayout.CENTER);

        window.setVisible(true);
    }

    // DOCTOR MANAGEMENT

    static void openDoctorManagement() {

        if (doctorModel == null) {

            doctorModel = new DefaultTableModel(
                    new String[]{"Doctor ID", "Name", "Specialization", "Phone"}, 0
            );
        }

        JFrame window = new JFrame("Doctor Management");

        window.setSize(900, 550);
        window.setLocationRelativeTo(frame);

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));

        JTextField id = new JTextField();
        JTextField name = new JTextField();
        JTextField specialization = new JTextField();
        JTextField phone = new JTextField();

        form.add(new JLabel("Doctor ID:"));
        form.add(id);

        form.add(new JLabel("Doctor Name:"));
        form.add(name);

        form.add(new JLabel("Specialization:"));
        form.add(specialization);

        form.add(new JLabel("Phone Number:"));
        form.add(phone);

        JButton add = new JButton("Add Doctor");
        JButton update = new JButton("Update Doctor");
        JButton delete = new JButton("Delete Doctor");
        JButton clear = new JButton("Clear");

        JPanel buttons = new JPanel();

        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(clear);

        JTable table = new JTable(doctorModel);

        // Load doctors from MySQL
doctorModel.setRowCount(0);

String doctorSelectSql =
        "SELECT doctor_id, name, specialization, phone FROM doctors";

try (Connection doctorCon = DBConnection.getConnection();
     PreparedStatement doctorPst =
             doctorCon.prepareStatement(doctorSelectSql);
     ResultSet doctorRs = doctorPst.executeQuery()) {

    while (doctorRs.next()) {
        doctorModel.addRow(new Object[]{
            doctorRs.getInt("doctor_id"),
            doctorRs.getString("name"),
            doctorRs.getString("specialization"),
            doctorRs.getString("phone")
        });
    }

} catch (SQLException ex) {
    JOptionPane.showMessageDialog(null,
            "Error loading doctors: " + ex.getMessage());
}

        JScrollPane scroll = new JScrollPane(table);

        Runnable reset = () -> {

            id.setText("");
            name.setText("");
            specialization.setText("");
            phone.setText("");

            table.clearSelection();
        };

        // Add Doctor

        add.addActionListener(e -> {

            String doctorID = id.getText().trim();
            String doctorName = name.getText().trim();
            String spec = specialization.getText().trim();
            String mobile = phone.getText().trim();

            if (doctorID.isEmpty() || doctorName.isEmpty()
                    || spec.isEmpty() || mobile.isEmpty()) {

                JOptionPane.showMessageDialog(window,
                        "Please fill all fields!");

                return;
            }

            if (!mobile.matches("[0-9]{10}")) {

                JOptionPane.showMessageDialog(window,
                        "Enter a valid 10-digit phone number!");

                return;
            }

            if (findRow(doctorModel, doctorID) != -1) {

                JOptionPane.showMessageDialog(window,
                        "Doctor ID already exists!");

                return;
            }

            String insertSql = "INSERT INTO doctors (doctor_id, name, specialization, phone) VALUES (?, ?, ?, ?)";

try (Connection con = DBConnection.getConnection();
     PreparedStatement pst = con.prepareStatement(insertSql)) {

    pst.setInt(1, Integer.parseInt(doctorID));
    pst.setString(2, doctorName);
    pst.setString(3, spec);
    pst.setString(4, mobile);

    pst.executeUpdate();

    doctorModel.addRow(new Object[]{
        doctorID, doctorName, spec, mobile
    });

    JOptionPane.showMessageDialog(window,
            "Doctor Added Successfully!");

    reset.run();

} catch (SQLException ex) {
    JOptionPane.showMessageDialog(window,
            "Database Error: " + ex.getMessage());
}
        });

        // Select Doctor

        table.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && table.getSelectedRow() != -1) {

                int r = table.getSelectedRow();

                id.setText(doctorModel.getValueAt(r, 0).toString());
                name.setText(doctorModel.getValueAt(r, 1).toString());

                specialization.setText(
                        doctorModel.getValueAt(r, 2).toString());

                phone.setText(doctorModel.getValueAt(r, 3).toString());
            }
        });

        // Update Doctor

        update.addActionListener(e -> {

            int r = table.getSelectedRow();

            if (r == -1) {

                JOptionPane.showMessageDialog(window,
                        "Select a doctor first!");

                return;
            }

            String doctorID = id.getText().trim();
            String doctorName = name.getText().trim();
            String spec = specialization.getText().trim();
            String mobile = phone.getText().trim();

            if (doctorID.isEmpty() || doctorName.isEmpty()
                    || spec.isEmpty() || mobile.isEmpty()) {

                JOptionPane.showMessageDialog(window,
                        "Please fill all fields!");

                return;
            }

            if (!mobile.matches("[0-9]{10}")) {

                JOptionPane.showMessageDialog(window,
                        "Enter a valid 10-digit phone number!");

                return;
            }

            int existing = findRow(doctorModel, doctorID);

            if (existing != -1 && existing != r) {

                JOptionPane.showMessageDialog(window,
                        "Doctor ID already exists!");

                return;
            }

            // Update doctor in MySQL
String oldDoctorID = doctorModel.getValueAt(r, 0).toString();

String doctorUpdateSql =
        "UPDATE doctors SET doctor_id=?, name=?, specialization=?, phone=? WHERE doctor_id=?";

try (Connection doctorCon = DBConnection.getConnection();
     PreparedStatement doctorPst =
             doctorCon.prepareStatement(doctorUpdateSql)) {

    doctorPst.setInt(1, Integer.parseInt(doctorID));
    doctorPst.setString(2, doctorName);
    doctorPst.setString(3, spec);
    doctorPst.setString(4, mobile);
    doctorPst.setInt(5, Integer.parseInt(oldDoctorID));

    doctorPst.executeUpdate();

    Object[] data = {doctorID, doctorName, spec, mobile};

    for (int i = 0; i < data.length; i++) {
        doctorModel.setValueAt(data[i], r, i);
    }

    JOptionPane.showMessageDialog(window,
            "Doctor Updated Successfully!");

    reset.run();

} catch (SQLException ex) {
    JOptionPane.showMessageDialog(window,
            "Database Error: " + ex.getMessage());
}
        });

        // Delete Doctor

        delete.addActionListener(e -> {

            int r = table.getSelectedRow();

            if (r == -1) {

                JOptionPane.showMessageDialog(window,
                        "Select a doctor first!");

                return;
            }

            int choice = JOptionPane.showConfirmDialog(
                    window,
                    "Are you sure you want to delete this doctor?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {

                String doctorID = doctorModel.getValueAt(r, 0).toString();

                if (hasAppointments(doctorID, false)) {

                    JOptionPane.showMessageDialog(window,
                            "Delete this doctor's appointments first!");

                    return;
                }

                // Delete doctor from MySQL
String doctorDeleteSql =
        "DELETE FROM doctors WHERE doctor_id = ?";

try (Connection doctorCon = DBConnection.getConnection();
     PreparedStatement doctorPst =
             doctorCon.prepareStatement(doctorDeleteSql)) {

    doctorPst.setInt(1, Integer.parseInt(doctorID));

    doctorPst.executeUpdate();

    doctorModel.removeRow(r);

    JOptionPane.showMessageDialog(window,
            "Doctor Deleted Successfully!");

    reset.run();

} catch (SQLException ex) {
    JOptionPane.showMessageDialog(window,
            "Database Error: " + ex.getMessage());
}
            }
        });

        clear.addActionListener(e -> reset.run());

        JPanel top = new JPanel(new BorderLayout());

        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        window.setLayout(new BorderLayout(10, 10));

        window.add(top, BorderLayout.NORTH);
        window.add(scroll, BorderLayout.CENTER);

        window.setVisible(true);
    }

    // APPOINTMENT MANAGEMENT

    static void openAppointmentManagement() {

        if (appointmentModel == null) {

            appointmentModel = new DefaultTableModel(
                    new String[]{
                        "Appointment ID",
                        "Patient ID",
                        "Doctor ID",
                        "Date",
                        "Time",
                        "Reason",
                        "Status"
                    }, 0
            );
        }

        JFrame window = new JFrame("Appointment Management");

        window.setSize(1100, 600);
        window.setLocationRelativeTo(frame);

        JPanel form = new JPanel(new GridLayout(6, 2, 10, 10));

        JTextField appointmentID = new JTextField();
        JTextField patientID = new JTextField();
        JTextField doctorID = new JTextField();
        JTextField date = new JTextField();
        JTextField time = new JTextField();
        JTextField reason = new JTextField();

        form.add(new JLabel("Appointment ID:"));
        form.add(appointmentID);

        form.add(new JLabel("Patient ID:"));
        form.add(patientID);

        form.add(new JLabel("Doctor ID:"));
        form.add(doctorID);

        form.add(new JLabel("Date (DD-MM-YYYY):"));
        form.add(date);

        form.add(new JLabel("Time (e.g. 10:30 AM):"));
        form.add(time);

        form.add(new JLabel("Reason:"));
        form.add(reason);

        JButton add = new JButton("Book Appointment");
        JButton update = new JButton("Update Appointment");
        JButton delete = new JButton("Cancel Appointment");
        JButton search = new JButton("Search");
        JButton clear = new JButton("Clear");

        JPanel buttons = new JPanel();

        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(search);
        buttons.add(clear);

        JTable table = new JTable(appointmentModel);

        // Load appointments from MySQL
appointmentModel.setRowCount(0);

String appointmentSelectSql =
        "SELECT appointment_id, patient_id, doctor_id, appointment_date, " +
        "appointment_time, reason, status FROM appointments";

try (Connection appointmentCon = DBConnection.getConnection();
     PreparedStatement appointmentPst =
             appointmentCon.prepareStatement(appointmentSelectSql);
     ResultSet appointmentRs = appointmentPst.executeQuery()) {

    while (appointmentRs.next()) {
        appointmentModel.addRow(new Object[]{
            appointmentRs.getString("appointment_id"),
            appointmentRs.getInt("patient_id"),
            appointmentRs.getInt("doctor_id"),
            appointmentRs.getString("appointment_date"),
            appointmentRs.getString("appointment_time"),
            appointmentRs.getString("reason"),
            appointmentRs.getString("status")
        });
    }

} catch (SQLException ex) {
    JOptionPane.showMessageDialog(window,
            "Error loading appointments: " + ex.getMessage());
}

        JScrollPane scroll = new JScrollPane(table);

        Runnable reset = () -> {

            appointmentID.setText("");
            patientID.setText("");
            doctorID.setText("");
            date.setText("");
            time.setText("");
            reason.setText("");

            table.clearSelection();
        };

        // Validate Appointment

        java.util.function.Supplier<Object[]> getAppointmentData = () -> {

            String aid = appointmentID.getText().trim();
            String pid = patientID.getText().trim();
            String did = doctorID.getText().trim();
            String dt = date.getText().trim();
            String tm = time.getText().trim();
            String rs = reason.getText().trim();

            if (aid.isEmpty() || pid.isEmpty()
                    || did.isEmpty() || dt.isEmpty()
                    || tm.isEmpty() || rs.isEmpty()) {

                JOptionPane.showMessageDialog(window,
                        "Please fill all fields!");

                return null;
            }

            if (findRow(patientModel, pid) == -1) {

                JOptionPane.showMessageDialog(window,
                        "Patient ID does not exist!");

                return null;
            }

            if (findRow(doctorModel, did) == -1) {

                JOptionPane.showMessageDialog(window,
                        "Doctor ID does not exist!");

                return null;
            }

            if (!dt.matches("[0-3][0-9]-[0-1][0-9]-[0-9]{4}")) {

                JOptionPane.showMessageDialog(window,
                        "Enter date in DD-MM-YYYY format!");

                return null;
            }

            return new Object[]{
                aid, pid, did, dt, tm, rs, "Scheduled"
            };
        };

        // Book Appointment

        add.addActionListener(e -> {

            if (patientModel == null || doctorModel == null
                    || patientModel.getRowCount() == 0
                    || doctorModel.getRowCount() == 0) {

                JOptionPane.showMessageDialog(window,
                        "Add patients and doctors first!");

                return;
            }

            Object[] data = getAppointmentData.get();

            if (data == null) return;

            if (findRow(appointmentModel,
                    appointmentID.getText()) != -1) {

                JOptionPane.showMessageDialog(window,
                        "Appointment ID already exists!");

                return;
            }

           // Save appointment in MySQL
String appointmentInsertSql =
        "INSERT INTO appointments " +
        "(appointment_id, patient_id, doctor_id, appointment_date, appointment_time, reason, status) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?)";

try (Connection appointmentCon = DBConnection.getConnection();
     PreparedStatement appointmentPst =
             appointmentCon.prepareStatement(appointmentInsertSql)) {

    appointmentPst.setString(1, data[0].toString());
    appointmentPst.setInt(2, Integer.parseInt(data[1].toString()));
    appointmentPst.setInt(3, Integer.parseInt(data[2].toString()));
    appointmentPst.setString(4, data[3].toString());
    appointmentPst.setString(5, data[4].toString());
    appointmentPst.setString(6, data[5].toString());
    appointmentPst.setString(7, data[6].toString());

    appointmentPst.executeUpdate();

    appointmentModel.addRow(data);

    JOptionPane.showMessageDialog(window,
            "Appointment Booked Successfully!");

    reset.run();

} catch (SQLException | NumberFormatException ex) {
    JOptionPane.showMessageDialog(window,
            "Database Error: " + ex.getMessage());
}
        });

        // Select Appointment

        table.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && table.getSelectedRow() != -1) {

                int r = table.getSelectedRow();

                appointmentID.setText(
                        appointmentModel.getValueAt(r, 0).toString());

                patientID.setText(
                        appointmentModel.getValueAt(r, 1).toString());

                doctorID.setText(
                        appointmentModel.getValueAt(r, 2).toString());

                date.setText(
                        appointmentModel.getValueAt(r, 3).toString());

                time.setText(
                        appointmentModel.getValueAt(r, 4).toString());

                reason.setText(
                        appointmentModel.getValueAt(r, 5).toString());
            }
        });

        // Update Appointment

        update.addActionListener(e -> {

            int r = table.getSelectedRow();

            if (r == -1) {

                JOptionPane.showMessageDialog(window,
                        "Select an appointment first!");

                return;
            }

            Object[] data = getAppointmentData.get();

            if (data == null) return;

            int existing = findRow(
                    appointmentModel,
                    appointmentID.getText()
            );

            if (existing != -1 && existing != r) {

                JOptionPane.showMessageDialog(window,
                        "Appointment ID already exists!");

                return;
            }

            // Update appointment in MySQL
String oldAppointmentID =
        appointmentModel.getValueAt(r, 0).toString();

data[6] = appointmentModel.getValueAt(r, 6);

String appointmentUpdateSql =
        "UPDATE appointments SET appointment_id=?, patient_id=?, doctor_id=?, " +
        "appointment_date=?, appointment_time=?, reason=?, status=? " +
        "WHERE appointment_id=?";

try (Connection appointmentCon = DBConnection.getConnection();
     PreparedStatement appointmentPst =
             appointmentCon.prepareStatement(appointmentUpdateSql)) {

    appointmentPst.setString(1, data[0].toString());
    appointmentPst.setInt(2, Integer.parseInt(data[1].toString()));
    appointmentPst.setInt(3, Integer.parseInt(data[2].toString()));
    appointmentPst.setString(4, data[3].toString());
    appointmentPst.setString(5, data[4].toString());
    appointmentPst.setString(6, data[5].toString());
    appointmentPst.setString(7, data[6].toString());
    appointmentPst.setString(8, oldAppointmentID);

    appointmentPst.executeUpdate();

    for (int i = 0; i < data.length; i++) {
        appointmentModel.setValueAt(data[i], r, i);
    }

    JOptionPane.showMessageDialog(window,
            "Appointment Updated Successfully!");

    reset.run();

} catch (SQLException | NumberFormatException ex) {
    JOptionPane.showMessageDialog(window,
            "Database Error: " + ex.getMessage());
}
        });

        // Cancel Appointment

        delete.addActionListener(e -> {

            int r = table.getSelectedRow();

            if (r == -1) {

                JOptionPane.showMessageDialog(window,
                        "Select an appointment first!");

                return;
            }

            int choice = JOptionPane.showConfirmDialog(
                    window,
                    "Do you want to cancel this appointment?",
                    "Cancel Appointment",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {

               String selectedappointmentID = appointmentModel.getValueAt(r, 0).toString();

String cancelSql = "UPDATE appointments SET status = ? WHERE appointment_id = ?";

try (Connection con = DBConnection.getConnection();
     PreparedStatement pst = con.prepareStatement(cancelSql)) {

    pst.setString(1, "Cancelled");
    pst.setString(2, selectedappointmentID);

    int rows = pst.executeUpdate();

    if (rows > 0) {
        appointmentModel.setValueAt("Cancelled", r, 6);

        JOptionPane.showMessageDialog(window,
                "Appointment Cancelled Successfully!");

        reset.run();
    } else {
        JOptionPane.showMessageDialog(window,
                "Appointment not found in database!");
    }

} catch (SQLException ex) {
    JOptionPane.showMessageDialog(window,
            "Database Error: " + ex.getMessage());
    }
            }
        });

        // Search Appointment

        search.addActionListener(evt -> {

           

    String searchID = appointmentID.getText().trim();

    if (searchID.isEmpty()) {
        JOptionPane.showMessageDialog(window,
                "Enter Appointment ID!");
        return;
    }

    String searchSql = "SELECT * FROM appointments WHERE appointment_id = ?";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(searchSql)) {

        pst.setString(1, searchID);

        try (ResultSet rs = pst.executeQuery()) {

            if (rs.next()) {

                Object[] appointmentData = {
                    rs.getString("appointment_id"),
                    rs.getInt("patient_id"),
                    rs.getInt("doctor_id"),
                    rs.getString("appointment_date"),
                    rs.getString("appointment_time"),
                    rs.getString("reason"),
                    rs.getString("status")
                };

                int existingRow = findRow(appointmentModel, searchID);

                if (existingRow == -1) {
                    appointmentModel.addRow(appointmentData);
                    existingRow = appointmentModel.getRowCount() - 1;
                } else {
                    for (int i = 0; i < appointmentData.length; i++) {
                        appointmentModel.setValueAt(
                                appointmentData[i], existingRow, i);
                    }
                }

                table.setRowSelectionInterval(existingRow, existingRow);

            } else {
                JOptionPane.showMessageDialog(window,
                        "Appointment Not Found!");
            }
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(window,
                "Database Error: " + ex.getMessage());
    }
}); 
            
        

        clear.addActionListener(e -> reset.run());

        JPanel top = new JPanel(new BorderLayout());

        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        window.setLayout(new BorderLayout(10, 10));

        window.add(top, BorderLayout.NORTH);
        window.add(scroll, BorderLayout.CENTER);

        window.setVisible(true);
    }

    // FIND RECORD BY ID

    static int findRow(DefaultTableModel model, String id) {

        if (model == null) return -1;

        for (int i = 0; i < model.getRowCount(); i++) {

            if (model.getValueAt(i, 0).toString()
                    .equalsIgnoreCase(id.trim())) {

                return i;
            }
        }

        return -1;
    }

    // CHECK EXISTING APPOINTMENTS

    static boolean hasAppointments(String id, boolean isPatient) {

        if (appointmentModel == null) return false;

        int column = isPatient ? 1 : 2;

        for (int i = 0; i < appointmentModel.getRowCount(); i++) {

            String existingID = appointmentModel
                    .getValueAt(i, column).toString();

            String status = appointmentModel
                    .getValueAt(i, 6).toString();

            if (existingID.equalsIgnoreCase(id)
                    && !status.equalsIgnoreCase("Cancelled")) {

                return true;
            }
        }

        return false;
    }
    // BILLING MANAGEMENT

static void openBillingManagement() {

    if (billingModel == null) {
        billingModel = new DefaultTableModel(
                new String[]{
                    "Bill ID", "Patient ID", "Patient Name",
                    "Amount", "Payment Method", "Status"
                }, 0
        );
    }

    JFrame window = new JFrame("Billing Management");
    window.setSize(950, 550);
    window.setLocationRelativeTo(frame);

    JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));

    JTextField patientID = new JTextField();
    JTextField patientName = new JTextField();
    JTextField amount = new JTextField();

    JComboBox<String> paymentMethod = new JComboBox<>(
            new String[]{"Cash", "UPI", "Card", "Online"}
    );

    form.add(new JLabel("Patient ID:"));
    form.add(patientID);

    form.add(new JLabel("Patient Name:"));
    form.add(patientName);

    form.add(new JLabel("Amount:"));
    form.add(amount);

    form.add(new JLabel("Payment Method:"));
    form.add(paymentMethod);

    JButton generate = new JButton("Generate Bill");
    JButton delete = new JButton("Delete Bill");
    JButton clear = new JButton("Clear");

    JPanel buttons = new JPanel();
    buttons.add(generate);
    buttons.add(delete);
    buttons.add(clear);

    JTable table = new JTable(billingModel);
    // Load existing bills from database
billingModel.setRowCount(0);

String loadBillsSql =
    "SELECT b.bill_id, b.patient_id, p.name, " +
    "b.total_amount, b.payment_method, b.payment_status " +
    "FROM bills b LEFT JOIN patients p " +
    "ON b.patient_id = p.patient_id";

try (Connection con = DBConnection.getConnection();
     PreparedStatement pst = con.prepareStatement(loadBillsSql);
     ResultSet rs = pst.executeQuery()) {

    while (rs.next()) {
        billingModel.addRow(new Object[]{
            rs.getInt("bill_id"),
            rs.getInt("patient_id"),
            rs.getString("name"),
            rs.getDouble("total_amount"),
            rs.getString("payment_method"),
            rs.getString("payment_status")
        });
    }

} catch (SQLException ex) {
    JOptionPane.showMessageDialog(window,
        "Error loading bills: " + ex.getMessage());
}
    JScrollPane scroll = new JScrollPane(table);

    generate.addActionListener(e -> {

        String pid = patientID.getText().trim();
        String name = patientName.getText().trim();
        String amt = amount.getText().trim();

        if (pid.isEmpty() || name.isEmpty() || amt.isEmpty()) {
            JOptionPane.showMessageDialog(window,
                    "Please fill all fields!");
            return;
        }

        if (findRow(patientModel, pid) == -1) {
            JOptionPane.showMessageDialog(window,
                    "Patient ID does not exist!");
            return;
        }

        try {
            double billAmount = Double.parseDouble(amt);

            if (billAmount <= 0) {
                JOptionPane.showMessageDialog(window,
                        "Enter a valid amount!");
                return;
            }

           String payment = paymentMethod.getSelectedItem().toString();

String insertBillSql =
    "INSERT INTO bills (patient_id, total_amount, bill_date, payment_method, payment_status) " +
    "VALUES (?, ?, CURDATE(), ?, ?)";

try (Connection con = DBConnection.getConnection();
     PreparedStatement pst = con.prepareStatement(
         insertBillSql, Statement.RETURN_GENERATED_KEYS)) {

    pst.setInt(1, Integer.parseInt(pid));
    pst.setDouble(2, billAmount);
    pst.setString(3, payment);
    pst.setString(4, "Paid");

    pst.executeUpdate();

    try (ResultSet rs = pst.getGeneratedKeys()) {
        if (rs.next()) {
            int billID = rs.getInt(1);

            billingModel.addRow(new Object[]{
                billID, pid, name, billAmount, payment, "Paid"
            });
        }
    }

} catch (SQLException ex) {
    JOptionPane.showMessageDialog(window,
        "Database Error: " + ex.getMessage());
    return;
}
            

            JOptionPane.showMessageDialog(window,
                    "Bill Generated Successfully!");

            patientID.setText("");
            patientName.setText("");
            amount.setText("");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(window,
                    "Amount must be a number!");
        }
    });

   delete.addActionListener(e -> {

    int row = table.getSelectedRow();

    if (row == -1) {
        JOptionPane.showMessageDialog(window,
                "Select a bill first!");
        return;
    }

    int billID = Integer.parseInt(
            billingModel.getValueAt(row, 0).toString());

    String deleteBillSql =
            "DELETE FROM bills WHERE bill_id = ?";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst =
                 con.prepareStatement(deleteBillSql)) {

        pst.setInt(1, billID);

        int result = pst.executeUpdate();

        if (result > 0) {
            billingModel.removeRow(row);

            JOptionPane.showMessageDialog(window,
                    "Bill Deleted Successfully!");
        } else {
            JOptionPane.showMessageDialog(window,
                    "Bill not found in database!");
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(window,
                "Database Error: " + ex.getMessage());
    }
});

    clear.addActionListener(e -> {
        patientID.setText("");
        patientName.setText("");
        amount.setText("");
        paymentMethod.setSelectedIndex(0);
        table.clearSelection();
    });

    JPanel top = new JPanel(new BorderLayout());

    top.add(form, BorderLayout.CENTER);
    top.add(buttons, BorderLayout.SOUTH);

    window.setLayout(new BorderLayout(10, 10));
    window.add(top, BorderLayout.NORTH);
    window.add(scroll, BorderLayout.CENTER);

    window.setVisible(true);
}
}