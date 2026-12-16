package mypack.servlet;

import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import mypack.ebeans.AppUser;
import mypack.sbeans.AppUserFacade;
import mypack.util.FileStore;

/** Serves a user's own uploaded profile photo. */
@WebServlet("/user-photo")
public class UserPhotoServlet extends HttpServlet {
    @EJB private AppUserFacade users;

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        Integer id;
        try { id = Integer.valueOf(req.getParameter("id")); }
        catch (RuntimeException ex) { res.sendError(HttpServletResponse.SC_NOT_FOUND); return; }
        var session = req.getSession(false);
        Object loginId = session == null ? null : session.getAttribute("loginUserId");
        if (loginId == null) { res.sendError(HttpServletResponse.SC_UNAUTHORIZED); return; }
        AppUser viewer = users.find(loginId);
        AppUser user = users.find(id);
        if (viewer == null || user == null || !viewer.getUserID().equals(user.getUserID()) || user.getPhotoUrl() == null) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND); return;
        }
        Path file = FileStore.path(user.getPhotoUrl());
        if (file == null) { res.sendError(HttpServletResponse.SC_NOT_FOUND); return; }
        String mime = Files.probeContentType(file);
        if (!"image/png".equals(mime) && !"image/jpeg".equals(mime)) { res.sendError(HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE); return; }
        res.setContentType(mime);
        res.setHeader("X-Content-Type-Options", "nosniff");
        res.setHeader("Cache-Control", "private, max-age=300");
        Files.copy(file, res.getOutputStream());
    }
}
