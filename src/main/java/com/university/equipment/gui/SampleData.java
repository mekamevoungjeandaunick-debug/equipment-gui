package com.university.equipment.gui;

import com.university.equipment.model.Equipment;
import com.university.equipment.model.Laptop;
import com.university.equipment.model.Projector;
import com.university.equipment.model.Status;
import com.university.equipment.repository.EquipmentRepository;

/**
 * Sample equipment loaded when a GUI starts, so that the table is not empty.
 * Both the Swing and the JavaFX applications use the same data.
 */
public final class SampleData {

    private SampleData() {
    }

    public static void populate(EquipmentRepository repository) {
        repository.save(new Laptop(1001, "Dell Latitude", 16));

        Equipment projector = new Projector(1002, "Epson Projector", 4000);
        projector.setStatus(Status.LOANED);
        repository.save(projector);
    }

    public static int nextFreeId(EquipmentRepository repository) {
        return repository.findAll()
                .stream()
                .mapToInt(Equipment::getId)
                .max()
                .orElse(1000) + 1;
    }
}
