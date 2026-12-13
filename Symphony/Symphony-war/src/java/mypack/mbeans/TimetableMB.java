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
        if (cls == null || days.isEmpty() || start == null || end == null || room == null) { msg(false, "Vui lòng chọn lớp, các thứ trong tuần, giờ học và phòng"); return null; }
        if (!end.isAfter(start)) { msg(false, "Giờ kết thúc phải sau giờ bắt đầu"); return null; }
        if (!getRooms().contains(room)) { msg(false, "Phòng không hợp lệ hoặc không đủ sức chứa"); return null; }
        List<ClassSession> old = sessions.findBy("clazz", cls);
        if (!fromToday && !old.isEmpty()) { msg(false, "Lớp đã có thời khóa biểu, hãy dùng \"Tạo lại từ ngày mai\""); return null; }
        LocalDate from = fromToday ? (LocalDate.now().plusDays(1).isAfter(cls.getStartDate()) ? LocalDate.now().plusDays(1) : cls.getStartDate()) : cls.getStartDate();
        if (from.isAfter(cls.getEndDate())) { msg(false, "Lớp đã hết thời gian học"); return null; }
        List<LocalDate> dates = new ArrayList<>();
        for (LocalDate d = from; !d.isAfter(cls.getEndDate()); d = d.plusDays(1)) if (days.contains(d.getDayOfWeek().name())) dates.add(d);
        if (dates.isEmpty() || dates.size() > 200) { msg(false, dates.isEmpty() ? "Không có ngày học nào trong khoảng thời gian của lớp" : "Quá nhiều buổi học (tối đa 200)"); return null; }
        Set<String> cf = new LinkedHashSet<>();
        for (LocalDate d : dates) cf.addAll(checker.conflicts(null, cls.getClassID(), d, start, end, cls.getFaculty(), room));
        if (!cf.isEmpty()) { cf.stream().limit(5).forEach(m -> msg(false, m)); return null; }
        int keep = 0;
        for (ClassSession s : old) {
            if (fromToday && s.getSessionDate().isBefore(from)) { keep++; continue; }
            if (!attendance.findBy("session", s).isEmpty()) { keep++; continue; }
            sessions.remove(s);
        }
        int n = keep;
        for (LocalDate d : dates) { ClassSession s = new ClassSession(); s.setClazz(cls); s.setSessionDate(d); s.setStartTime(start); s.setEndTime(end); s.setFaculty(cls.getFaculty()); s.setRoom(room); s.setTopic("Buổi học " + (++n)); sessions.create(s); }
        msg(true, "Đã tạo " + dates.size() + " buổi học"); return null;
    }
    public String create() { return generate(false); }
    public String regenerate() { return generate(true); }
    public String deleteAll() {
        if (cls == null || !cls.getStartDate().isAfter(LocalDate.now())) { msg(false, "Chỉ xóa được thời khóa biểu của lớp chưa bắt đầu"); return null; }
        List<ClassSession> l = sessions.findBy("clazz", cls);
        if (l.stream().anyMatch(s -> !attendance.findBy("session", s).isEmpty())) { msg(false, "Đã có dữ liệu điểm danh, không thể xóa"); return null; }
        l.forEach(sessions::remove); msg(true, "Đã xóa thời khóa biểu của lớp"); return null;
    }
    public String select(ClassSession s) { sel = s; newDate = s.getSessionDate(); newStart = s.getStartTime(); newEnd = s.getEndTime(); return null; }
    public String move() {
        if (sel == null || newDate == null || newStart == null || newEnd == null) { msg(false, "Vui lòng nhập đủ ngày và giờ mới"); return null; }
        if (!newEnd.isAfter(newStart)) { msg(false, "Giờ kết thúc phải sau giờ bắt đầu"); return null; }
        if (newDate.isBefore(LocalDate.now()) || newDate.isBefore(cls.getStartDate()) || newDate.isAfter(cls.getEndDate())) { msg(false, "Ngày mới phải từ hôm nay và nằm trong thời gian của lớp"); return null; }
        ClassSession s = sessions.find(sel.getSessionID());
        if (!attendance.findBy("session", s).isEmpty()) { msg(false, "Buổi học đã điểm danh, không thể dời"); return null; }
        List<String> cf = checker.conflicts(s.getSessionID(), cls.getClassID(), newDate, newStart, newEnd, s.getFaculty(), s.getRoom());
        if (!cf.isEmpty()) { cf.forEach(m -> msg(false, m)); return null; }
        s.setSessionDate(newDate); s.setStartTime(newStart); s.setEndTime(newEnd); sessions.edit(s); sel = null; msg(true, "Đã dời buổi học"); return null;
    }
    public String cancelSession() {
        if (sel == null) return null; ClassSession s = sessions.find(sel.getSessionID());
        if (!attendance.findBy("session", s).isEmpty()) { msg(false, "Buổi học đã điểm danh, không thể hủy"); return null; }
        s.setStatus("Cancelled"); sessions.edit(s); sel = null; msg(true, "Đã hủy buổi học"); return null;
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
