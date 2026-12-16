//-------------------------- MAIN ----------------------------//
//  Filename	:	InquiryStatsMB.java
//  Purpose		:	UC09.10 View Inquiry Statistics (Advisor, Admin).
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import java.util.*;
import java.util.stream.Collectors;
import mypack.ebeans.Inquiry;
import mypack.sbeans.InquiryFacade;

/** UC09.10 View Inquiry Statistics (Advisor, Admin). */
@Named("inquiryStatsMB")
@RequestScoped
public class InquiryStatsMB {
    @EJB private InquiryFacade facade;
    private List<Inquiry> all;
    private List<Inquiry> all() { if (all == null) all = facade.findAll(); return all; }

    public List<Map.Entry<String, Long>> getByStatus() { return new TreeMap<>(all().stream().collect(Collectors.groupingBy(Inquiry::getStatus, Collectors.counting()))).entrySet().stream().toList(); }
    public List<Map.Entry<String, Long>> getByBranch() {
        return new TreeMap<>(all().stream().collect(Collectors.groupingBy(i -> i.getBranch() == null ? "(Not Select)" : i.getBranch().getBranchName(), Collectors.counting()))).entrySet().stream().toList();
    }
    public List<Map.Entry<String, Long>> getByMonth() {
        return new TreeMap<>(all().stream().collect(Collectors.groupingBy(i -> i.getCreatedAt() == null ? "?" : i.getCreatedAt().toString().substring(0, 7), Collectors.counting()))).entrySet().stream().toList();
    }
    public int getTotal() { return all().size(); }
    public String getRate() {
        long c = all().stream().filter(i -> "Converted".equals(i.getStatus())).count();
        return getTotal() == 0 ? "0" : String.format("%.1f", 100.0 * c / getTotal());
    }
}
