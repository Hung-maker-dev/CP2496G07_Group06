//-------------------------- MAIN ----------------------------//
//  Filename	:	LabStatsMB.java
//  Purpose		:	UC29.15 View Lab Utilization Statistics (Faculty, Admin). Row: lab, slots, seats offered, booked, attended, no-show, utilization.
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

/** UC29.15 View Lab Utilization Statistics (Faculty, Admin). Row: lab, slots, seats offered, booked, attended, no-show, utilization. */
@Named("labStatsMB")
@ViewScoped
public class LabStatsMB implements Serializable {
    @EJB private LabSlotFacade slots;
    @EJB private LabBookingFacade bookings;
    private LocalDate from = LocalDate.now().minusDays(30), to = LocalDate.now().plusDays(30);
    protected void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }
    public List<Object[]> getRows() {
        if (from == null || to == null || to.isBefore(from)) return List.of();
        Map<String, List<LabSlot>> g = slots.findAll().stream().filter(s -> !s.getSlotDate().isBefore(from) && !s.getSlotDate().isAfter(to)).collect(Collectors.groupingBy(s -> s.getRoom().getBranch().getBranchName() + " - " + s.getRoom().getRoomName(), TreeMap::new, Collectors.toList()));
        List<LabBooking> all = bookings.findAll(); List<Object[]> out = new ArrayList<>();
        g.forEach((k, l) -> {
            List<LabBooking> b = all.stream().filter(x -> l.contains(x.getLabSlot())).toList(); long offered = l.stream().mapToLong(LabSlot::getSeats).sum();
            long booked = b.stream().filter(x -> !"Cancelled".equals(x.getStatus())).count(), att = b.stream().filter(x -> "Attended".equals(x.getStatus())).count(), ns = b.stream().filter(x -> "NoShow".equals(x.getStatus())).count();
            out.add(new Object[]{k, l.size(), offered, booked, att, ns, offered == 0 ? "-" : String.format("%.1f%%", 100.0 * booked / offered)});
        });
        return out;
    }
    public String show() { if (from == null || to == null || to.isBefore(from)) msg(false, "Khoảng ngày không hợp lệ"); return null; }
    public LocalDate getFrom() { return from; } public void setFrom(LocalDate d) { from = d; }
    public LocalDate getTo() { return to; } public void setTo(LocalDate d) { to = d; }
}
