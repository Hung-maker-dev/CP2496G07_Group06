//-------------------------- MAIN ----------------------------//
//  Filename	:	TimetableMB.java
//  Purpose		:	UC28.1 Create, UC28.2 Update, UC28.3 Delete Timetable and UC28.4 Reschedule Session (Admin).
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
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.*;

/** UC28.1 Create, UC28.2 Update, UC28.3 Delete Timetable and UC28.4 Reschedule Session (Admin). */
@Named("timetableMB")
@ViewScoped
public class TimetableMB implements Serializable {
    @EJB private ClazzFacade classes;
    @EJB private ClassSessionFacade sessions;
    @EJB private AttendanceFacade attendance;
    @EJB private RoomFacade rooms;
    @EJB private ScheduleChecker checker;
    private Clazz cls;
    private List<String> days = new ArrayList<>();
    private LocalTime start, end;
    private Room room;
    private ClassSession sel;
    private LocalDate newDate;
    private LocalTime newStart, newEnd;
    protected void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    public List<Clazz> getClasses() { return classes.findAll().stream().filter(c -> !"Finished".equals(c.getStatus())).sorted(Comparator.comparing(Clazz::getClassCode)).toList(); }
    public List<Room> getRooms() { return cls == null ? List.of() : rooms.findBy("branch", cls.getBranch()).stream().filter(r -> "Active".equals(r.getStatus()) && !"ExamHall".equals(r.getRoomType()) && r.getCapacity() >= cls.getCapacity()).toList(); }
    public List<ClassSession> getList() { return cls == null ? List.of() : sessions.findBy("clazz", cls).stream().sorted(Comparator.comparing(ClassSession::getSessionDate)).toList(); }
    public void classChanged(jakarta.faces.event.ValueChangeEvent e) { cls = (Clazz) e.getNewValue(); room = cls == null ? null : cls.getRoom(); sel = null; }

