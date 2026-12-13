//-------------------------- MAIN ----------------------------//
//  Filename	:	Clazz.java
//  Purpose		:	Entity ánh xạ bảng cơ sở dữ liệu
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.ebeans;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.*;
import java.util.Objects;

@Entity
@Table(name = "Class")
public class Clazz implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ClassID")
    private Integer classID;

    @NotBlank(message = "ClassCode không được để trống")
    @Size(max = 20, message = "ClassCode tối đa 20 ký tự")
    @Column(name = "ClassCode", nullable = false, length = 20)
    private String classCode;

    @NotNull(message = "Vui lòng chọn subject")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "SubjectID", nullable = false)
    private Subject subject;

    @NotBlank(message = "Level không được để trống")
    @Size(max = 10, message = "Level tối đa 10 ký tự")
    @Pattern(regexp = "^(Basic|Advanced)$", message = "Level không hợp lệ")
    @Column(name = "Level", nullable = false, length = 10)
    private String level;

    @NotNull(message = "Vui lòng chọn branch")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "BranchID", nullable = false)
    private Branch branch;

    @NotNull(message = "StartDate không được để trống")
    @Column(name = "StartDate", nullable = false)
    private LocalDate startDate;

    @NotNull(message = "EndDate không được để trống")
    @Column(name = "EndDate", nullable = false)
    private LocalDate endDate;

    @NotNull(message = "Capacity không được để trống")
    @Min(value = 1, message = "Capacity phải từ 1 trở lên")
    @Column(name = "Capacity", nullable = false)
    private Integer capacity;

    @Size(max = 10, message = "Status tối đa 10 ký tự")
    @Pattern(regexp = "^(Draft|Open|Closed|InProgress|Finished)$", message = "Status không hợp lệ")
    @Column(name = "Status", nullable = false, length = 10)
    private String status = "Draft";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "FacultyID", nullable = true)
    private Faculty faculty;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "RoomID", nullable = true)
    private Room room;

    @Column(name = "CreatedAt", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public Clazz() {}

    public Integer getClassID() { return classID; }
    public void setClassID(Integer classID) { this.classID = classID; }
    public String getClassCode() { return classCode; }
    public void setClassCode(String classCode) { this.classCode = classCode; }
    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }
    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }
    public Branch getBranch() { return branch; }
    public void setBranch(Branch branch) { this.branch = branch; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Faculty getFaculty() { return faculty; }
    public void setFaculty(Faculty faculty) { this.faculty = faculty; }
    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override public int hashCode() { return Objects.hash(classID); }
    @Override public boolean equals(Object o) { if (!(o instanceof Clazz x)) return false; return Objects.equals(classID, x.classID); }
    @Override public String toString() { return "Clazz[" + classID + "]"; }
}
