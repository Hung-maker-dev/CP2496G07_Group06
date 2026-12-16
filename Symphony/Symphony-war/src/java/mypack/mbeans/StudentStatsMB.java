//-------------------------- MAIN ----------------------------//
//  Filename	:	StudentStatsMB.java
//  Purpose		:	UC04.7 View Student Statistics (Admin): by branch, status and gender.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import mypack.ebeans.Student;
import mypack.sbeans.StudentFacade;

/** UC04.7 View Student Statistics (Admin): by branch, status and gender. */
@Named("studentStatsMB")
@RequestScoped
public class StudentStatsMB {
    @EJB private StudentFacade facade;
    private List<Student> all;
    private List<Map.Entry<String, Long>> by(Function<Student, String> f) {
        if (all == null) all = facade.findAll();
        return new TreeMap<>(all.stream().collect(Collectors.groupingBy(f, Collectors.counting()))).entrySet().stream().toList();
    }
    public List<Map.Entry<String, Long>> getByBranch() { return by(s -> s.getUser().getBranch() == null ? "(No information)" : s.getUser().getBranch().getBranchName()); }
    public List<Map.Entry<String, Long>> getByStatus() { return by(Student::getStatus); }
    public List<Map.Entry<String, Long>> getByGender() { return by(s -> s.getGender() == null ? "(No information)" : s.getGender()); }
}
