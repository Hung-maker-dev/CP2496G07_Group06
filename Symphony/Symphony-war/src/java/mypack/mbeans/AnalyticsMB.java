//-------------------------- MAIN ----------------------------//
//  Filename	:	AnalyticsMB.java
//  Purpose		:	UC31.1-31.3 analytics dashboard and reports (Admin); UC31.4 export is the CSV link.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.faces.model.SelectItem;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;
import mypack.util.AnalyticsService;
import mypack.sbeans.*;
import java.math.BigDecimal;

/** UC31.1-31.3 analytics dashboard and reports (Admin); UC31.4 export is the CSV link. */
@Named("analyticsMB")
@ViewScoped
public class AnalyticsMB implements Serializable {
    @EJB private AnalyticsService service;
    @EJB private EnrollmentFacade enrollments;
    @EJB private ExamResultFacade examResults;
    @EJB private PaymentFacade payments;
    @EJB private LabBookingFacade labBookings;
    @EJB private LabSlotFacade labSlots;
    private String type = "funnel";
    public List<SelectItem> getTypes() {
        return List.of(new SelectItem("funnel", "Funnel Admissions: Advising → Exam → Enrollment → Certificate"), new SelectItem("revenue", "Doanh thu By Month"), new SelectItem("classes", "Level common information of Class"),
                new SelectItem("rooms", "Use information Classroom"), new SelectItem("labs", "Use information lab"), new SelectItem("faculty", "Information quantity teach teach of Instructor"));
    }
    public List<String[]> getRows() { return service.report(type); }
    public long getEnrolledCount() { return enrollments.findAll().stream().filter(e -> "Enrolled".equals(e.getStatus()) || "Completed".equals(e.getStatus())).count(); }
    public long getApplicationCount() { return enrollments.findAll().stream().filter(e -> !"Cancelled".equals(e.getStatus())).count(); }
    public long getPassedCount() { return examResults.findAll().stream().filter(r -> Boolean.TRUE.equals(r.getIsPassed())).count(); }
    public long getResultCount() { return examResults.count(); }
    public String getPassRate() { long c = getPassedCount(), t = getResultCount(); return t == 0 ? "0.0%" : String.format(java.util.Locale.US, "%.1f%%", 100.0 * c / t); }
    public BigDecimal getConfirmedRevenue() { return payments.findBy("status", "Confirmed").stream().map(p -> p.getAmount()).filter(java.util.Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add); }
    public long getLabSeats() { return labSlots.findAll().stream().mapToLong(s -> s.getSeats()).sum(); }
    public long getLabBookings() { return labBookings.findAll().stream().filter(b -> !"Cancelled".equals(b.getStatus())).count(); }
    public String show() { return null; }
    public String getType() { return type; } public void setType(String t) { type = t; }
}
