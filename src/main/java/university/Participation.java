// Generated from model/domain.json by tools/generate.py.
package university;

import java.util.Objects;

public class Participation {
    private final ResearchAssociate researcher;
    private final Project project;
    private final int hours;

    public Participation(ResearchAssociate researcher, Project project, int hours) {
        this.researcher = Objects.requireNonNull(researcher);
        this.project = Objects.requireNonNull(project);
        if (hours <= 0) throw new IllegalArgumentException("Часы участия должны быть положительными");
        this.hours = hours;
    }

    public ResearchAssociate getResearcher() {
        return researcher;
    }

    public Project getProject() {
        return project;
    }

    public int getHours() {
        return hours;
    }
}
