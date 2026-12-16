//-------------------------- MAIN ----------------------------//
//  Filename	:	CounselingAppointmentMB.java
//  Purpose		:	Managed bean liên kết with giao diện
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.List;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.PasswordUtil;

@Named("slotMB")
@ViewScoped
public class CounselingAppointmentMB extends CrudBase<CounselingAppointment> {
    @EJB private CounselingAppointmentFacade facade;
    @EJB private BranchFacade branchFacade;
    @EJB private AppUserFacade advisorFacade;

    @Override protected AbstractFacade<CounselingAppointment> facade() { return facade; }
    @Override protected CounselingAppointment create() { return new CounselingAppointment(); }
    @Override protected Object idOf(CounselingAppointment t) { return t.getAppointmentID(); }
    @Override protected String idField() { return "appointmentID"; }
    @Override protected String[] searchFields() { return new String[]{"status","counselingNote"}; }

    @Override public List<?> options(String key) {
        if ("branch".equals(key)) return branchFacade.findAll();
        if ("advisor".equals(key)) return advisorFacade.findBy("role", "Advisor");
        return List.of();
    }

    @Override protected void beforeSave(CounselingAppointment a) {
        if (!a.getEndTime().isAfter(a.getStartTime())) throw new IllegalArgumentException("Time End must After Time Start");
        if (a.getAppointmentID() == null && a.getStartTime().isBefore(java.time.LocalDateTime.now())) throw new IllegalArgumentException("Not can Create Time Slot in Over past");
    }
    @Override public String delete(CounselingAppointment a) {
        if ("Booked".equals(a.getStatus())) { msg(false, "Not can Delete Schedule Completed Has Student book"); return null; }
        return super.delete(a);
    }
}
