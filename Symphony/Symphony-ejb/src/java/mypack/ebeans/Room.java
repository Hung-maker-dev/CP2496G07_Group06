//-------------------------- MAIN ----------------------------//
//  Filename	:	Room.java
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
@Table(name = "Room")
public class Room implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "RoomID")
    private Integer roomID;

    @NotNull(message = "Vui lòng chọn branch")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "BranchID", nullable = false)
    private Branch branch;

    @NotBlank(message = "RoomName không được để trống")
    @Size(max = 100, message = "RoomName tối đa 100 ký tự")
    @Column(name = "RoomName", nullable = false, length = 100)
    private String roomName;

    @NotBlank(message = "RoomType không được để trống")
    @Size(max = 10, message = "RoomType tối đa 10 ký tự")
    @Pattern(regexp = "^(Classroom|ExamHall|Lab)$", message = "RoomType không hợp lệ")
    @Column(name = "RoomType", nullable = false, length = 10)
    private String roomType;

    @NotNull(message = "Capacity không được để trống")
    @Min(value = 1, message = "Capacity phải từ 1 trở lên")
    @Column(name = "Capacity", nullable = false)
    private Integer capacity;

    @Size(max = 10, message = "Status tối đa 10 ký tự")
    @Pattern(regexp = "^(Active|Inactive)$", message = "Status không hợp lệ")
    @Column(name = "Status", nullable = false, length = 10)
    private String status = "Active";

    public Room() {}

    public Integer getRoomID() { return roomID; }
    public void setRoomID(Integer roomID) { this.roomID = roomID; }
    public Branch getBranch() { return branch; }
    public void setBranch(Branch branch) { this.branch = branch; }
    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override public int hashCode() { return Objects.hash(roomID); }
    @Override public boolean equals(Object o) { if (!(o instanceof Room x)) return false; return Objects.equals(roomID, x.roomID); }
    @Override public String toString() { return "Room[" + roomID + "]"; }
}
