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
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mypack.ebeans.ContentItem;
import mypack.ebeans.Clazz;
import mypack.ebeans.Subject;
import mypack.sbeans.ContentItemFacade;
import mypack.sbeans.SubjectFacade;
import mypack.sbeans.SubjectLevelFacade;
import mypack.sbeans.ClazzFacade;

/** Public (no login) views: UC05.1 banners, UC07.1 news, UC06.1 FAQ search. */
@Named("publicMB")
@RequestScoped
public class PublicMB {
    @EJB private ContentItemFacade facade;
    @EJB private mypack.sbeans.BranchFacade branchFacade;
    @EJB private SubjectFacade subjectFacade;
    @EJB private SubjectLevelFacade subjectLevelFacade;
    @EJB private ClazzFacade classFacade;
    private Map<Integer, Object[]> basicSummaries;
    private String keyword;

    private List<ContentItem> published(String type) {
        return facade.findPublishedByType(type);
    }
    public List<ContentItem> getBanners() { return published("Banner"); }
    public List<ContentItem> getNews() { return published("News"); }
    public List<ContentItem> getFaqs() {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        return published("FAQ").stream().filter(i -> k.isEmpty() || i.getTitleEn().toLowerCase().contains(k)).toList();
    }
    public List<mypack.ebeans.Branch> getBranches() { return branchFacade.findBy("status", "Active"); }
    public List<Subject> getSubjects() {
        return subjectFacade.findBy("status", "Published").stream()
                .limit(8).toList();
    }
    private Map<Integer, Object[]> getBasicSummaries() {
        if (basicSummaries == null) {
            basicSummaries = new HashMap<>();
            for (Object[] summary : subjectLevelFacade.findPublishedBasicSummaries()) {
                basicSummaries.put((Integer) summary[0], summary);
            }
        }
        return basicSummaries;
    }
    public BigDecimal getBasicLevelFee(Integer subjectID) {
        Object[] summary = getBasicSummaries().get(subjectID);
        return summary == null ? null : (BigDecimal) summary[1];
    }
    public Integer getBasicLevelDuration(Integer subjectID) {
        Object[] summary = getBasicSummaries().get(subjectID);
        return summary == null ? null : (Integer) summary[2];
    }
    public List<Clazz> getOpenClasses() {
        return classFacade.findBy("status", "Open").stream()
                .limit(8).toList();
    }
    public String getKeyword() { return keyword; } public void setKeyword(String k) { keyword = k; }
}
