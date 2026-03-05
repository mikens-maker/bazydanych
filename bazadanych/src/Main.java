import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

    class Main extends JFrame {

    JTable table;
    DefaultTableModel model;

    JTextField tytulField = new JTextField(10);
    JTextField autorField = new JTextField(10);
    JTextField rokField = new JTextField(5);

    public Main() {

        setTitle("Księgozbiór");
        setSize(600,400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        model = new DefaultTableModel(new String[]{"ID","Tytuł","Autor","Rok"},0);
        table = new JTable(model);

        JScrollPane pane = new JScrollPane(table);

        JButton dodaj = new JButton("Dodaj");
        JButton usun = new JButton("Usuń");
        JButton aktualizuj = new JButton("Aktualizuj");

        JPanel panel = new JPanel();
        panel.add(new JLabel("Tytuł"));
        panel.add(tytulField);
        panel.add(new JLabel("Autor"));
        panel.add(autorField);
        panel.add(new JLabel("Rok"));
        panel.add(rokField);

        panel.add(dodaj);
        panel.add(usun);
        panel.add(aktualizuj);

        add(pane, BorderLayout.CENTER);
        add(panel, BorderLayout.SOUTH);

        loadData();

        dodaj.addActionListener(e -> addBook());
        usun.addActionListener(e -> deleteBook());
        aktualizuj.addActionListener(e -> updateBook());

        setVisible(true);
    }

    void loadData() {
        model.setRowCount(0);

        try {
            Connection conn = polaczenie.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM ksiazki");

            while(rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("tytul"),
                        rs.getString("autor"),
                        rs.getInt("rok_wydania")
                });
            }

        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    void addBook() {

        try {
            Connection conn = polaczenie.getConnection();

            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO ksiazki(tytul,autor,rok_wydania) VALUES (?,?,?)"
            );

            ps.setString(1, tytulField.getText());
            ps.setString(2, autorField.getText());
            ps.setInt(3, Integer.parseInt(rokField.getText()));

            ps.executeUpdate();

            loadData();

        } catch(Exception e) {
            e.printStackTrace();
        }
    }

        void deleteBook() {

            int row = table.getSelectedRow();

            if(row == -1){
                JOptionPane.showMessageDialog(this, "Wybierz książkę do usunięcia!");
                return;
            }

            int id = (int) model.getValueAt(row,0);

            try {
                Connection conn = polaczenie.getConnection();

                PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM ksiazki WHERE id=?"
                );

                ps.setInt(1,id);
                ps.executeUpdate();

                loadData();

            } catch(Exception e) {
                e.printStackTrace();
            }
        }

        void updateBook() {

            int row = table.getSelectedRow();

            if(row == -1){
                JOptionPane.showMessageDialog(this, "Wybierz książkę z tabeli!");
                return;
            }

            int id = (int) model.getValueAt(row,0);

            try {
                Connection conn = polaczenie.getConnection();

                PreparedStatement ps = conn.prepareStatement(
                        "UPDATE ksiazki SET tytul=?,autor=?,rok_wydania=? WHERE id=?"
                );

                ps.setString(1, tytulField.getText());
                ps.setString(2, autorField.getText());
                ps.setInt(3, Integer.parseInt(rokField.getText()));
                ps.setInt(4,id);

                ps.executeUpdate();

                loadData();

            } catch(Exception e) {
                e.printStackTrace();
            }
        }

    public static void main(String[] args) {
        new Main();
    }
}