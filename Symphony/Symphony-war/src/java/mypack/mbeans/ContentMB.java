//-------------------------- MAIN ----------------------------//
//  Filename	:	ContentMB.java
//  Purpose		:	One bean for Banner, News/info pages and FAQ management (UC05, UC06, UC07): they share the ContentItem table.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ValueChangeEvent;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import mypack.ebeans.ContentItem;
import mypack.sbeans.ContentItemFacade;
import mypack.util.FileStore;

/** One bean for Banner, News/info pages and FAQ management (UC05, UC06, UC07): they share the ContentItem table. */
@Named("contentMB")
@ViewScoped
public class ContentMB implements Serializable {
    @EJB private ContentItemFacade facade;
    @Inject private AuthMB auth;

    private ContentItem item = new ContentItem();
    private transient Part imageFile;
    private String type = "Banner", keyword;
    private List<ContentItem> list;

    @PostConstruct
    public void init() {
        String t = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("type");
        if (t != null && getTypes().contains(t)) type = t;
        reload();
    }

    public List<String> getTypes() { return List.of("Banner", "FAQ", "News", "AboutUs", "WhyJoin", "HowToJoin"); }

    public String reload() {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        list = facade.findBy("contentType", type).stream()
                .filter(i -> k.isEmpty() || contains(i.getTitleEn(), k) || contains(i.getTitleVi(), k) || contains(i.getBodyEn(), k) || contains(i.getBodyVi(), k) || contains(i.getCategory(), k))
                .sorted(Comparator.comparing(ContentItem::getDisplayOrder)).toList();
        return null;
    }

    public void typeChanged(ValueChangeEvent e) { type = (String) e.getNewValue(); item = new ContentItem(); imageFile = null; reload(); }

    private void msg(FacesMessage.Severity s, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(s, m, null)); }
    private static boolean contains(String value, String keyword) { return value != null && value.toLowerCase().contains(keyword); }

    public String save() {
        if (type == null || !getTypes().contains(type)) { msg(FacesMessage.SEVERITY_ERROR, "Content Type Invalid"); return null; }
        if (item.getDisplayOrder() == null || item.getDisplayOrder() < 0) { msg(FacesMessage.SEVERITY_ERROR, "Display Order Not is information"); return null; }
        if (item.getTitleEn() == null || item.getTitleEn().isBlank()) { msg(FacesMessage.SEVERITY_ERROR, "Title language Anh Not is to available"); return null; }
        if ("FAQ".equals(type) && (blank(item.getBodyEn()) && blank(item.getBodyVi()))) { msg(FacesMessage.SEVERITY_ERROR, "FAQ must Has Answer using Few least One language language"); return null; }
        if ("News".equals(type) && (blank(item.getBodyEn()) && blank(item.getBodyVi()))) { msg(FacesMessage.SEVERITY_ERROR, "News must Has Content using Few least One language language"); return null; }
        if (("Banner".equals(type) || "News".equals(type)) && blank(item.getImageUrl()) && (imageFile == null || imageFile.getSize() == 0)) {
            msg(FacesMessage.SEVERITY_ERROR, "Banner and News need Has Cover Image"); return null;
        }
        item.setContentType(type);
        String oldImage = item.getImageUrl(), newImage = null;
        try {
            if (imageFile != null && imageFile.getSize() > 0) { newImage = FileStore.saveImage(imageFile); item.setImageUrl(newImage); }
            if (item.getContentID() == null) { item.setStatus("Draft"); item.setCreatedBy(auth.getUser()); facade.create(item); }
            else {
                ContentItem persisted = facade.find(item.getContentID());
                if (persisted == null) throw new IllegalArgumentException("Content Not information exist information");
                facade.edit(item);
            }
        } catch (IOException | RuntimeException ex) {
            if (newImage != null) FileStore.delete(newImage);
            item.setImageUrl(oldImage);
            msg(FacesMessage.SEVERITY_ERROR, "Not can Save Content: " + ex.getMessage()); return null;
        }
        if (newImage != null && oldImage != null && !oldImage.equals(newImage)) FileStore.delete(oldImage);
        msg(FacesMessage.SEVERITY_INFO, "Completed Save");
        item = new ContentItem(); imageFile = null; reload(); return null;
    }

    private static boolean blank(String value) { return value == null || value.isBlank(); }
    public String edit(ContentItem i) { item = facade.find(i.getContentID()); imageFile = null; return null; }
    public String reset() { item = new ContentItem(); imageFile = null; return null; }

    public String delete(ContentItem i) {
        ContentItem existing = facade.find(i.getContentID());
        String err = facade.deleteSafely(i.getContentID());
        if (err == null && existing != null) FileStore.delete(existing.getImageUrl());
        msg(err == null ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, err == null ? "Completed Delete" : err);
        reload(); return null;
    }

    public String toggle(ContentItem i) {
        ContentItem c = facade.find(i.getContentID());
        boolean pub = "Published".equals(c.getStatus());
        c.setStatus(pub ? "Draft" : "Published"); c.setPublishedAt(pub ? null : LocalDateTime.now());
        facade.edit(c); reload(); return null;
    }

    public ContentItem getItem() { return item; }
    public Part getImageFile() { return imageFile; } public void setImageFile(Part file) { imageFile = file; }
    public String getImageAccept() { return FileStore.IMAGE_ACCEPT; }
    public String getPreviewUrl() {
        if (item == null || item.getImageUrl() == null || item.getContentID() == null) return null;
        return FacesContext.getCurrentInstance().getExternalContext().getRequestContextPath() + "/content-image?id=" + item.getContentID();
    }
    public String imageUrl(ContentItem content) {
        if (content == null || content.getImageUrl() == null || content.getContentID() == null) return null;
        return FacesContext.getCurrentInstance().getExternalContext().getRequestContextPath() + "/content-image?id=" + content.getContentID();
    }
    public List<ContentItem> getList() { return list; }
    public String getType() { return type; } public void setType(String t) { type = t; }
    public String getKeyword() { return keyword; } public void setKeyword(String k) { keyword = k; }
}
