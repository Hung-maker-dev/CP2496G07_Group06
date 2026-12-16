//-------------------------- MAIN ----------------------------//
//  Filename	:	AuthFilter.java
//  Purpose		:	Server-side access control for every protected URL: 1) no valid session -> redirect to login (with the wanted page in ?next=); a link copied to another browser has no session; 2) the account is re-checked in the database on each request (locked / deleted / role changed -> session ended); 3) area by role: /admin Admin, /advisor Advisor, /faculty Faculty, /student Student, /staff Admin+Advisor, /profile.xhtml any role; 4) the permission matrix (UC03.7): a non-admin role whose "view" right is cleared for the function is refused (403); 5) protected pages are sent with no-store so the Back button after logout shows noExamng.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.filter;

import jakarta.ejb.EJB;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import mypack.ebeans.AppUser;
import mypack.ebeans.RolePermission;
import mypack.sbeans.AppUserFacade;
import mypack.sbeans.RolePermissionFacade;

/**
 * Server-side access control for every protected URL:
 * 1) no valid session -> redirect to login (with the wanted page in ?next=); a link copied to another browser has no session;
 * 2) the account is re-checked in the database on each request (locked / deleted / role changed -> session ended);
 * 3) area by role: /admin Admin, /advisor Advisor, /faculty Faculty, /student Student, /staff Admin+Advisor, /profile.xhtml any role;
 * 4) the permission matrix (UC03.7): a non-admin role whose "view" right is cleared for the function is refused (403);
 * 5) protected pages are sent with no-store so the Back button after logout shows noExamng.
 */
@WebFilter(urlPatterns = {"/admin/*", "/advisor/*", "/faculty/*", "/student/*", "/staff/*", "/profile.xhtml", "/calendar.xhtml", "/dashboard.xhtml"})
public class AuthFilter implements Filter {
    @EJB private AppUserFacade users;
    @EJB private RolePermissionFacade perms;

