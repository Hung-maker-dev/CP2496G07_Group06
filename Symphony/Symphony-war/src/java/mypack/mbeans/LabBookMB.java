//-------------------------- MAIN ----------------------------//
//  Filename	:	LabBookMB.java
//  Purpose		:	UC29.6 View Lab Slots, UC29.7 Purchase Extra Lab Package, UC29.8 Book Lab Session (Student).
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.FileStore;
import mypack.util.*;

/** UC29.6 View Lab Slots, UC29.7 Purchase Extra Lab Package, UC29.8 Book Lab Session (Student). */
@Named("labBookMB")
@ViewScoped
public class LabBookMB implements Serializable {
    @EJB private LabSlotFacade slots;
    @EJB private LabBookingFacade bookings;
    @EJB private PaymentFacade payments;
    @EJB private EnrollmentFacade enrollments;
    @EJB private StudentFacade students;
    @EJB private SystemParameterFacade params;
    @Inject private AuthMB auth;
    private String method = "Cash", ref, bank;
    private transient Part proofFile;
    protected void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    private Student me() { return students.findBy("user", auth.getUser()).stream().findFirst().orElse(null); }
    private static boolean live(LabBooking b) { return "Booked".equals(b.getStatus()) || "Attended".equals(b.getStatus()); }
    private static LocalDateTime start(LabSlot s) { return s.getSlotDate().atTime(s.getStartTime()); }

    public boolean isHasPackage() { Student s = me(); return s != null && payments.findBy("student", s).stream().anyMatch(p -> "LabPackage".equals(p.getFeeType()) && "Confirmed".equals(p.getStatus())); }
    public boolean isPackagePending() { Student s = me(); return s != null && payments.findBy("student", s).stream().anyMatch(p -> "LabPackage".equals(p.getFeeType()) && "Pending".equals(p.getStatus())); }
    /** Fee by time of purchase: registered and still studying = at registration price; all courses completed = after-course price; null = not registered. */
    public BigDecimal getFee() {
        Student s = me(); if (s == null) return null;
        List<Enrollment> es = enrollments.findBy("student", s).stream().filter(e -> !"Cancelled".equals(e.getStatus())).toList();
        if (es.isEmpty()) return null;
        SystemParameter p = params.find(es.stream().allMatch(e -> "Completed".equals(e.getStatus())) ? "LabPackageFeeAfterCourse" : "LabPackageFeeAtRegistration");
        return p == null ? null : new BigDecimal(p.getParamValue().trim());
    }
    public String buy() {
        Student s = me(); BigDecimal fee = getFee();
        if (s == null || fee == null) { msg(false, "Chỉ sinh viên đã đăng ký khóa học mới mua được gói lab"); return null; }
        if (isHasPackage() || isPackagePending()) { msg(false, "Bạn đã có gói lab hoặc đang chờ xác nhận thanh toán"); return null; }
        if (!"Cash".equals(method) && (ref == null || ref.isBlank() || bank == null || bank.isBlank())) { msg(false, "Thanh toán DD/Cheque cần số tham chiếu và ngân hàng"); return null; }
        if (ref != null && !ref.isBlank() && !ref.matches("^[A-Za-z0-9-]{3,50}$")) { msg(false, "Số tham chiếu chỉ gồm chữ, số, dấu gạch ngang (3-50 ký tự)"); return null; }
        Payment p = new Payment(); p.setStudent(s); p.setBranch(enrollments.findBy("student", s).stream().filter(e -> !"Cancelled".equals(e.getStatus())).findFirst().get().getClazz().getBranch());
        p.setFeeType("LabPackage"); p.setAmount(fee); p.setMethod(method); p.setReferenceNo(ref == null || ref.isBlank() ? null : ref); p.setBankName(bank == null || bank.isBlank() ? null : bank);
        String storedProof = null;
        try { storedProof = FileStore.saveProof(proofFile); p.setProofUrl(storedProof); payments.create(p); }
        catch (IOException | RuntimeException ex) { FileStore.delete(storedProof); msg(false, "Không thể gửi chứng từ: " + ex.getMessage()); return null; }
        ref = bank = null; proofFile = null; msg(true, "Đã gửi thanh toán gói lab " + fee + " USD, chờ tư vấn viên xác nhận"); return null;
    }
    public long left(LabSlot x) { return x.getSeats() - bookings.findBy("labSlot", x).stream().filter(LabBookMB::live).count(); }
    public List<LabSlot> getSlots() { return slots.findBy("status", "Open").stream().filter(x -> start(x).isAfter(LocalDateTime.now())).sorted(Comparator.comparing(LabBookMB::start)).toList(); }
    public List<LabBooking> getMine() { Student s = me(); return s == null ? List.of() : bookings.findBy("student", s).stream().sorted(Comparator.comparing(LabBooking::getBookingID).reversed()).toList(); }

    public String book(LabSlot x) {
        Student s = me(); LabSlot l = slots.find(x.getLabSlotID());
        if (s == null || !isHasPackage()) { msg(false, "Bạn cần mua gói lab và được xác nhận thanh toán trước khi đặt chỗ"); return null; }
        if (!"Open".equals(l.getStatus()) || !start(l).isAfter(LocalDateTime.now())) { msg(false, "Khung giờ không còn mở"); return null; }
        if (left(l) <= 0) { msg(false, "Khung giờ đã hết chỗ"); return null; }
        List<LabBooking> mine = bookings.findBy("student", s);
        if (mine.stream().anyMatch(b -> live(b) && b.getLabSlot().getSlotDate().equals(l.getSlotDate()) && b.getLabSlot().getStartTime().isBefore(l.getEndTime()) && l.getStartTime().isBefore(b.getLabSlot().getEndTime()))) { msg(false, "Bạn đã có lịch lab trùng giờ"); return null; }
        LabBooking b = mine.stream().filter(y -> y.getLabSlot().equals(l)).findFirst().orElse(null);
        if (b != null && live(b)) { msg(false, "Bạn đã đặt khung giờ này"); return null; }
        Set<Integer> used = bookings.findBy("labSlot", l).stream().filter(LabBookMB::live).map(LabBooking::getSeatNo).collect(Collectors.toSet());
        int seat = 1; while (used.contains(seat)) seat++;
        if (b == null) { b = new LabBooking(); b.setLabSlot(l); b.setStudent(s); }
        b.setSeatNo(seat); b.setStatus("Booked");
        if (b.getBookingID() == null) bookings.create(b); else bookings.edit(b);
        msg(true, "Đã đặt chỗ số " + seat); return null;
    }
    public String cancel(LabBooking x) {
        LabBooking b = bookings.find(x.getBookingID());
        if (!b.getStudent().equals(me()) || !"Booked".equals(b.getStatus())) { msg(false, "Không thể hủy lịch này"); return null; }
        if (!start(b.getLabSlot()).isAfter(LocalDateTime.now().plusHours(1))) { msg(false, "Chỉ được hủy trước giờ bắt đầu ít nhất 1 giờ"); return null; }
        b.setStatus("Cancelled"); bookings.edit(b); msg(true, "Đã hủy đặt chỗ"); return null;
    }
    public String getMethod() { return method; } public void setMethod(String v) { method = v; }
    public String getRef() { return ref; } public void setRef(String v) { ref = v; }
    public String getBank() { return bank; } public void setBank(String v) { bank = v; }
    public Part getProofFile() { return proofFile; } public void setProofFile(Part v) { proofFile = v; }
    public String getProofAccept() { return FileStore.PROOF_ACCEPT; }
}
