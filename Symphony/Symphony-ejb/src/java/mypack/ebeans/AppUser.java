//-------------------------- MAIN ----------------------------//
//  Filename	:	AppUser.java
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
@Table(name = "AppUser")
public class AppUser implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "UserID")
    private Integer userID;

    @NotBlank(message = "Email không được để trống")
    @Size(max = 100, message = "Email tối đa 100 ký tự")
    @Email(message = "Email không hợp lệ")
    @Column(name = "Email", nullable = false, length = 100)
    private String email;

    @NotBlank(message = "PasswordHash không được để trống")
    @Size(max = 255, message = "PasswordHash tối đa 255 ký tự")
    @Column(name = "PasswordHash", nullable = false, length = 255)
    private String passwordHash;

    @NotBlank(message = "FullName không được để trống")
    @Size(max = 100, message = "FullName tối đa 100 ký tự")
    @Column(name = "FullName", nullable = false, length = 100)
    private String fullName;

    @Size(max = 20, message = "Phone tối đa 20 ký tự")
    @Pattern(regexp = "^[0-9]{9,11}$", message = "Số điện thoại phải gồm 9-11 chữ số")
    @Column(name = "Phone", nullable = true, length = 20)
    private String phone;

    @NotBlank(message = "Role không được để trống")
    @Size(max = 10, message = "Role tối đa 10 ký tự")
    @Pattern(regexp = "^(Student|Faculty|Advisor|Admin)$", message = "Role không hợp lệ")
    @Column(name = "Role", nullable = false, length = 10)
    private String role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "BranchID", nullable = true)
    private Branch branch;

    @Size(max = 255, message = "PhotoUrl tối đa 255 ký tự")
    @Column(name = "PhotoUrl", nullable = true, length = 255)
    private String photoUrl;

    @Size(max = 10, message = "Status tối đa 10 ký tự")
    @Pattern(regexp = "^(Active|Locked)$", message = "Status không hợp lệ")
    @Column(name = "Status", nullable = false, length = 10)
    private String status = "Active";

    @Column(name = "IsEmailVerified", nullable = false)
    private Boolean isEmailVerified = false;

    @Size(max = 10, message = "VerifyCode tối đa 10 ký tự")
    @Column(name = "VerifyCode", nullable = true, length = 10)
    private String verifyCode;

    @Size(max = 100, message = "ResetToken tối đa 100 ký tự")
    @Column(name = "ResetToken", nullable = true, length = 100)
    private String resetToken;

    @Column(name = "ResetTokenExpiry", nullable = true)
    private LocalDateTime resetTokenExpiry;

    @Column(name = "CreatedAt", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public AppUser() {}

    public Integer getUserID() { return userID; }
    public void setUserID(Integer userID) { this.userID = userID; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public Branch getBranch() { return branch; }
    public void setBranch(Branch branch) { this.branch = branch; }
    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Boolean getIsEmailVerified() { return isEmailVerified; }
    public void setIsEmailVerified(Boolean isEmailVerified) { this.isEmailVerified = isEmailVerified; }
    public String getVerifyCode() { return verifyCode; }
    public void setVerifyCode(String verifyCode) { this.verifyCode = verifyCode; }
    public String getResetToken() { return resetToken; }
    public void setResetToken(String resetToken) { this.resetToken = resetToken; }
    public LocalDateTime getResetTokenExpiry() { return resetTokenExpiry; }
    public void setResetTokenExpiry(LocalDateTime resetTokenExpiry) { this.resetTokenExpiry = resetTokenExpiry; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override public int hashCode() { return Objects.hash(userID); }
    @Override public boolean equals(Object o) { if (!(o instanceof AppUser x)) return false; return Objects.equals(userID, x.userID); }
    @Override public String toString() { return "AppUser[" + userID + "]"; }
}
