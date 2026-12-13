//-------------------------- MAIN ----------------------------//
//  Filename	:	ReportExportServlet.java
//  Purpose		:	UC16.5 Export Course Reports (Admin, protected by AuthFilter /admin/ ): CSV that opens in Excel.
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
import java.util.Set;
import mypack.util.CourseReportService;

/** UC16.5 Export Course Reports (Admin, protected by AuthFilter /admin/*): CSV that opens in Excel. */
@WebServlet("/admin/course-report-export")
public class ReportExportServlet extends HttpServlet {
    @EJB private CourseReportService service;
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String t = req.getParameter("r");
        if (t == null || !Set.of("enroll", "att", "final", "eval").contains(t)) { res.sendError(400); return; }
        res.setContentType("text/csv;charset=UTF-8"); res.setHeader("Content-Disposition", "attachment; filename=course-report-" + t + ".csv");
        PrintWriter w = res.getWriter(); w.write('\uFEFF');
        for (String[] r : service.report(t, null)) { StringBuilder b = new StringBuilder(); for (String c : r) b.append('"').append(c.replace("\"", "\"\"")).append("\","); w.println(b.substring(0, b.length() - 1)); }
    }
}
