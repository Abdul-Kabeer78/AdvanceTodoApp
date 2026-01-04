
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

public class AdvancedTodoApp extends JFrame {

    // ================= TASK MODEL =================
    static class Task implements Serializable {
        String title;
        String priority;
        LocalDate dueDate;
        boolean completed;
        String category;

        public String toString() {
            String status = completed ? "✓ " : "○ ";
            String prioritySymbol = getPrioritySymbol();
            return String.format("%s %s %-20s | %-8s | %s",
                    status, prioritySymbol,
                    (title.length() > 20 ? title.substring(0, 17) + "..." : title),
                    category,
                    dueDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));
        }

        private String getPrioritySymbol() {
            switch(priority) {
                case "High": return "⬆";
                case "Medium": return "➡";
                case "Low": return "⬇";
                default: return "○";
            }
        }

        public Color getPriorityColor() {
            switch(priority) {
                case "High": return new Color(255, 95, 95);
                case "Medium": return new Color(255, 195, 95);
                case "Low": return new Color(95, 195, 95);
                default: return Color.GRAY;
            }
        }
    }

    private DefaultListModel<Task> model = new DefaultListModel<>();
    private JList<Task> list;
    private JTextField titleField;
    private JComboBox<String> priorityBox;
    private JTextField dueDateField;
    private JComboBox<String> categoryBox;
    private JLabel statsLabel;

    private static final String FILE = "tasks.dat";
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // Color Scheme
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private final Color BACKGROUND_COLOR = new Color(25, 25, 35);
    private final Color PANEL_COLOR = new Color(35, 35, 45);
    private final Color ACCENT_COLOR = new Color(46, 204, 113);
    private final Color WARNING_COLOR = new Color(231, 76, 60);
    private final Color TEXT_COLOR = new Color(220, 220, 220);
    private final Color VIEW_BUTTON_COLOR = new Color(155, 89, 182); // Purple for view button

    // ================= CONSTRUCTOR =================
    public AdvancedTodoApp() {
        setTitle("🚀 Advanced To-Do Manager");
        setSize(850, 750);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Setup custom look and feel
        setupLookAndFeel();

        // Initialize components
        initializeComponents();

        // Create and setup main layout
        createLayout();

        // Load saved tasks
        loadTasks();
        updateStats();

        setVisible(true);
    }

    private void setupLookAndFeel() {
        try {
            UIManager.setLookAndFeel(new FlatMacDarkLaf());
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 5);
            UIManager.put("Panel.background", BACKGROUND_COLOR);
            UIManager.put("List.background", PANEL_COLOR);
            UIManager.put("List.foreground", TEXT_COLOR);
            UIManager.put("List.selectionBackground", SECONDARY_COLOR);
            UIManager.put("List.selectionForeground", Color.WHITE);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initializeComponents() {
        // Title field with placeholder
        titleField = createStyledTextField("Enter task description...");

        // Priority dropdown
        priorityBox = new JComboBox<>(new String[]{"High", "Medium", "Low"});
        styleComboBox(priorityBox);

        // Due date field with today's date as default
        dueDateField = createStyledTextField(LocalDate.now().format(DATE_FORMATTER));

        // Category dropdown
        categoryBox = new JComboBox<>(new String[]{"Personal", "Work", "Shopping", "Health", "Education", "Other"});
        styleComboBox(categoryBox);

        // Task list with custom renderer
        list = new JList<>(model);
        list.setCellRenderer(new TaskCellRenderer());
        list.setFixedCellHeight(50);
        list.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Stats label
        statsLabel = new JLabel();
        statsLabel.setForeground(TEXT_COLOR);
        statsLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
    }

    private JTextField createStyledTextField(String placeholder) {
        JTextField field = new JTextField(20);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(TEXT_COLOR);
        field.setBackground(new Color(50, 50, 60));
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 70, 80), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        // Add placeholder functionality
        field.setText(placeholder);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(Color.WHITE);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(TEXT_COLOR);
                }
            }
        });

        return field;
    }

    private void styleComboBox(JComboBox<String> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        combo.setBackground(new Color(50, 50, 60));
        combo.setForeground(TEXT_COLOR);
        combo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 70, 80), 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
    }

    private void createLayout() {
        // Main container with gradient background
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                Color color1 = new Color(30, 30, 40);
                Color color2 = new Color(20, 20, 30);
                GradientPaint gp = new GradientPaint(0, 0, color1, getWidth(), getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header panel
        JPanel headerPanel = createHeaderPanel();

        // Input panel
        JPanel inputPanel = createInputPanel();

        // List panel with stats
        JPanel listPanel = createListPanel();

        // Button panel
        JPanel buttonPanel = createButtonPanel();

        // Assemble main panel
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(inputPanel, BorderLayout.CENTER);
        mainPanel.add(listPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel titleLabel = new JLabel("📝 To-Do Master");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);

        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        statsPanel.setOpaque(false);
        statsPanel.add(statsLabel);

        panel.add(titleLabel, BorderLayout.WEST);
        panel.add(statsPanel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 70), 2),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(createStyledLabel("Task:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3;
        panel.add(titleField, gbc);

        // Priority
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        panel.add(createStyledLabel("Priority:"), gbc);
        gbc.gridx = 1;
        panel.add(priorityBox, gbc);

        // Due Date
        gbc.gridx = 2;
        panel.add(createStyledLabel("Due Date:"), gbc);
        gbc.gridx = 3;
        panel.add(dueDateField, gbc);

        // Category
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(createStyledLabel("Category:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3;
        panel.add(categoryBox, gbc);

        return panel;
    }

    private JPanel createListPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 70), 2),
                "Your Tasks",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14),
                TEXT_COLOR
        ));

        JScrollPane scrollPane = new JScrollPane(list);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(PANEL_COLOR);

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 15));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        // Create styled buttons
        JButton addBtn = createStyledButton("➕ Add Task", PRIMARY_COLOR, e -> addTask());
        JButton doneBtn = createStyledButton("✓ Complete", ACCENT_COLOR, e -> markDone());
        JButton deleteBtn = createStyledButton("🗑️ Delete", WARNING_COLOR, e -> deleteTask());
        JButton viewBtn = createStyledButton("👁️ View Tasks", VIEW_BUTTON_COLOR, e -> viewAllTasks());
        JButton exportBtn = createStyledButton("📤 Export", SECONDARY_COLOR, e -> exportToText());
        JButton clearBtn = createStyledButton("🧹 Clear All", new Color(155, 89, 182), e -> clearAllTasks());
        JButton refreshBtn = createStyledButton("🔄 Refresh", new Color(52, 152, 219), e -> refreshList());

        panel.add(addBtn);
        panel.add(doneBtn);
        panel.add(deleteBtn);
        panel.add(viewBtn);
        panel.add(exportBtn);
        panel.add(clearBtn);
        panel.add(refreshBtn);

        return panel;
    }

    private JButton createStyledButton(String text, Color color, ActionListener action) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 2),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.brighter());
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(color.brighter().brighter(), 2),
                        BorderFactory.createEmptyBorder(10, 15, 10, 15)
                ));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(color.darker(), 2),
                        BorderFactory.createEmptyBorder(10, 15, 10, 15)
                ));
            }
        });

        button.addActionListener(action);
        return button;
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(TEXT_COLOR);
        return label;
    }

    // ================= TASK CELL RENDERER =================
    class TaskCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                                                      int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

            if (value instanceof Task) {
                Task task = (Task) value;

                // Set text
                setText(task.toString());

                // Set colors based on task status and priority
                if (task.completed) {
                    setBackground(new Color(60, 70, 60));
                    setForeground(new Color(150, 150, 150));
                    setFont(getFont().deriveFont(Font.ITALIC));
                } else {
                    setBackground(isSelected ?
                            task.getPriorityColor().darker().darker() :
                            PANEL_COLOR);
                    setForeground(TEXT_COLOR);

                    // Highlight overdue tasks
                    if (task.dueDate.isBefore(LocalDate.now())) {
                        setForeground(WARNING_COLOR);
                        setText("⚠ " + getText());
                    }
                }

                // Set icon based on priority
                setIcon(createPriorityIcon(task.priority, task.getPriorityColor()));

                // Add padding
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(70, 70, 80)),
                        BorderFactory.createEmptyBorder(10, 15, 10, 15)
                ));
            }

            return this;
        }

        private Icon createPriorityIcon(String priority, Color color) {
            JLabel iconLabel = new JLabel();
            iconLabel.setPreferredSize(new Dimension(20, 20));
            iconLabel.setOpaque(true);
            iconLabel.setBackground(color);
            iconLabel.setBorder(BorderFactory.createLineBorder(color.darker(), 1));

            // Create a simple icon from the label
            return new Icon() {
                @Override
                public void paintIcon(Component c, Graphics g, int x, int y) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2d.setColor(color);
                    g2d.fillRoundRect(x, y, getIconWidth(), getIconHeight(), 5, 5);
                    g2d.setColor(color.darker());
                    g2d.drawRoundRect(x, y, getIconWidth(), getIconHeight(), 5, 5);
                    g2d.dispose();
                }

                @Override
                public int getIconWidth() { return 20; }
                @Override
                public int getIconHeight() { return 20; }
            };
        }
    }

    // ================= TASK FUNCTIONS =================
    private void addTask() {
        try {
            String title = titleField.getText().trim();
            String placeholder = "Enter task description...";

            if (title.isEmpty() || title.equals(placeholder)) {
                JOptionPane.showMessageDialog(this,
                        "Please enter a task description!",
                        "Input Error",
                        JOptionPane.WARNING_MESSAGE);
                titleField.requestFocus();
                return;
            }

            Task t = new Task();
            t.title = title;
            t.priority = priorityBox.getSelectedItem().toString();
            t.category = categoryBox.getSelectedItem().toString();

            try {
                t.dueDate = LocalDate.parse(dueDateField.getText(), DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                JOptionPane.showMessageDialog(this,
                        "Please use valid date format: YYYY-MM-DD\nExample: " + LocalDate.now().format(DATE_FORMATTER),
                        "Date Format Error",
                        JOptionPane.ERROR_MESSAGE);
                dueDateField.requestFocus();
                return;
            }

            t.completed = false;
            model.addElement(t);
            saveTasks();

            // Reset input fields
            titleField.setText(placeholder);
            titleField.setForeground(TEXT_COLOR);
            priorityBox.setSelectedIndex(1); // Medium priority
            dueDateField.setText(LocalDate.now().format(DATE_FORMATTER));
            categoryBox.setSelectedIndex(0); // Personal

            updateStats();
            checkReminders();

            // Auto-scroll to new task
            list.ensureIndexIsVisible(model.size() - 1);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "An unexpected error occurred: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void markDone() {
        Task t = list.getSelectedValue();
        if (t != null) {
            t.completed = !t.completed; // Toggle completion
            list.repaint();
            saveTasks();
            updateStats();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Please select a task to mark as complete!",
                    "No Selection",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void deleteTask() {
        int index = list.getSelectedIndex();
        if (index != -1) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete this task?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                model.remove(index);
                saveTasks();
                updateStats();
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Please select a task to delete!",
                    "No Selection",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void clearAllTasks() {
        if (model.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No tasks to clear!",
                    "Info",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete ALL tasks?",
                "Confirm Clear All",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            model.clear();
            saveTasks();
            updateStats();
        }
    }

    private void refreshList() {
        list.repaint();
        updateStats();
        JOptionPane.showMessageDialog(this,
                "List refreshed!",
                "Refresh",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ================= VIEW TASKS FUNCTION =================
    private void viewAllTasks() {
        if (model.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No tasks to view!",
                    "Empty List",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Create a custom dialog for viewing tasks
        JDialog viewDialog = new JDialog(this, "📋 All Tasks Overview", true);
        viewDialog.setSize(900, 600);
        viewDialog.setLocationRelativeTo(this);

        // Create main panel with gradient background
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                Color color1 = new Color(40, 40, 50);
                Color color2 = new Color(30, 30, 40);
                GradientPaint gp = new GradientPaint(0, 0, color1, getWidth(), getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Create header with summary
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel headerLabel = new JLabel("📋 Task Overview - Total: " + model.size() + " tasks");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        headerLabel.setForeground(Color.WHITE);

        // Calculate statistics
        int completed = 0;
        int pending = 0;
        int overdue = 0;

        for (int i = 0; i < model.size(); i++) {
            Task t = model.get(i);
            if (t.completed) completed++;
            else pending++;
            if (!t.completed && t.dueDate.isBefore(LocalDate.now())) overdue++;
        }

        JLabel statsLabel = new JLabel(String.format("✓ Completed: %d | ○ Pending: %d | ⚠ Overdue: %d",
                completed, pending, overdue));
        statsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        statsLabel.setForeground(TEXT_COLOR);

        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        statsPanel.setOpaque(false);
        statsPanel.add(statsLabel);

        headerPanel.add(headerLabel, BorderLayout.WEST);
        headerPanel.add(statsPanel, BorderLayout.EAST);

        // Filter panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterPanel.setOpaque(false);
        filterPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 70), 1),
                "Filters",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                TEXT_COLOR
        ));

        // Create table model
        String[] columns = {"#", "Status", "Task", "Priority", "Category", "Due Date", "Days Left"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };

        // Populate table with tasks
        for (int i = 0; i < model.size(); i++) {
            Task t = model.get(i);
            String status = t.completed ? "✓ Completed" : "○ Pending";
            String priorityColor = "";
            switch(t.priority) {
                case "High": priorityColor = "🔴 "; break;
                case "Medium": priorityColor = "🟡 "; break;
                case "Low": priorityColor = "🟢 "; break;
            }

            long daysLeft = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), t.dueDate);
            String daysLeftStr;
            if (t.completed) {
                daysLeftStr = "Completed";
            } else if (daysLeft < 0) {
                daysLeftStr = "⚠ Overdue by " + Math.abs(daysLeft) + " days";
            } else if (daysLeft == 0) {
                daysLeftStr = "Due Today!";
            } else {
                daysLeftStr = daysLeft + " days";
            }

            tableModel.addRow(new Object[]{
                    i + 1,
                    status,
                    t.title,
                    priorityColor + t.priority,
                    t.category,
                    t.dueDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")),
                    daysLeftStr
            });
        }

        // Create table with custom renderer
        JTable taskTable = new JTable(tableModel);
        taskTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        taskTable.setRowHeight(35);
        taskTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        taskTable.getTableHeader().setBackground(new Color(60, 60, 70));
        taskTable.getTableHeader().setForeground(Color.WHITE);
        taskTable.setBackground(PANEL_COLOR);
        taskTable.setForeground(TEXT_COLOR);
        taskTable.setGridColor(new Color(70, 70, 80));
        taskTable.setSelectionBackground(SECONDARY_COLOR);
        taskTable.setSelectionForeground(Color.WHITE);

        // Set row sorter
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        taskTable.setRowSorter(sorter);

        // Center align all columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < taskTable.getColumnCount(); i++) {
            taskTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Custom renderer for priority column
        taskTable.getColumnModel().getColumn(3).setCellRenderer(new PriorityTableCellRenderer());

        // Custom renderer for status column
        taskTable.getColumnModel().getColumn(1).setCellRenderer(new StatusTableCellRenderer());

        // Custom renderer for days left column
        taskTable.getColumnModel().getColumn(6).setCellRenderer(new DaysLeftTableCellRenderer());

        JScrollPane scrollPane = new JScrollPane(taskTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 70), 1));
        scrollPane.getViewport().setBackground(PANEL_COLOR);

        JButton showAllBtn = createStyledButton("All Tasks", PRIMARY_COLOR, e -> showAllTasks(sorter));
        JButton showCompletedBtn = createStyledButton("Completed Only", ACCENT_COLOR, e -> filterCompletedTasks(sorter));
        JButton showPendingBtn = createStyledButton("Pending Only", WARNING_COLOR, e -> filterPendingTasks(sorter));
        JButton showOverdueBtn = createStyledButton("Overdue Only", new Color(231, 76, 60), e -> filterOverdueTasks(sorter));

        filterPanel.add(showAllBtn);
        filterPanel.add(showCompletedBtn);
        filterPanel.add(showPendingBtn);
        filterPanel.add(showOverdueBtn);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setOpaque(false);

        JButton closeBtn = createStyledButton("Close", new Color(100, 100, 120), e -> viewDialog.dispose());
        JButton printBtn = createStyledButton("Print Summary", SECONDARY_COLOR, e -> printTaskSummary());

        buttonPanel.add(printBtn);
        buttonPanel.add(closeBtn);

        // Assemble top panel for header and filters
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(headerPanel, BorderLayout.NORTH);
        topPanel.add(filterPanel, BorderLayout.CENTER);

        // Assemble the dialog
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        viewDialog.setContentPane(mainPanel);
        viewDialog.setVisible(true);
    }

    // ================= TABLE CELL RENDERERS =================
    class PriorityTableCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            String text = value.toString();
            if (text.contains("High")) {
                setForeground(new Color(255, 95, 95));
                setFont(getFont().deriveFont(Font.BOLD));
            } else if (text.contains("Medium")) {
                setForeground(new Color(255, 195, 95));
                setFont(getFont().deriveFont(Font.BOLD));
            } else if (text.contains("Low")) {
                setForeground(new Color(95, 195, 95));
                setFont(getFont().deriveFont(Font.BOLD));
            }

            return this;
        }
    }

    class StatusTableCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            String status = value.toString();
            if (status.contains("Completed")) {
                setForeground(ACCENT_COLOR);
                setFont(getFont().deriveFont(Font.BOLD));
            } else {
                setForeground(WARNING_COLOR);
                setFont(getFont().deriveFont(Font.BOLD));
            }

            return this;
        }
    }

    class DaysLeftTableCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            String daysLeft = value.toString();
            if (daysLeft.contains("Overdue")) {
                setForeground(WARNING_COLOR);
                setFont(getFont().deriveFont(Font.BOLD));
            } else if (daysLeft.contains("Due Today")) {
                setForeground(new Color(255, 195, 95));
                setFont(getFont().deriveFont(Font.BOLD));
            } else if (daysLeft.contains("Completed")) {
                setForeground(ACCENT_COLOR);
            }

            return this;
        }
    }

    // ================= FILTER FUNCTIONS =================
    private void showAllTasks(TableRowSorter<DefaultTableModel> sorter) {
        sorter.setRowFilter(null);
    }

    private void filterCompletedTasks(TableRowSorter<DefaultTableModel> sorter) {
        RowFilter<DefaultTableModel, Object> rf = RowFilter.regexFilter("✓ Completed", 1);
        sorter.setRowFilter(rf);
    }

    private void filterPendingTasks(TableRowSorter<DefaultTableModel> sorter) {
        RowFilter<DefaultTableModel, Object> rf = RowFilter.regexFilter("○ Pending", 1);
        sorter.setRowFilter(rf);
    }

    private void filterOverdueTasks(TableRowSorter<DefaultTableModel> sorter) {
        RowFilter<DefaultTableModel, Object> rf = RowFilter.regexFilter("Overdue", 6);
        sorter.setRowFilter(rf);
    }

    private void printTaskSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("=".repeat(60)).append("\n");
        summary.append("TASK SUMMARY REPORT - ").append(LocalDate.now()).append("\n");
        summary.append("=".repeat(60)).append("\n\n");

        int completed = 0, pending = 0, overdue = 0;

        for (int i = 0; i < model.size(); i++) {
            Task t = model.get(i);
            summary.append(String.format("%3d. ", i + 1));
            summary.append(t.completed ? "[✓] " : "[ ] ");
            summary.append(t.title).append("\n");
            summary.append("     Priority: ").append(t.priority);
            summary.append(" | Category: ").append(t.category);
            summary.append(" | Due: ").append(t.dueDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));

            if (!t.completed) {
                long daysLeft = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), t.dueDate);
                if (daysLeft < 0) {
                    summary.append(" | ⚠ OVERDUE by ").append(Math.abs(daysLeft)).append(" days");
                    overdue++;
                } else if (daysLeft == 0) {
                    summary.append(" | ⚠ DUE TODAY!");
                } else {
                    summary.append(" | Due in ").append(daysLeft).append(" days");
                }
            }
            summary.append("\n").append("-".repeat(60)).append("\n");

            if (t.completed) completed++;
            else pending++;
        }

        summary.append("\n").append("=".repeat(60)).append("\n");
        summary.append("SUMMARY:\n");
        summary.append("  Total Tasks: ").append(model.size()).append("\n");
        summary.append("  Completed: ").append(completed).append("\n");
        summary.append("  Pending: ").append(pending).append("\n");
        summary.append("  Overdue: ").append(overdue).append("\n");
        summary.append("=".repeat(60));

        JTextArea textArea = new JTextArea(summary.toString());
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textArea.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 400));

        JOptionPane.showMessageDialog(this, scrollPane, "Task Summary", JOptionPane.INFORMATION_MESSAGE);
    }

    private void saveTasks() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE))) {
            ArrayList<Task> tasks = new ArrayList<>();
            for (int i = 0; i < model.size(); i++)
                tasks.add(model.get(i));
            out.writeObject(tasks);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error saving tasks: " + e.getMessage(),
                    "Save Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    private void loadTasks() {
        File file = new File(FILE);
        if (!file.exists()) return;

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILE))) {
            ArrayList<Task> tasks = (ArrayList<Task>) in.readObject();
            tasks.forEach(model::addElement);
        } catch (Exception e) {
            System.err.println("Error loading tasks: " + e.getMessage());
        }
    }

    private void checkReminders() {
        boolean hasReminders = false;
        StringBuilder reminders = new StringBuilder("⏰ Today's Reminders:\n\n");

        for (int i = 0; i < model.size(); i++) {
            Task t = model.get(i);
            if (!t.completed && t.dueDate.equals(LocalDate.now())) {
                hasReminders = true;
                reminders.append("• ").append(t.title).append("\n");
            }
        }

        if (hasReminders) {
            reminders.append("\nComplete these tasks today!");
            JOptionPane.showMessageDialog(this,
                    reminders.toString(),
                    "Daily Reminder",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void exportToText() {
        try (PrintWriter pw = new PrintWriter("TodoTasks.txt")) {
            pw.println("=".repeat(50));
            pw.println("TO-DO LIST EXPORT - " + LocalDate.now());
            pw.println("=".repeat(50));
            pw.println();

            int total = model.size();
            int completed = 0;

            for (int i = 0; i < model.size(); i++) {
                Task t = model.get(i);
                pw.printf("%d. %s\n", i + 1, t.toString());
                if (t.completed) completed++;
            }

            pw.println();
            pw.println("=".repeat(50));
            pw.printf("SUMMARY: %d tasks total, %d completed, %d pending\n",
                    total, completed, total - completed);
            pw.println("=".repeat(50));

            JOptionPane.showMessageDialog(this,
                    "✅ Tasks successfully exported to TodoTasks.txt!\n" +
                            "Total tasks: " + total + "\n" +
                            "Completed: " + completed + "\n" +
                            "Pending: " + (total - completed),
                    "Export Successful",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Export failed: " + e.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStats() {
        int total = model.size();
        int completed = 0;
        int overdue = 0;

        for (int i = 0; i < model.size(); i++) {
            Task t = model.get(i);
            if (t.completed) completed++;
            if (!t.completed && t.dueDate.isBefore(LocalDate.now())) overdue++;
        }

        String stats = String.format("📊 Tasks: %d total | %d completed | %d pending | %d overdue",
                total, completed, total - completed, overdue);
        statsLabel.setText(stats);
    }

    // ================= MAIN =================
    public static void main(String[] args) {
        // Set modern look and feel
        try {
            UIManager.setLookAndFeel(new FlatMacDarkLaf());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Run the application
        SwingUtilities.invokeLater(() -> {
            AdvancedTodoApp app = new AdvancedTodoApp();
            app.setVisible(true);
        });
    }
}