    private static final Map<String, String> FUNCTION = Map.ofEntries(
            Map.entry("admin/content", "UC05"),
            Map.entry("admin/branches", "UC08"),
            Map.entry("admin/subjects", "UC11"),
            Map.entry("admin/levels", "UC11"),
            Map.entry("admin/backup", "UC10"),
            Map.entry("faculty/exam-monitor", "UC22"),
            Map.entry("advisor/exam-monitor", "UC22"),
            Map.entry("faculty/exam-review", "UC22"),
            Map.entry("staff/exam-day", "UC20"),
            Map.entry("faculty/invigilation", "UC20"),
            Map.entry("faculty/paper-edit", "UC19"),
            Map.entry("admin/paper-edit", "UC19"),
            Map.entry("student/exam-paper", "UC19"),
            Map.entry("faculty/question-stats", "UC24"),
            Map.entry("admin/question-stats", "UC24"),
            Map.entry("staff/exam-report-export", "UC24"),
            Map.entry("admin/labs", "UC29"),
            Map.entry("admin/lab-slots", "UC29"),
            Map.entry("admin/lab-stats", "UC29"),
            Map.entry("faculty/lab-stats", "UC29"),
            Map.entry("student/labs", "UC29"),
            Map.entry("faculty/lab-supervise", "UC29"),
            Map.entry("admin/library-use", "UC29"),
            Map.entry("student/library", "UC29"),
            Map.entry("admin/analytics", "UC31"),
            Map.entry("admin/analytics-export", "UC31"),
            Map.entry("admin/faculty", "UC25"),
            Map.entry("admin/assign", "UC26"),
            Map.entry("admin/timetable", "UC28"),
            Map.entry("faculty/teaching", "UC26"),
            Map.entry("staff/faculty-view", "UC25"),
            Map.entry("staff/rooms-free", "UC27"),
            Map.entry("faculty/rooms-free", "UC27"),
            Map.entry("student/my-classes", "UC26"),
            Map.entry("faculty/final", "UC15"),
            Map.entry("student/final", "UC15"),
            Map.entry("student/evaluation", "UC15"),
            Map.entry("faculty/evaluations", "UC15"),
            Map.entry("admin/evaluations", "UC15"),
            Map.entry("admin/certificates", "UC15"),
            Map.entry("student/certificates", "UC15"),
            Map.entry("student/certificate", "UC15"),
            Map.entry("staff/course-reports", "UC16"),
            Map.entry("faculty/course-reports", "UC16"),
            Map.entry("admin/course-reports", "UC16"),
            Map.entry("admin/course-report-export", "UC16"),
            Map.entry("faculty/attendance", "UC14"),
            Map.entry("student/attendance", "UC14"),
            Map.entry("faculty/progress", "UC14"),
            Map.entry("admin/progress", "UC14"),
            Map.entry("faculty/materials", "UC14"),
            Map.entry("student/materials", "UC14"),
            Map.entry("faculty/assignments", "UC14"),
            Map.entry("student/assignments", "UC14"),
            Map.entry("faculty/results", "UC23"),
            Map.entry("advisor/results", "UC23"),
            Map.entry("advisor/rechecks", "UC23"),
            Map.entry("staff/exam-stats", "UC24"),
            Map.entry("faculty/exam-stats", "UC24"),
            Map.entry("faculty/papers", "UC19"),
            Map.entry("admin/papers", "UC19"),
            Map.entry("advisor/papers", "UC19"),
            Map.entry("staff/exams", "UC20"),
            Map.entry("staff/exam-sessions", "UC20"),
            Map.entry("advisor/applications", "UC21"),
            Map.entry("student/exam-apply", "UC21"),
            Map.entry("student/hall-ticket", "UC21"),
            Map.entry("admin/questions", "UC17"),
            Map.entry("faculty/questions", "UC17"),
            Map.entry("student/exam", "UC22"),
            Map.entry("student/payments", "UC30"),
            Map.entry("student/receipt", "UC30"),
            Map.entry("advisor/payments", "UC30"),
            Map.entry("advisor/receipt", "UC30"),
            Map.entry("advisor/recon", "UC30"),
            Map.entry("advisor/overdue", "UC30"),
            Map.entry("staff/revenue", "UC30"),
            Map.entry("admin/enrollments", "UC13"),
            Map.entry("advisor/enrollments", "UC13"),
            Map.entry("student/enroll", "UC13"),
            Map.entry("staff/roster", "UC12"),
            Map.entry("faculty/roster", "UC12"),
            Map.entry("advisor/classes", "UC12"),
            Map.entry("admin/classes", "UC12"),
            Map.entry("admin/rooms", "UC27"),
            Map.entry("admin/examtypes", "UC18"),
            Map.entry("admin/library", "UC29"),
            Map.entry("admin/params", "UC10"),
            Map.entry("admin/student-stats", "UC04"),
            Map.entry("staff/students", "UC04"),
            Map.entry("staff/students-export", "UC04"),
            Map.entry("staff/student-new", "UC04"),
            Map.entry("staff/inquiry-stats", "UC09"),
            Map.entry("advisor/inquiries", "UC09"),
            Map.entry("advisor/slots", "UC09"),
            Map.entry("student/counseling", "UC09"),
            Map.entry("student/id-card", "UC04"));

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest r = (HttpServletRequest) req; HttpServletResponse p = (HttpServletResponse) res;
        p.setHeader("Cache-Control", "no-store, no-cache, must-revalidate"); p.setHeader("Pragma", "no-cache"); p.setDateHeader("Expires", 0);
        HttpSession s = r.getSession(false);
        Object role = s == null ? null : s.getAttribute("loginRole"), uid = s == null ? null : s.getAttribute("loginUserId");
        if (role == null || uid == null) { toLogin(r, p, null); return; }
        AppUser u = users.find(uid);
        if (u == null || !"Active".equals(u.getStatus()) || !role.equals(u.getRole())) { s.invalidate(); toLogin(r, p, "locked"); return; }
        String path = r.getServletPath(), area = path.split("/")[1];
        boolean ok = area.equals("dashboard.xhtml") || area.equals("profile.xhtml") || area.equals("calendar.xhtml")
                || (area.equals("staff") ? role.equals("Admin") || role.equals("Advisor") : area.equalsIgnoreCase(role.toString()));
        if (!ok) { p.sendError(403); return; }
        String code = FUNCTION.get(path.substring(1).replace(".xhtml", ""));
        if (code != null && !"Admin".equals(role)) {
            RolePermission rp = perms.find(new RolePermission.Pk(role.toString(), code));
            if (rp != null && Boolean.FALSE.equals(rp.getCanView())) { p.sendError(403); return; }
        }
        chain.doFilter(req, res);
    }

    private void toLogin(HttpServletRequest r, HttpServletResponse p, String reason) throws IOException {
        String next = r.getServletPath() + ("GET".equals(r.getMethod()) && r.getQueryString() != null ? "?" + r.getQueryString() : "");
        p.sendRedirect(r.getContextPath() + "/login.xhtml?next=" + URLEncoder.encode(next, StandardCharsets.UTF_8) + (reason == null ? "" : "&reason=" + reason));
    }
}
