package com.university.equipment.gui.swing;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.Comparator;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.university.equipment.gui.SampleData;
import com.university.equipment.model.Category;
import com.university.equipment.model.Equipment;
import com.university.equipment.model.GenericEquipment;
import com.university.equipment.model.Status;
import com.university.equipment.repository.EquipmentRepository;
import com.university.equipment.repository.InMemoryEquipmentRepository;

/**
 * Chapter 4 exercise: the application logic is intentionally written
 * directly in the event handlers of this class. Window creation, layout,
 * validation, equipment creation, repository access and user messages are
 * all handled here. Chapter 4 explains why this becomes a problem.
 */
public class SwingEquipmentApp {

    private final EquipmentRepository repository =
            new InMemoryEquipmentRepository();

    private JFrame frame;

    private JTable table;
    private EquipmentTableModel tableModel;

    private JTextField searchField;

    private int nextId;

    public static void main(String[] args) {

        // Swing components must be created on the Event Dispatch Thread.
        SwingUtilities.invokeLater(() -> {
            new SwingEquipmentApp().createGUI();
        });
    }

    private void createGUI() {

        SampleData.populate(repository);
        nextId = SampleData.nextFreeId(repository);

        frame = new JFrame(
                "Equipment Management System - Swing"
        );

        frame.setSize(900, 600);
        frame.setMinimumSize(new Dimension(700, 400));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        frame.setLayout(new BorderLayout(10, 10));

        // TOP: Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        searchPanel.add(new JLabel("Search equipment:"));

        searchField = new JTextField(25);

        searchPanel.add(searchField);

        frame.add(searchPanel, BorderLayout.NORTH);

        // CENTER: Table
        tableModel = new EquipmentTableModel(
                repository.findAll()
                        .stream()
                        .sorted(Comparator.comparingInt(Equipment::getId))
                        .toList()
        );

        table = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(table);

        frame.add(scrollPane, BorderLayout.CENTER);

        // SOUTH: Buttons
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER)
        );

        JButton addButton = new JButton("Add");
        JButton deleteButton = new JButton("Delete");
        JButton refreshButton = new JButton("Refresh");

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        frame.add(buttonPanel, BorderLayout.SOUTH);

        // EVENT HANDLERS
        addButton.addActionListener(e -> addEquipmentWithDialog());

        deleteButton.addActionListener(e -> deleteEquipment());

        refreshButton.addActionListener(e -> {
            searchField.setText("");
            refreshTable();
        });

        // Live search: the table is filtered each time the text changes.
        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        searchEquipment();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        searchEquipment();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        searchEquipment();
                    }
                }
        );

        frame.setVisible(true);
    }

    private void addEquipmentWithDialog() {

        JTextField nameInput = new JTextField(15);

        JComboBox<Category> categoryInput =
                new JComboBox<>(Category.values());

        JComboBox<Status> statusInput =
                new JComboBox<>(Status.values());

        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));

        panel.add(new JLabel("Equipment name:"));
        panel.add(nameInput);

        panel.add(new JLabel("Category:"));
        panel.add(categoryInput);

        panel.add(new JLabel("Status:"));
        panel.add(statusInput);

        int result = JOptionPane.showConfirmDialog(
                frame,
                panel,
                "Add Equipment",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {

            String name = nameInput.getText().trim();

            if (name.isEmpty()) {

                JOptionPane.showMessageDialog(
                        frame,
                        "Name is required."
                );

                return;
            }

            Category category =
                    (Category) categoryInput.getSelectedItem();

            Status status =
                    (Status) statusInput.getSelectedItem();

            Equipment equipment = new GenericEquipment(
                    nextId++,
                    name,
                    category
            );

            equipment.setStatus(status);

            repository.save(equipment);

            refreshTable();

            JOptionPane.showMessageDialog(
                    frame,
                    "Equipment added successfully."
            );
        }
    }

    private void deleteEquipment() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    frame,
                    "Please select an equipment row.",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);

        Equipment equipment =
                tableModel.getEquipmentAt(modelRow);

        repository.delete(equipment.getId());

        refreshTable();

        JOptionPane.showMessageDialog(
                frame,
                "Equipment deleted."
        );
    }

    private void refreshTable() {
        searchEquipment();
    }

    private void searchEquipment() {

        String keyword = searchField.getText().trim().toLowerCase();

        List<Equipment> filtered = repository.findAll()
                .stream()
                .filter(e ->
                        e.getName().toLowerCase()
                                .contains(keyword)
                )
                .sorted(Comparator.comparingInt(Equipment::getId))
                .toList();

        tableModel.setEquipmentList(filtered);
    }
}
