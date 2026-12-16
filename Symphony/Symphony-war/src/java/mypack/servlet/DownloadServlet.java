//-------------------------- MAIN ----------------------------//
//  Filename	:	DownloadServlet.java
//  Purpose		:	Authorised download of learning materials, assignment attachments and submissions (UC14.3).
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.servlet;

import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.FileStore;

/** Authorised download of learning materials, assignment attachments and submissions (UC14.3). */
@WebServlet("/download")
public class DownloadServlet extends HttpServlet {
    @EJB private AppUserFacade users;
    @EJB private LearningMaterialFacade materials;
    @EJB private AssignmentFacade assignments;
    @EJB private AssignmentSubmissionFacade submissions;
    @EJB private PaymentFacade payments;
    @EJB private EnrollmentFacade enrollments;
    @EJB private StudentFacade students;

    private boolean enrolled(AppUser u, Clazz c) {
        Student s = students.findBy("user", u).stream().findFirst().orElse(null);
        return s != null && enrollments.findBy("student", s).stream().anyMatch(e -> e.getClazz().equals(c) && ("Enrolled".equals(e.getStatus()) || "Completed".equals(e.getStatus())));
    }
    private boolean teaches(AppUser u, Clazz c) { return c.getFaculty() != null && c.getFaculty().getUser().equals(u); }

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        HttpSession s = req.getSession(false); Object uid = s == null ? null : s.getAttribute("loginUserId");
        String f = req.getParameter("f");
        if (uid == null) { res.sendError(401); return; }
        AppUser u = users.find(uid);
        if (u == null || f == null) { res.sendError(404); return; }
        boolean staff = "Admin".equals(u.getRole()) || "Advisor".equals(u.getRole()), ok = staff;
        for (LearningMaterial m : materials.findBy("fileUrl", f)) ok |= teaches(u, m.getClazz()) || enrolled(u, m.getClazz());
        for (Assignment a : assignments.findBy("attachmentUrl", f)) ok |= teaches(u, a.getClazz()) || enrolled(u, a.getClazz());
        for (AssignmentSubmission x : submissions.findBy("fileUrl", f)) ok |= teaches(u, x.getAssignment().getClazz()) || x.getStudent().getUser().equals(u);
        for (Payment p : payments.findBy("proofUrl", f)) ok |= p.getStudent().getUser().equals(u);
        Path p = FileStore.path(f);
        if (!ok || p == null) { res.sendError(ok ? 404 : 403); return; }
        res.setContentType("application/octet-stream");
        res.setHeader("Content-Disposition", "attachment; filename=\"" + FileStore.displayName(f).replace("\"", "") + "\"");
        res.setHeader("X-Content-Type-Options", "nosniff");
        Files.copy(p, res.getOutputStream());
    }
}
