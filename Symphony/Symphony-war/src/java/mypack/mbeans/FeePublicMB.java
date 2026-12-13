//-------------------------- MAIN ----------------------------//
//  Filename	:	FeePublicMB.java
//  Purpose		:	UC30.1 View Fee Information (no login).
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import mypack.ebeans.*;
import mypack.sbeans.*;

/** UC30.1 View Fee Information (no login). */
@Named("feeMB")
@jakarta.enterprise.context.RequestScoped
public class FeePublicMB {
    @EJB private ExamTypeFacade examTypes;
    @EJB private SubjectLevelFacade levels;
    @EJB private SystemParameterFacade params;
    public List<ExamType> getExamTypes() { return examTypes.findAll(); }
    public List<SubjectLevel> getLevels() {
        return levels.findAll().stream().filter(l -> "Published".equals(l.getSubject().getStatus()))
                .sorted(Comparator.comparing((SubjectLevel l) -> l.getSubject().getSubjectName()).thenComparing(SubjectLevel::getLevel)).toList();
    }
    private String p(String k) { SystemParameter s = params.find(k); return s == null ? "-" : s.getParamValue(); }
    public String getLabAtRegistration() { return p("LabPackageFeeAtRegistration"); }
    public String getLabAfterCourse() { return p("LabPackageFeeAfterCourse"); }
}
