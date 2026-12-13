//-------------------------- MAIN ----------------------------//
//  Filename	:	PublicMB.java
//  Purpose		:	Public (no login) views: UC05.1 banners, UC07.1 news, UC06.1 FAQ search.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import java.util.Comparator;
import java.util.List;
import mypack.ebeans.ContentItem;
import mypack.sbeans.ContentItemFacade;

/** Public (no login) views: UC05.1 banners, UC07.1 news, UC06.1 FAQ search. */
@Named("publicMB")
@RequestScoped
public class PublicMB {
    @EJB private ContentItemFacade facade;
    @EJB private mypack.sbeans.BranchFacade branchFacade;
    private String keyword;

    private List<ContentItem> published(String type) {
        return facade.findBy("contentType", type).stream().filter(i -> "Published".equals(i.getStatus()))
                .sorted(Comparator.comparing(ContentItem::getDisplayOrder)).toList();
    }
    public List<ContentItem> getBanners() { return published("Banner"); }
    public List<ContentItem> getNews() { return published("News"); }
    public List<ContentItem> getFaqs() {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        return published("FAQ").stream().filter(i -> k.isEmpty() || i.getTitleEn().toLowerCase().contains(k)).toList();
    }
    public List<mypack.ebeans.Branch> getBranches() { return branchFacade.findBy("status", "Active"); }
    public String getKeyword() { return keyword; } public void setKeyword(String k) { keyword = k; }
}
