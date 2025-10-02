package az.beu.cms.entity;

public class Classes {
    private int id;
    private String status;
    private String modificationDate;
    private String updateDate;
    private Integer courseId;
    private Integer professorId;
    private String scheduleTime;
    private String state;
    private String roomId;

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

    public Integer getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public Integer getProfessorId() {
        return professorId;
    }

    public void setProfessorId(int professorId) {
        this.professorId = professorId;
    }

    public String getScheduleTime() {
        return scheduleTime;
    }

    public void setScheduleTime(String scheduleTime) {
        this.scheduleTime = scheduleTime;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    @Override
    public String toString() {
        return "Class{" +
                "id=" + id +
                ", status='" + status + '\'' +
                ", modificationDate='" + modificationDate + '\'' +
                ", updateDate='" + updateDate + '\'' +
                ", courseId=" + courseId +
                ", professorId=" + professorId +
                ", scheduleTime='" + scheduleTime + '\'' +
                ", state='" + state + '\'' +
                ", roomId='" + roomId + '\'' +
                '}';
    }
}
