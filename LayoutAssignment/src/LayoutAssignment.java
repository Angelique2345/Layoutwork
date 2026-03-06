import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class LayoutAssignment extends JFrame {

    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField ageField;
    private JLabel pictureLabel;
    private JLabel statusLabel;
    private String lastFirstName = "", lastLastName = "", lastAge = "";

    // Colors matching the design
    private final Color TEAL_DARK   = new Color(26, 111, 138);
    private final Color TEAL_BRIGHT = new Color(26, 157, 196);
    private final Color GREEN_ICON  = new Color(142, 201, 107);
    private final Color BG_CONTENT  = new Color(232, 238, 242);
    private final Color BTN_BORDER  = new Color(42, 110, 68);

    public LayoutAssignment() {
        setTitle("Layout Assignment");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // ── Outer frame panel (teal border effect) ──────────────────────────
        JPanel outerFrame = new JPanel(new BorderLayout());
        outerFrame.setBackground(TEAL_BRIGHT);
        outerFrame.setBorder(BorderFactory.createLineBorder(TEAL_BRIGHT, 6));

        // ── Title bar ───────────────────────────────────────────────────────
        JPanel titleBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        titleBar.setBackground(TEAL_BRIGHT);

        JLabel iconBadge = new JLabel("Icon");
        iconBadge.setOpaque(true);
        iconBadge.setBackground(GREEN_ICON);
        iconBadge.setForeground(new Color(42, 74, 26));
        iconBadge.setFont(new Font("Monospaced", Font.BOLD, 12));
        iconBadge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(106, 173, 72)),
                BorderFactory.createEmptyBorder(2, 10, 2, 10)
        ));
        titleBar.add(iconBadge);

        // ── Content area ────────────────────────────────────────────────────
        JPanel contentArea = new JPanel();
        contentArea.setBackground(BG_CONTENT);
        contentArea.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        contentArea.setLayout(new BoxLayout(contentArea, BoxLayout.Y_AXIS));

        // ── Form + Picture row ───────────────────────────────────────────────
        JPanel formRow = new JPanel(new BorderLayout(20, 0));
        formRow.setBackground(BG_CONTENT);

        // Fields panel
        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setBackground(BG_CONTENT);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 4, 7, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        firstNameField = createStyledField();
        lastNameField  = createStyledField();
        ageField       = createStyledField();

        addFormRow(fieldsPanel, gbc, "First Name", firstNameField, 0);
        addFormRow(fieldsPanel, gbc, "Last Name",  lastNameField,  1);
        addFormRow(fieldsPanel, gbc, "Age",        ageField,       2);

        // Picture box
        pictureLabel = new JLabel("Picture Here", SwingConstants.CENTER);
        pictureLabel.setPreferredSize(new Dimension(140, 140));
        pictureLabel.setMinimumSize(new Dimension(140, 140));
        pictureLabel.setMaximumSize(new Dimension(140, 140));
        pictureLabel.setFont(new Font("Monospaced", Font.PLAIN, 13));
        pictureLabel.setForeground(new Color(85, 85, 85));
        pictureLabel.setBackground(Color.WHITE);
        pictureLabel.setOpaque(true);
        pictureLabel.setBorder(BorderFactory.createLineBorder(new Color(42, 95, 120), 2));
        pictureLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        pictureLabel.setToolTipText("Click to upload a picture");

        pictureLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { choosePicture(); }
            public void mouseEntered(MouseEvent e) {
                pictureLabel.setBorder(BorderFactory.createLineBorder(TEAL_BRIGHT, 2));
            }
            public void mouseExited(MouseEvent e) {
                pictureLabel.setBorder(BorderFactory.createLineBorder(new Color(42, 95, 120), 2));
            }
        });

        formRow.add(fieldsPanel, BorderLayout.CENTER);
        formRow.add(pictureLabel, BorderLayout.EAST);

        // ── Button row ───────────────────────────────────────────────────────
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        buttonRow.setBackground(BG_CONTENT);
        buttonRow.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));

        // UP / Down stacked
        JPanel upDownPanel = new JPanel(new GridLayout(2, 1, 0, 6));
        upDownPanel.setBackground(BG_CONTENT);
        JButton upBtn   = createBtn("UP",     72, 34);
        JButton downBtn = createBtn("Down",   72, 34);
        upDownPanel.add(upBtn);
        upDownPanel.add(downBtn);

        JButton enterBtn  = createBtn("Enter",  120, 44);
        JButton cancelBtn = createBtn("Cancel", 120, 44);
        JButton undoBtn   = createBtn("Undo",   120, 44);

        buttonRow.add(upDownPanel);
        buttonRow.add(enterBtn);
        buttonRow.add(cancelBtn);
        buttonRow.add(undoBtn);

        // ── Status label ─────────────────────────────────────────────────────
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Monospaced", Font.PLAIN, 11));
        statusLabel.setForeground(new Color(42, 110, 68));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 2, 0, 0));
        statusLabel.setAlignmentX(LEFT_ALIGNMENT);

        // ── Assemble content area ─────────────────────────────────────────────
        contentArea.add(formRow);
        contentArea.add(buttonRow);
        contentArea.add(statusLabel);

        // ── Assemble window ───────────────────────────────────────────────────
        outerFrame.add(titleBar,   BorderLayout.NORTH);
        outerFrame.add(contentArea, BorderLayout.CENTER);

        // ── Button actions ────────────────────────────────────────────────────
        enterBtn.addActionListener(e -> enterRecord());
        cancelBtn.addActionListener(e -> cancelRecord());
        undoBtn.addActionListener(e -> undoRecord());
        upBtn.addActionListener(e -> setStatus("Navigated UP."));
        downBtn.addActionListener(e -> setStatus("Navigated DOWN."));

        // Main window layout
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(new Color(208, 208, 208));
        wrapper.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JLabel title = new JLabel("Layout Assignment");
        title.setFont(new Font("Monospaced", Font.BOLD, 15));
        title.setForeground(new Color(26, 127, 160));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));

        wrapper.add(title,      BorderLayout.NORTH);
        wrapper.add(outerFrame, BorderLayout.CENTER);

        setContentPane(wrapper);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private JTextField createStyledField() {
        JTextField tf = new JTextField(20);
        tf.setBackground(new Color(32, 111, 138));
        tf.setForeground(new Color(204, 232, 240));
        tf.setCaretColor(Color.WHITE);
        tf.setFont(new Font("Monospaced", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        return tf;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc,
                            String labelText, JTextField field, int row) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel lbl = new JLabel(labelText, SwingConstants.RIGHT);
        lbl.setFont(new Font("Monospaced", Font.PLAIN, 13));
        lbl.setForeground(new Color(26, 26, 26));
        lbl.setPreferredSize(new Dimension(90, 36));
        panel.add(lbl, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        field.setPreferredSize(new Dimension(280, 36));
        panel.add(field, gbc);
    }

    private JButton createBtn(String text, int w, int h) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(w, h));
        btn.setFont(new Font("Monospaced", Font.BOLD, 13));
        btn.setBackground(Color.WHITE);
        btn.setForeground(new Color(26, 26, 26));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BTN_BORDER, 2),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(new Color(232, 245, 237)); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(Color.WHITE); }
            public void mousePressed(MouseEvent e) { btn.setBackground(new Color(200, 232, 212)); }
            public void mouseReleased(MouseEvent e){ btn.setBackground(new Color(232, 245, 237)); }
        });
        return btn;
    }

    private void choosePicture() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select a Picture");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Image files", "jpg", "jpeg", "png", "gif", "bmp", "webp"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try {
                BufferedImage img = ImageIO.read(file);
                if (img != null) {
                    Image scaled = img.getScaledInstance(136, 136, Image.SCALE_SMOOTH);
                    pictureLabel.setIcon(new ImageIcon(scaled));
                    pictureLabel.setText("");
                    setStatus("Picture loaded: " + file.getName());
                }
            } catch (Exception ex) {
                setStatus("Could not load image: " + ex.getMessage());
            }
        }
    }

    private void enterRecord() {
        String fn  = firstNameField.getText().trim();
        String ln  = lastNameField.getText().trim();
        String age = ageField.getText().trim();
        if (fn.isEmpty() || ln.isEmpty() || age.isEmpty()) {
            setStatus("Please fill in all fields.");
            statusLabel.setForeground(new Color(192, 57, 43));
            return;
        }
        lastFirstName = fn; lastLastName = ln; lastAge = age;
        setStatus("Entered: " + fn + " " + ln + ", Age " + age);
        statusLabel.setForeground(new Color(42, 110, 68));
    }

    private void cancelRecord() {
        firstNameField.setText("");
        lastNameField.setText("");
        ageField.setText("");
        setStatus("Fields cleared.");
        statusLabel.setForeground(new Color(42, 110, 68));
    }

    private void undoRecord() {
        if (!lastFirstName.isEmpty()) {
            firstNameField.setText(lastFirstName);
            lastNameField.setText(lastLastName);
            ageField.setText(lastAge);
            setStatus("Last entry restored.");
        } else {
            setStatus("Nothing to undo.");
        }
        statusLabel.setForeground(new Color(42, 110, 68));
    }

    private void setStatus(String msg) {
        statusLabel.setText(msg);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LayoutAssignment::new);
    }
}
