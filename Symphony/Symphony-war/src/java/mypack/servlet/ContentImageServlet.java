package mypack.servlet;

import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import mypack.ebeans.AppUser;
import mypack.ebeans.ContentItem;
import mypack.sbeans.AppUserFacade;
import mypack.sbeans.ContentItemFacade;
import mypack.util.FileStore;

/** Serves images referenced by published content and previews for content editors. */
@WebServlet("/content-image")
public class ContentImageServlet extends HttpServlet {
    @EJB private ContentItemFacade content;
    @EJB private AppUserFacade users;

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        Integer id;
        try { id = Integer.valueOf(req.getParameter("id")); }
        catch (RuntimeException ex) { res.sendError(HttpServletResponse.SC_NOT_FOUND); return; }

        ContentItem item = content.find(id);
        if (item == null || item.getImageUrl() == null || item.getImageUrl().isBlank()) { res.sendError(HttpServletResponse.SC_NOT_FOUND); return; }
        if (!"Published".equals(item.getStatus()) && !isContentEditor(req)) { res.sendError(HttpServletResponse.SC_NOT_FOUND); return; }

        String image = item.getImageUrl();
        if (image.startsWith("https://") || image.startsWith("http://")) {
            try {
                URI uri = URI.create(image);
                if (uri.getHost() != null && uri.getUserInfo() == null && ("http".equals(uri.getScheme()) || "https".equals(uri.getScheme()))) {
                    res.sendRedirect(uri.toASCIIString()); return;
                }
            } catch (IllegalArgumentException ignored) { }
            res.sendError(HttpServletResponse.SC_NOT_FOUND); return;
        }

        Path file = FileStore.path(image);
        if (file == null) { res.sendError(HttpServletResponse.SC_NOT_FOUND); return; }
        String mime = Files.probeContentType(file);
        if (!"image/png".equals(mime) && !"image/jpeg".equals(mime)) { res.sendError(HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE); return; }
        res.setContentType(mime);
        res.setHeader("Content-Disposition", "inline; filename=\"" + FileStore.displayName(image).replace("\"", "") + "\"");
        res.setHeader("X-Content-Type-Options", "nosniff");
        res.setHeader("Cache-Control", "Published".equals(item.getStatus()) ? "public, max-age=300" : "private, no-store");
        Files.copy(file, res.getOutputStream());
    }

    private boolean isContentEditor(HttpServletRequest req) {
        var session = req.getSession(false);
        Object id = session == null ? null : session.getAttribute("loginUserId");
        if (id == null) return false;
        AppUser user = users.find(id);
        return user != null && ("Admin".equals(user.getRole()) || "Advisor".equals(user.getRole()));
    }
}