    private String generate(boolean fromToday) {
        if (cls == null || days.isEmpty() || start == null || end == null) { msg(false, "Please Select Class, All day in week and Time Learning"); return null; }
        if (!end.isAfter(start)) { msg(false, "Time End must After Time Start"); return null; }
        if (room != null && !getRooms().contains(room)) { msg(false, "Room Invalid or Not enough Capacity"); return null; }
        List<ClassSession> old = sessions.findBy("clazz", cls);
        if (!fromToday && !old.isEmpty()) { msg(false, "Class Completed Has Timetable, information User \"Create again From Date mai\""); return null; }
        LocalDate from = fromToday ? (LocalDate.now().plusDays(1).isAfter(cls.getStartDate()) ? LocalDate.now().plusDays(1) : cls.getStartDate()) : cls.getStartDate();
        if (from.isAfter(cls.getEndDate())) { msg(false, "Class Completed information Time Learning"); return null; }
        List<LocalDate> dates = new ArrayList<>();
        for (LocalDate d = from; !d.isAfter(cls.getEndDate()); d = d.plusDays(1)) if (days.contains(d.getDayOfWeek().name())) dates.add(d);
        if (dates.isEmpty() || dates.size() > 200) { msg(false, dates.isEmpty() ? "Not Has Date Learning which in range Time of Class" : "Over Multiple session Learning (Maximum 200)"); return null; }
        Set<LocalDate> preservedDates = new HashSet<>();
        for (ClassSession s : old) {
            if ((fromToday && s.getSessionDate().isBefore(from)) || !attendance.findBy("session", s).isEmpty()) preservedDates.add(s.getSessionDate());
        }
        List<Room> candidates = room == null
                ? getRooms().stream().sorted(Comparator.comparing(Room::getCapacity).thenComparing(Room::getRoomName)).toList()
                : List.of(room);
        Set<String> conflicts = new LinkedHashSet<>();
        Room assigned = null;
        for (Room candidate : candidates) {
            Set<String> candidateConflicts = new LinkedHashSet<>();
            for (LocalDate d : dates) if (!preservedDates.contains(d)) candidateConflicts.addAll(checker.conflicts(null, cls.getClassID(), d, start, end, cls.getFaculty(), candidate));
            if (candidateConflicts.isEmpty()) { assigned = candidate; break; }
            conflicts.addAll(candidateConflicts);
        }
        if (assigned == null) {
            if (conflicts.isEmpty()) msg(false, "Not Found Room information valid for Class This");
            else conflicts.stream().limit(5).forEach(m -> msg(false, m));
            return null;
        }
        room = assigned;
        int keep = 0;
        for (ClassSession s : old) {
            if (preservedDates.contains(s.getSessionDate())) { keep++; continue; }
            sessions.remove(s);
        }
        int n = keep;
        int created = 0;
        for (LocalDate d : dates) {
            if (preservedDates.contains(d)) continue;
            ClassSession s = new ClassSession(); s.setClazz(cls); s.setSessionDate(d); s.setStartTime(start); s.setEndTime(end); s.setFaculty(cls.getFaculty()); s.setRoom(room); s.setTopic("Session Learning " + (++n)); sessions.create(s); created++;
        }
        msg(true, "Completed Create " + created + " session New; hold again " + keep + " session Completed Has Attendance or Completed information ra"); return null;
    }
    public String create() { return generate(false); }
    public String regenerate() { return generate(true); }
    public String deleteAll() {
        if (cls == null || !cls.getStartDate().isAfter(LocalDate.now())) { msg(false, "Only Delete is Timetable of Class Not Started"); return null; }
        List<ClassSession> l = sessions.findBy("clazz", cls);
        if (l.stream().anyMatch(s -> !attendance.findBy("session", s).isEmpty())) { msg(false, "Completed Has Data Attendance, Not can Delete"); return null; }
        l.forEach(sessions::remove); msg(true, "Completed Delete Timetable of Class"); return null;
    }
    public String select(ClassSession s) { sel = s; newDate = s.getSessionDate(); newStart = s.getStartTime(); newEnd = s.getEndTime(); return null; }
    public String move() {
        if (cls == null || sel == null || newDate == null || newStart == null || newEnd == null) { msg(false, "Please Select Class, session Learning and enter enough Date Time New"); return null; }
        if (!newEnd.isAfter(newStart)) { msg(false, "Time End must After Time Start"); return null; }
        if (newDate.isBefore(LocalDate.now()) || newDate.isBefore(cls.getStartDate()) || newDate.isAfter(cls.getEndDate())) { msg(false, "Date New must From information nay and information in Time of Class"); return null; }
        ClassSession s = sessions.find(sel.getSessionID());
        if (s == null || !s.getClazz().equals(cls) || "Cancelled".equals(s.getStatus())) { msg(false, "Session Learning Not information Class Currently Select or Completed is Cancel"); return null; }
        if (!attendance.findBy("session", s).isEmpty()) { msg(false, "Session Learning Completed Attendance, Not can move"); return null; }
        List<String> cf = checker.conflicts(s.getSessionID(), cls.getClassID(), newDate, newStart, newEnd, s.getFaculty(), s.getRoom());
        if (!cf.isEmpty()) { cf.forEach(m -> msg(false, m)); return null; }
        s.setSessionDate(newDate); s.setStartTime(newStart); s.setEndTime(newEnd); sessions.edit(s); sel = null; msg(true, "Completed move session Learning"); return null;
    }
    public String cancelSession() {
        if (cls == null || sel == null) { msg(false, "Please Select Class and session Learning need Cancel"); return null; } ClassSession s = sessions.find(sel.getSessionID());
        if (s == null || !s.getClazz().equals(cls) || "Cancelled".equals(s.getStatus())) { msg(false, "Session Learning Not information Class Currently Select or Completed is Cancel"); return null; }
        if (!attendance.findBy("session", s).isEmpty()) { msg(false, "Session Learning Completed Attendance, Not can Cancel"); return null; }
        s.setStatus("Cancelled"); sessions.edit(s); sel = null; msg(true, "Completed Cancel session Learning"); return null;
    }
    public Clazz getCls() { return cls; } public void setCls(Clazz c) { cls = c; }
    public List<String> getDays() { return days; } public void setDays(List<String> d) { days = d; }
    public LocalTime getStart() { return start; } public void setStart(LocalTime t) { start = t; }
    public LocalTime getEnd() { return end; } public void setEnd(LocalTime t) { end = t; }
    public Room getRoom() { return room; } public void setRoom(Room r) { room = r; }
    public ClassSession getSel() { return sel; }
    public LocalDate getNewDate() { return newDate; } public void setNewDate(LocalDate d) { newDate = d; }
    public LocalTime getNewStart() { return newStart; } public void setNewStart(LocalTime t) { newStart = t; }
    public LocalTime getNewEnd() { return newEnd; } public void setNewEnd(LocalTime t) { newEnd = t; }
}
