// Generated from model/domain.json by tools/generate.py.
package university;

import java.util.*;

public class ResearchAssociate extends Employee {
    private final String fieldOfStudy;
    private final Set<Institute> institutes = new LinkedHashSet<>();

    public ResearchAssociate(String id, String name, String email, String fieldOfStudy) {
        super(id, name, email);
        this.fieldOfStudy = requireText(fieldOfStudy, "Область исследований");
    }

    public String getFieldOfStudy() {
        return fieldOfStudy;
    }

    public Set<Institute> getInstitutes() {
        return Collections.unmodifiableSet(institutes);
    }

    void attach(Institute institute) {
        institutes.add(institute);
    }
}
