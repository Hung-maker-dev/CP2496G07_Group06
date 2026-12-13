//-------------------------- MAIN ----------------------------//
//  Filename	:	RevenueMB.java
//  Purpose		:	UC30.8 View Revenue Statistics (Advisor, Admin): by day / month / year, fee type and branch.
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

/** UC30.8 View Revenue Statistics (Advisor, Admin): by day / month / year, fee type and branch. */
@Named("revenueMB")
@ViewScoped
public class RevenueMB implements Serializable {
    @EJB private PaymentFacade payments;
    @EJB private BranchFacade branches;
    private LocalDate from = LocalDate.now().withDayOfMonth(1), to = LocalDate.now();
    private String group = "month", feeType;
    private Branch branch;
    private List<Object[]> rows = new ArrayList<>();
    private BigDecimal total = BigDecimal.ZERO;
    private void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    @jakarta.annotation.PostConstruct public void init() { run(); }
    public String run() {
        if (from == null || to == null || from.isAfter(to)) { msg(false, "Khoảng ngày không hợp lệ"); return null; }
        int len = "year".equals(group) ? 4 : "month".equals(group) ? 7 : 10;
        Map<String, BigDecimal> sums = new TreeMap<>(); Map<String, Long> counts = new HashMap<>();
        for (Payment p : payments.findBy("status", "Confirmed")) {
            LocalDate d = p.getConfirmedAt() == null ? null : p.getConfirmedAt().toLocalDate();
            if (d == null || d.isBefore(from) || d.isAfter(to)) continue;
            if (feeType != null && !feeType.isEmpty() && !feeType.equals(p.getFeeType())) continue;
            if (branch != null && !branch.equals(p.getBranch())) continue;
            String k = d.toString().substring(0, len) + "|" + p.getFeeType() + "|" + p.getBranch().getBranchName();
            sums.merge(k, p.getAmount(), BigDecimal::add); counts.merge(k, 1L, Long::sum);
        }
        rows = sums.entrySet().stream().map(e -> { String[] a = e.getKey().split("\\|"); return new Object[]{a[0], a[1], a[2], e.getValue(), counts.get(e.getKey())}; }).collect(Collectors.toList());
        total = sums.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add); return null;
    }
    public List<Branch> getBranches() { return branches.findAll(); }
    public List<Object[]> getRows() { return rows; } public BigDecimal getTotal() { return total; }
    public LocalDate getFrom() { return from; } public void setFrom(LocalDate v) { from = v; }
    public LocalDate getTo() { return to; } public void setTo(LocalDate v) { to = v; }
    public String getGroup() { return group; } public void setGroup(String v) { group = v; }
    public String getFeeType() { return feeType; } public void setFeeType(String v) { feeType = v; }
    public Branch getBranch() { return branch; } public void setBranch(Branch v) { branch = v; }
}
