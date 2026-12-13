//-------------------------- MAIN ----------------------------//
//  Filename	:	ClassPublicMB.java
//  Purpose		:	UC12.1 Browse Open Classes (no login).
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import mypack.ebeans.*;
import mypack.sbeans.*;

/** UC12.1 Browse Open Classes (no login). */
@Named("classPublicMB")
@ViewScoped
public class ClassPublicMB implements Serializable {
    @EJB private ClazzFacade classes;
    @EJB private SubjectLevelFacade levels;
    @EJB private BranchFacade branches;
    private String keyword, level;
    private Branch branch;
    private LocalDate startFrom;

    public List<Clazz> getClasses() {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        return classes.findBy("status", "Open").stream()
                .filter(c -> k.isEmpty() || c.getSubject().getSubjectName().toLowerCase().contains(k))
                .filter(c -> level == null || level.isEmpty() || level.equals(c.getLevel()))
                .filter(c -> branch == null || branch.equals(c.getBranch()))
                .filter(c -> startFrom == null || !c.getStartDate().isBefore(startFrom))
                .sorted(Comparator.comparing(Clazz::getStartDate)).toList();
    }
    public SubjectLevel fee(Clazz c) { return levels.findBy("subject", c.getSubject()).stream().filter(l -> l.getLevel().equals(c.getLevel())).findFirst().orElse(null); }
    public List<Branch> getBranches() { return branches.findBy("status", "Active"); }
    public String search() { return null; }
    public String getKeyword() { return keyword; } public void setKeyword(String v) { keyword = v; }
    public String getLevel() { return level; } public void setLevel(String v) { level = v; }
    public Branch getBranch() { return branch; } public void setBranch(Branch v) { branch = v; }
    public LocalDate getStartFrom() { return startFrom; } public void setStartFrom(LocalDate v) { startFrom = v; }
}
