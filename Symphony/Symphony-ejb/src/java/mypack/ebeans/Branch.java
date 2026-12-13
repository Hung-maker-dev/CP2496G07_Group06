//-------------------------- MAIN ----------------------------//
//  Filename	:	Branch.java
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
@Table(name = "Branch")
public class Branch implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "BranchID")
    private Integer branchID;

    @NotBlank(message = "BranchName không được để trống")
    @Size(max = 100, message = "BranchName tối đa 100 ký tự")
    @Column(name = "BranchName", nullable = false, length = 100)
    private String branchName;

    @NotBlank(message = "Address không được để trống")
    @Size(max = 255, message = "Address tối đa 255 ký tự")
    @Column(name = "Address", nullable = false, length = 255)
    private String address;

    @NotBlank(message = "Phone không được để trống")
    @Size(max = 30, message = "Phone tối đa 30 ký tự")
    @Column(name = "Phone", nullable = false, length = 30)
    private String phone;

    @Size(max = 100, message = "Email tối đa 100 ký tự")
    @Email(message = "Email không hợp lệ")
    @Column(name = "Email", nullable = true, length = 100)
    private String email;

    @Size(max = 100, message = "OpeningHours tối đa 100 ký tự")
    @Column(name = "OpeningHours", nullable = true, length = 100)
    private String openingHours;

    @Column(name = "Latitude", nullable = true)
    private BigDecimal latitude;

    @Column(name = "Longitude", nullable = true)
    private BigDecimal longitude;

    @Size(max = 10, message = "Status tối đa 10 ký tự")
    @Pattern(regexp = "^(Active|Inactive)$", message = "Status không hợp lệ")
    @Column(name = "Status", nullable = false, length = 10)
    private String status = "Active";

    public Branch() {}

    public Integer getBranchID() { return branchID; }
    public void setBranchID(Integer branchID) { this.branchID = branchID; }
    public String getBranchName() { return branchName; }
    public void setBranchName(String branchName) { this.branchName = branchName; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getOpeningHours() { return openingHours; }
    public void setOpeningHours(String openingHours) { this.openingHours = openingHours; }
    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override public int hashCode() { return Objects.hash(branchID); }
    @Override public boolean equals(Object o) { if (!(o instanceof Branch x)) return false; return Objects.equals(branchID, x.branchID); }
    @Override public String toString() { return "Branch[" + branchID + "]"; }
}
