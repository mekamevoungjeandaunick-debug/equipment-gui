package com.university.equipment.gui.swing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.university.equipment.model.Category;
import com.university.equipment.model.Equipment;
import com.university.equipment.model.GenericEquipment;
import com.university.equipment.model.Status;

class EquipmentTableModelTest {

    private EquipmentTableModel modelWithOneItem() {
        Equipment e = new GenericEquipment(1, "Printer", Category.PRINTER);
        e.setStatus(Status.BROKEN);
        return new EquipmentTableModel(List.of(e));
    }

    @Test
    void reportsRowsAndColumns() {
        EquipmentTableModel model = modelWithOneItem();
        assertEquals(1, model.getRowCount());
        assertEquals(4, model.getColumnCount());
        assertEquals("Status", model.getColumnName(3));
    }

    @Test
    void returnsCellValues() {
        EquipmentTableModel model = modelWithOneItem();
        assertEquals(1, model.getValueAt(0, 0));
        assertEquals("Printer", model.getValueAt(0, 1));
        assertEquals(Category.PRINTER, model.getValueAt(0, 2));
        assertEquals(Status.BROKEN, model.getValueAt(0, 3));
    }

    @Test
    void setEquipmentListReplacesRows() {
        EquipmentTableModel model = modelWithOneItem();
        model.setEquipmentList(List.of());
        assertEquals(0, model.getRowCount());
    }
}
