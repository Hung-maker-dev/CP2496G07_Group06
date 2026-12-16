//-------------------------- MAIN ----------------------------//
//  Filename	:	LabSuperviseMB.java
//  Purpose		:	UC29.9 Supervise Lab Sessions (Faculty): QR (student code) check-in and check-out, no-shows.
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
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.*;

/** UC29.9 Supervise Lab Sessions (Faculty): QR (student code) check-in and check-out, no-shows. */
@Named("labSuperviseMB")
@ViewScoped
public class LabSuperviseMB implements Serializable {
    @EJB private LabSlotFacade slots;
    @EJB private LabBookingFacade bookings;
    @EJB private FacultyFacade faculties;
    @EJB private StudentFacade students;
    @Inject private AuthMB auth;
    private LabSlot slot;
    private String code;
    protected void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    private Faculty me() { return faculties.findBy("user", auth.getUser()).stream().findFirst().orElse(null); }
    public List<LabSlot> getMySlots() { Faculty f = me(); return f == null ? List.of() : slots.findBy("supervisor", f).stream().sorted(Comparator.comparing(LabSlot::getSlotDate).thenComparing(LabSlot::getStartTime)).toList(); }
    public String select(LabSlot s) { slot = s; return null; }
    public List<LabBooking> getRows() { return slot == null || !getMySlots().contains(slot) ? List.of() : bookings.findBy("labSlot", slot).stream().filter(b -> !"Cancelled".equals(b.getStatus())).sorted(Comparator.comparing(LabBooking::getSeatNo)).toList(); }
    private LabBooking find() {
        if (slot == null || !getMySlots().contains(slot)) { msg(false, "Please Select Time Slot You guide guide"); return null; }
        if (code == null || !code.trim().matches("^[A-Za-z0-9]{3,20}$")) { msg(false, "Code Student (QR) Invalid"); return null; }
        Student s = students.findBy("studentCode", code.trim().toUpperCase()).stream().findFirst().orElse(null);
        LabBooking b = s == null ? null : bookings.findBy("labSlot", slot).stream().filter(x -> x.getStudent().equals(s) && !"Cancelled".equals(x.getStatus())).findFirst().orElse(null);
        if (b == null) msg(false, "Student Not Has book seat in Time Slot This");
        return b;
    }
    public String checkIn() {
        LabBooking b = find(); if (b == null) return null;
        LocalDateTime st = slot.getSlotDate().atTime(slot.getStartTime()), en = slot.getSlotDate().atTime(slot.getEndTime()), now = LocalDateTime.now();
        if (!"Booked".equals(b.getStatus())) { msg(false, "Student Completed check-in then or is Evaluate information Absent"); return null; }
        if (now.isBefore(st.minusMinutes(15)) || now.isAfter(en)) { msg(false, "Only check-in From 15 minutes Before Time Start To information Time Slot"); return null; }
        b.setStatus("Attended"); b.setCheckInAt(now); bookings.edit(b); code = null; msg(true, "Completed check-in: " + b.getStudent().getUser().getFullName()); return null;
    }
    public String checkOut() {
        LabBooking b = find(); if (b == null) return null;
        if (!"Attended".equals(b.getStatus()) || b.getCheckOutAt() != null) { msg(false, "Student No check-in or Completed check-out"); return null; }
        b.setCheckOutAt(LocalDateTime.now()); bookings.edit(b); code = null; msg(true, "Completed check-out: " + b.getStudent().getUser().getFullName()); return null;
    }
    public String noShows() {
        if (slot == null || !getMySlots().contains(slot)) return null;
        if (slot.getSlotDate().atTime(slot.getEndTime()).isAfter(LocalDateTime.now())) { msg(false, "Only ghi Receive Absent After khi Time Slot End"); return null; }
        int n = 0; for (LabBooking b : bookings.findBy("labSlot", slot)) if ("Booked".equals(b.getStatus())) { b.setStatus("NoShow"); bookings.edit(b); n++; }
        msg(true, "Completed ghi Receive " + n + " Student Absent"); return null;
    }
    public LabSlot getSlot() { return slot; }
    public String getCode() { return code; } public void setCode(String c) { code = c; }
}
