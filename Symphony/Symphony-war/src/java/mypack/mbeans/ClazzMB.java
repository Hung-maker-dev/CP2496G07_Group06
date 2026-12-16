//-------------------------- MAIN ----------------------------//
//  Filename	:	ClazzMB.java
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

@Named("classMB")
@ViewScoped
public class ClazzMB extends CrudBase<Clazz> {
    @EJB private ClazzFacade facade;
    @EJB private SubjectFacade subjectFacade;
    @EJB private BranchFacade branchFacade;
    @EJB private FacultyFacade facultyFacade;
    @EJB private RoomFacade roomFacade;

    @Override protected AbstractFacade<Clazz> facade() { return facade; }
    @Override protected Clazz create() { return new Clazz(); }
    @Override protected Object idOf(Clazz t) { return t.getClassID(); }
    @Override protected String idField() { return "classID"; }
    @Override protected String[] searchFields() { return new String[]{"classCode","subject.subjectName"}; }
    @Override protected String[] uniqueField() { return new String[]{"classCode", "Code Class"}; }
    @Override protected Object uniqueValue(Clazz t) { return t.getClassCode(); }
    @Override public List<?> options(String key) {
        if ("subject".equals(key)) return subjectFacade.findAll();
        if ("branch".equals(key)) return branchFacade.findAll();
        if ("faculty".equals(key)) return facultyFacade.findAll();
        if ("room".equals(key)) return roomFacade.findAll();
        return List.of();
    }

    @EJB private mypack.util.ScheduleChecker scheduleChecker;
    @EJB private ExamClassFacade examClassFacade;
    @EJB private ExamFacade examFacade;
    @EJB private FacultySubjectFacade facultySubjectFacade;
    private static final List<String> FLOW = List.of("Draft", "Open", "Closed", "InProgress", "Finished");
    @Override protected void beforeSave(Clazz c) {
        if (!c.getEndDate().isAfter(c.getStartDate())) throw new IllegalArgumentException("Date End must After Date Start");
        Integer id = c.getClassID();
        if (id == null) {
            if (c.getStartDate().isBefore(java.time.LocalDate.now())) throw new IllegalArgumentException("Date Start Not is in Over past");
            if ("Archived".equals(c.getSubject().getStatus())) throw new IllegalArgumentException("Course Completed Save archive, Not can Create Class New");
        } else {
            Clazz old = facade.find(id);
            if (FLOW.indexOf(c.getStatus()) < FLOW.indexOf(old.getStatus())) throw new IllegalArgumentException("Not can Back Status " + c.getStatus());
            if ("Finished".equals(old.getStatus())) throw new IllegalArgumentException("Class Completed End, Not can edit Edit");
        }
        if (c.getFaculty() != null && facultySubjectFacade.find(new FacultySubject.Pk(c.getFaculty().getFacultyID(), c.getSubject().getSubjectID())) == null)
            throw new IllegalArgumentException("Instructor This No is Assignment teach Course This");
        if (c.getRoom() != null && c.getRoom().getCapacity() < c.getCapacity()) throw new IllegalArgumentException("Capacity of Class exceeds Over Capacity of Classroom");
        if (id != null) { java.util.List<String> cf = scheduleChecker.classConflicts(c, c.getFaculty(), c.getRoom()); if (!cf.isEmpty()) throw new IllegalArgumentException("Duplicate Schedule: " + String.join("; ", cf)); }
        if ("Open".equals(c.getStatus()) && (id == null || examClassFacade.findBy("classID", id).stream().noneMatch(e -> "Entrance".equals(examFacade.find(e.getExamID()).getExamType().getTypeName()))))
            throw new IllegalArgumentException("Class only is Open for Registration khi Completed assign with One Exam start ando");
    }
}
