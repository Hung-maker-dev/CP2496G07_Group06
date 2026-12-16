//-------------------------- MAIN ----------------------------//
//  Filename	:	ScheduleChecker.java
//  Purpose		:	UC26.2 Check Schedule Conflicts: faculty, room and time clashes with class sessions and exam sessions.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.util;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import mypack.ebeans.*;
import mypack.sbeans.*;

/** UC26.2 Check Schedule Conflicts: faculty, room and time clashes with class sessions and exam sessions. */
@Stateless
public class ScheduleChecker {
    @EJB private ClassSessionFacade sessions;
    @EJB private ExamSessionFacade exams;

    public List<String> conflicts(Integer excludeSession, Integer excludeClass, LocalDate d, LocalTime s, LocalTime e, Faculty f, Room r) {
        List<String> out = new ArrayList<>();
        for (ClassSession o : sessions.findBy("sessionDate", d)) {
            if (o.getSessionID().equals(excludeSession) || "Cancelled".equals(o.getStatus()) || (excludeClass != null && o.getClazz().getClassID().equals(excludeClass))) continue;
            if (!(o.getStartTime().isBefore(e) && s.isBefore(o.getEndTime()))) continue;
            if (r != null && r.equals(o.getRoom())) out.add("Room " + r.getRoomName() + " Completed is Class " + o.getClazz().getClassCode() + " User Date " + d);
            if (f != null && f.equals(o.getFaculty())) out.add("Instructor " + f.getUser().getFullName() + " Completed teach Class " + o.getClazz().getClassCode() + " Date " + d);
        }
        for (ExamSession x : exams.findBy("sessionDate", d)) {
            if (!(x.getStartTime().isBefore(e) && s.isBefore(x.getEndTime()))) continue;
            if (r != null && r.equals(x.getRoom())) out.add("Room " + r.getRoomName() + " Has Exam Date " + d);
            if (f != null && f.equals(x.getInvigilator())) out.add("Instructor " + f.getUser().getFullName() + " coi Exam Date " + d);
        }
        return out;
    }
    public List<String> classConflicts(Clazz c, Faculty f, Room r) {
        List<String> all = new ArrayList<>();
        for (ClassSession s : sessions.findBy("clazz", c))
            if (!"Cancelled".equals(s.getStatus()) && !s.getSessionDate().isBefore(LocalDate.now())) all.addAll(conflicts(s.getSessionID(), c.getClassID(), s.getSessionDate(), s.getStartTime(), s.getEndTime(), f, r));
        return all.stream().distinct().limit(5).toList();
    }
}
