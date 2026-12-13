//-------------------------- MAIN ----------------------------//
//  Filename	:	CalendarServlet.java
//  Purpose		:	UC28.5 export of the timetable and calendar to iCal. The logged-in user only gets own events.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.servlet;

import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import mypack.ebeans.AppUser;
import mypack.sbeans.AppUserFacade;
import mypack.util.CalendarService;

/** UC28.5 export of the timetable and calendar to iCal. The logged-in user only gets own events. */
@WebServlet("/calendar.ics")
public class CalendarServlet extends HttpServlet {
    @EJB private CalendarService service;
    @EJB private AppUserFacade users;
    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
    private static String esc(String s) { return s.replace("\\", "\\\\").replace(";", "\\;").replace(",", "\\,").replace("\n", " "); }

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        HttpSession s = req.getSession(false); Object uid = s == null ? null : s.getAttribute("loginUserId");
        AppUser u = uid == null ? null : users.find(uid);
        if (u == null) { res.sendError(401); return; }
        LocalDate from, to;
        try { from = req.getParameter("from") == null ? LocalDate.now() : LocalDate.parse(req.getParameter("from")); to = req.getParameter("to") == null ? from.plusDays(120) : LocalDate.parse(req.getParameter("to")); }
        catch (RuntimeException e) { res.sendError(400); return; }
        if (to.isBefore(from) || from.plusDays(400).isBefore(to)) { res.sendError(400); return; }
        res.setContentType("text/calendar;charset=UTF-8"); res.setHeader("Content-Disposition", "attachment; filename=symphony-calendar.ics");
        PrintWriter w = res.getWriter(); int i = 0;
        w.print("BEGIN:VCALENDAR\r\nVERSION:2.0\r\nPRODID:-//Symphony IT Courses//VI\r\n");
        for (Object[] e : service.events(u, from, to))
            w.print("BEGIN:VEVENT\r\nUID:sym-" + u.getUserID() + "-" + (i++) + "@symphony\r\nDTSTART:" + ((LocalDateTime) e[0]).format(F) + "\r\nDTEND:" + ((LocalDateTime) e[1]).format(F) + "\r\nSUMMARY:" + esc((String) e[2]) + "\r\nLOCATION:" + esc((String) e[3]) + "\r\nEND:VEVENT\r\n");
        w.print("END:VCALENDAR\r\n");
    }
}
