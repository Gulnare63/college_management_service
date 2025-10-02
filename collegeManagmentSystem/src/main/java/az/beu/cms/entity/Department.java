package az.beu.cms.entity;

public class Department {
    private int id;
    private String status;
    private String modificationDate;
    private String updateDate;
    private String departmentName;
    private String state;

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getModificationDate() {
        return modificationDate;
    }

    public void setModificationDate(String modificationDate) {
        this.modificationDate = modificationDate;
    }

    public String getUpdateDate() {
        return updateDate;
    }

    public void setUpdateDate(String updateDate) {
        this.updateDate = updateDate;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    @Override
    public String toString() {
        return "Department{" +
                "id=" + id +
                ", status='" + status + '\'' +
                ", modificationDate='" + modificationDate + '\'' +
                ", updateDate='" + updateDate + '\'' +
                ", departmentName='" + departmentName + '\'' +
                ", state='" + state + '\'' +
                '}';
    }
}
