package HostelForm;

import HostelFunction.HostelFunction;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.*;
import DBconnection.DBConnection;
import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Vector;

public class HostelForm extends JFrame {

    private JTextField txtRoll, txtName, txtRoom, txtSearch;
    private DefaultTableModel model;
    private HostelFunction hf;

    public HostelForm() {
        hf = new HostelFunction();

        // FlatLaf for modern look
        try { UIManager.setLookAndFeel(new FlatLightLaf()); } catch (Exception ignored) {}

        setTitle("Hostel Room Allotment");
        setSize(1020, 640);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(12,12));
        getContentPane().setBackground(new Color(245, 245, 245));

        // ---------------- Header ----------------
        JPanel header = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                Color c1 = new Color(33,150,243);
                Color c2 = new Color(3,169,244);
                int w = getWidth(), h = getHeight();
                g2.setPaint(new GradientPaint(0,0,c1,w,h,c2));
                g2.fillRect(0,0,w,h);
            }
        };
        header.setPreferredSize(new Dimension(0,90));
        header.setLayout(new BorderLayout());
        JLabel title = new JLabel("🏨 Hostel Room Allotment System", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        header.add(title, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        // ---------------- Left Form Panel ----------------
        JPanel leftCard = new RoundedPanel(20, new Color(224,247,250));
        leftCard.setLayout(new GridBagLayout());
        leftCard.setBorder(new CompoundBorder(
                new EmptyBorder(15,15,15,15),
                new TitledBorder("Student Details")
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lRoll = new JLabel("Roll No:"); gbc.gridx=0; gbc.gridy=0; leftCard.add(lRoll, gbc);
        txtRoll = new JTextField(); gbc.gridx=1; leftCard.add(txtRoll, gbc);

        JLabel lName = new JLabel("Name:"); gbc.gridx=0; gbc.gridy=1; leftCard.add(lName, gbc);
        txtName = new JTextField(); gbc.gridx=1; leftCard.add(txtName, gbc);

        JLabel lRoom = new JLabel("Room No:"); gbc.gridx=0; gbc.gridy=2; leftCard.add(lRoom, gbc);
        txtRoom = new JTextField(); gbc.gridx=1; leftCard.add(txtRoom, gbc);

        // Allocate / Refresh / Clear / Check
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER,10,8));
        btnPanel.setOpaque(false);
        JButton btnAllocate = new JButton("Allocate Room");
        JButton btnRefresh = new JButton("Refresh");
        JButton btnClear = new JButton("Clear");
        JButton btnCheck = new JButton("Check Availability");
        btnPanel.add(btnAllocate); btnPanel.add(btnRefresh); btnPanel.add(btnClear); btnPanel.add(btnCheck);

        // Delete / Update
        JPanel updPanel = new JPanel(new FlowLayout(FlowLayout.CENTER,10,8));
        updPanel.setOpaque(false);
        JButton btnDelete = new JButton("Delete by Roll");
        JButton btnUpdate = new JButton("Update Room");
        JButton btnPdf = new JButton("Export PDF");
        updPanel.add(btnPdf);
        updPanel.add(btnDelete); updPanel.add(btnUpdate);

        gbc.gridx=0; gbc.gridy=3; gbc.gridwidth=2; leftCard.add(btnPanel, gbc);
        gbc.gridx=0; gbc.gridy=4; gbc.gridwidth=2; leftCard.add(updPanel, gbc);

        add(leftCard, BorderLayout.WEST);

        // ---------------- Right Table Panel ----------------
        JPanel rightCard = new RoundedPanel(20, new Color(232,245,233));
        rightCard.setLayout(new BorderLayout(10,10));
        rightCard.setBorder(new EmptyBorder(15,15,15,15));

        // ----- Fixed Search Panel -----
        JPanel searchBar = new JPanel();
        searchBar.setOpaque(false);
        searchBar.setLayout(new BoxLayout(searchBar, BoxLayout.X_AXIS));

        searchBar.add(new JLabel("Search (Roll / Name): "));
        searchBar.add(Box.createRigidArea(new Dimension(5,0))); // spacing
        txtSearch = new JTextField(20);
        searchBar.add(txtSearch);
        searchBar.add(Box.createRigidArea(new Dimension(5,0)));
        JButton btnSearch = new JButton("Search");
        searchBar.add(btnSearch);

        rightCard.add(searchBar, BorderLayout.NORTH);

        // Table
        model = new DefaultTableModel(new String[]{"Roll","Name","Room"},0){
            public boolean isCellEditable(int r,int c){ return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0,0));
        table.setSelectionBackground(new Color(129,212,250));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable table,Object value,
                                                           boolean isSelected, boolean hasFocus,int row,int col){
                super.getTableCellRendererComponent(table,value,isSelected,hasFocus,row,col);
                if(!isSelected){
                    setBackground(row%2==0?new Color(232,245,233):Color.WHITE);
                }
                return this;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(new Color(232,245,233));
        scrollPane.setBorder(new EmptyBorder(8,8,8,8));
        rightCard.add(scrollPane, BorderLayout.CENTER);

        add(rightCard, BorderLayout.CENTER);

        // ---------------- Button Colors ----------------
        setButtonStyle(btnAllocate, new Color(25,118,210), new Color(21,101,192));
        setButtonStyle(btnRefresh, new Color(2,136,209), new Color(2,119,189));
        setButtonStyle(btnClear, new Color(211,47,47), new Color(198,40,40));
        setButtonStyle(btnCheck, new Color(56,142,60), new Color(46,125,50));
        setButtonStyle(btnDelete, new Color(251,192,45), new Color(249,168,37), Color.BLACK);
        setButtonStyle(btnUpdate, new Color(245,124,0), new Color(239,108,0));
        setButtonStyle(btnSearch, new Color(123,31,162), new Color(106,27,154));
        setButtonStyle(btnPdf, new Color(0,150,136), new Color(0,121,107));

        // ---------------- Button Actions ----------------
        btnAllocate.addActionListener(e -> onAllocate());
        btnRefresh.addActionListener(e -> loadTable());
        btnClear.addActionListener(e -> clearFields());
        btnCheck.addActionListener(e -> onCheckAvailability());
        btnSearch.addActionListener(e -> onSearch());
        btnDelete.addActionListener(e -> onDelete());
        btnUpdate.addActionListener(e -> onUpdateRoom());
        btnPdf.addActionListener(e -> exportPDF());

        // Load table initially
        loadTable();
    }

    // ----------------- Helper Methods -----------------
    private void setButtonStyle(JButton btn, Color bg, Color hover) { setButtonStyle(btn,bg,hover,Color.WHITE);}
    private void setButtonStyle(JButton btn, Color bg, Color hover, Color fg){
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI",Font.BOLD,14));
        btn.setBorder(BorderFactory.createEmptyBorder(8,16,8,16));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new java.awt.event.MouseAdapter(){
            public void mouseEntered(java.awt.event.MouseEvent e){ btn.setBackground(hover); }
            public void mouseExited(java.awt.event.MouseEvent e){ btn.setBackground(bg); }
        });
    }

    // ---------------- Card Panel Class ----------------
    class RoundedPanel extends JPanel {
        private int radius;
        private Color bgColor;
        public RoundedPanel(int radius, Color bgColor){
            super();
            this.radius = radius;
            this.bgColor = bgColor;
            setOpaque(false);
        }
        protected void paintComponent(Graphics g){
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fillRoundRect(0,0,getWidth(),getHeight(),radius,radius);

            // Shadow effect
            g2.setColor(new Color(0,0,0,30));
            g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,radius,radius);
            g2.dispose();
        }
    }

    // ---------------- Existing Functional Methods ----------------
    private void onAllocate() {
        String roll = txtRoll.getText().trim();
        String name = txtName.getText().trim();
        String room = txtRoom.getText().trim();
        if(roll.isEmpty()||name.isEmpty()||room.isEmpty()){
            JOptionPane.showMessageDialog(this,"Fill all fields.","Validation",JOptionPane.WARNING_MESSAGE); return;
        }
        boolean ok = hf.insertStudent(roll,name,room);
        if(ok){ JOptionPane.showMessageDialog(this,"Room allocated ✅"); loadTable(); clearFields(); }
        else{ JOptionPane.showMessageDialog(this,"Room occupied or roll exists ❌","Error",JOptionPane.ERROR_MESSAGE);}
    }

    private void onCheckAvailability() {
        String room = txtRoom.getText().trim();
        if(room.isEmpty()) {
            room = JOptionPane.showInputDialog(this, "Enter Room No to check:");
            if(room == null || room.trim().isEmpty()) return;
        }
        boolean available = hf.isRoomAvailable(room.trim());
        JOptionPane.showMessageDialog(this,
                "Room " + room + (available ? " is available ✅" : " is occupied ❌"));
    }

    private void onSearch() {
        String keyword = txtSearch.getText().trim();
        if(keyword.isEmpty()){ loadTable(); return; }
        model.setRowCount(0);
        Vector<Vector<Object>> rows = hf.searchStudent(keyword);
        for(Vector<Object> r : rows) model.addRow(r);
    }

    private void onDelete() {
        String roll = JOptionPane.showInputDialog(this,"Enter Roll No to delete:");
        if(roll==null||roll.trim().isEmpty()) return;
        int confirm = JOptionPane.showConfirmDialog(this,"Delete record with roll "+roll+"?","Confirm",JOptionPane.YES_NO_OPTION);
        if(confirm!=JOptionPane.YES_OPTION) return;
        boolean ok = hf.deleteStudent(roll);
        JOptionPane.showMessageDialog(this,ok?"Deleted ✅":"Delete failed ❌");
        loadTable();
    }

    private void onUpdateRoom() {
        String roll = JOptionPane.showInputDialog(this,"Enter Roll No to update room:");
        if(roll==null||roll.trim().isEmpty()) return;
        String newRoom = JOptionPane.showInputDialog(this,"Enter new Room No for roll "+roll+":");
        if(newRoom==null||newRoom.trim().isEmpty()) return;
        if(!hf.isRoomAvailable(newRoom)){
            JOptionPane.showMessageDialog(this,"Room "+newRoom+" is already occupied ❌","Error",JOptionPane.ERROR_MESSAGE); return;
        }
        boolean ok = hf.updateStudentRoom(roll,newRoom);
        JOptionPane.showMessageDialog(this,ok?"Room updated ✅":"Update failed ❌");
        loadTable();
    }

    private void clearFields(){
        txtRoll.setText("");
        txtName.setText("");
        txtRoom.setText("");
        txtSearch.setText(""); // clear search field
        loadTable();           // reload table so all rows are visible
    }

    private void loadTable(){
        model.setRowCount(0);
        Vector<Vector<Object>> rows = hf.getAllStudents();
        for(Vector<Object> r: rows) model.addRow(r);
    }
    private void exportPDF() {

        try {

            Document document = new Document();

            PdfWriter.getInstance(
                    document,
                    new FileOutputStream("StudentReport.pdf")
            );

            document.open();

            document.add(new Paragraph("HOSTEL STUDENT REPORT"));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("--------------------------------------"));
            document.add(new Paragraph(" "));

            Connection con = DBConnection.getConnection();

            String sql = "SELECT * FROM hostel";

            PreparedStatement ps = con.prepareStatement(sql);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                document.add(
                        new Paragraph(
                                "Roll: " + rs.getString("roll")
                                        + "    Name: " + rs.getString("name")
                                        + "    Room: " + rs.getString("room")
                        )
                );
            }

            document.close();

            JOptionPane.showMessageDialog(
                    this,
                    "PDF Generated Successfully ✅\nSaved as StudentReport.pdf"
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "PDF Error: " + e.getMessage()
            );
        }
    }
    public static void main(String[] args){
        SwingUtilities.invokeLater(() -> new HostelForm().setVisible(true));
    }
}