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
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import mypack.ebeans.ContentItem;
import mypack.sbeans.ContentItemFacade;

/** One bean for Banner, News/info pages and FAQ management (UC05, UC06, UC07): they share the ContentItem table. */
@Named("contentMB")
@ViewScoped
public class ContentMB implements Serializable {
    @EJB private ContentItemFacade facade;
    @Inject private AuthMB auth;

    private ContentItem item = new ContentItem();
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
                .filter(i -> k.isEmpty() || i.getTitleEn().toLowerCase().contains(k) || (i.getTitleVi() != null && i.getTitleVi().toLowerCase().contains(k)))
                .sorted(Comparator.comparing(ContentItem::getDisplayOrder)).toList();
        return null;
    }

    public void typeChanged(ValueChangeEvent e) { type = (String) e.getNewValue(); item = new ContentItem(); reload(); }

    private void msg(FacesMessage.Severity s, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(s, m, null)); }

    public String save() {
        if (item.getDisplayOrder() == null || item.getDisplayOrder() < 0) { msg(FacesMessage.SEVERITY_ERROR, "Thứ tự hiển thị không được âm"); return null; }
        if (item.getTitleEn() == null || item.getTitleEn().isBlank()) { msg(FacesMessage.SEVERITY_ERROR, "Tiêu đề tiếng Anh không được để trống"); return null; }
        if ("FAQ".equals(type) && (item.getBodyEn() == null || item.getBodyEn().isBlank())) { msg(FacesMessage.SEVERITY_ERROR, "FAQ phải có câu trả lời"); return null; }
        item.setContentType(type);
        if (item.getContentID() == null) { item.setStatus("Draft"); item.setCreatedBy(auth.getUser()); facade.create(item); }
        else facade.edit(item);
        msg(FacesMessage.SEVERITY_INFO, "Đã lưu");
        item = new ContentItem(); reload(); return null;
    }

    public String edit(ContentItem i) { item = facade.find(i.getContentID()); return null; }
    public String reset() { item = new ContentItem(); return null; }

    public String delete(ContentItem i) {
        String err = facade.deleteSafely(i.getContentID());
        msg(err == null ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, err == null ? "Đã xóa" : err);
        reload(); return null;
    }

    public String toggle(ContentItem i) {
        ContentItem c = facade.find(i.getContentID());
        boolean pub = "Published".equals(c.getStatus());
        c.setStatus(pub ? "Draft" : "Published"); c.setPublishedAt(pub ? null : LocalDateTime.now());
        facade.edit(c); reload(); return null;
    }

    public ContentItem getItem() { return item; }
    public List<ContentItem> getList() { return list; }
    public String getType() { return type; } public void setType(String t) { type = t; }
    public String getKeyword() { return keyword; } public void setKeyword(String k) { keyword = k; }
}
