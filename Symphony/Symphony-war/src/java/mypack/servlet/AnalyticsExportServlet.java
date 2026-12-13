//-------------------------- MAIN ----------------------------//
//  Filename	:	AnalyticsExportServlet.java
//  Purpose		:	UC31.4 Export Reports (Admin only, protected by AuthFilter /admin/ ).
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
import mypack.util.AnalyticsService;

/** UC31.4 Export Reports (Admin only, protected by AuthFilter /admin/*). */
@WebServlet("/admin/analytics-export")
public class AnalyticsExportServlet extends HttpServlet {
    @EJB private AnalyticsService service;
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String t = req.getParameter("r");
        if (t == null || !Set.of("funnel", "revenue", "rooms", "labs", "faculty", "classes").contains(t)) { res.sendError(400); return; }
        res.setContentType("text/csv;charset=UTF-8"); res.setHeader("Content-Disposition", "attachment; filename=report-" + t + ".csv");
        PrintWriter w = res.getWriter(); w.write('\uFEFF');
        for (String[] r : service.report(t)) { StringBuilder b = new StringBuilder(); for (String c : r) b.append('"').append(c.replace("\"", "\"\"")).append("\","); w.println(b.substring(0, b.length() - 1)); }
    }
}
