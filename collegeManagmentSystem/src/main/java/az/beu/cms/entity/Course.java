package az.beu.cms.entity;

public class Course {
    private int id;
    private String status;
    private String modificationDate;
    private String updateDate;
    private String courseName;
    private Integer credits;
    private Integer departmentId;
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

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public Integer getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public Integer getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(int departmentId) {
        this.departmentId = departmentId;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    @Override
    public String toString() {
        return "Course{" +
                "id=" + id +
                ", status='" + status + '\'' +
                ", modificationDate='" + modificationDate + '\'' +
                ", updateDate='" + updateDate + '\'' +
                ", courseName='" + courseName + '\'' +
                ", credits=" + credits +
                ", departmentId=" + departmentId +
                ", state='" + state + '\'' +
                '}';
    }
}
