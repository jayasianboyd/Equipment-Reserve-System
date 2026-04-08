package system.models;

import system.models.enums.EquipmentCondition;
import system.models.enums.EquipmentStatus;

public class Equipment {
    private String equipmentID;
    private String name;
    private String type;
    private EquipmentCondition condition;
    private EquipmentStatus status;

    public Equipment(String equipmentID, String name, String type, EquipmentCondition condition,
            EquipmentStatus status) {
        this.equipmentID = equipmentID;
        this.name = name;
        this.type = type;
        this.condition = condition;
        this.status = status;
    }

    public String getEquipmentID() {
        return equipmentID;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public EquipmentCondition getCondition() {
        return condition;
    }

    public EquipmentStatus getStatus() {
        return status;
    }

    public void setStatus(EquipmentStatus status) {
        this.status = status;
    }

    public void setCondition(EquipmentCondition condition) {
        this.condition = condition;
    }
}
