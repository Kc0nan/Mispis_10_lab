// Generated from model/domain.json by tools/generate.py.
package university;

import java.util.*;
import java.time.LocalDate;

public class Project {
    private final String name;
    private final LocalDate startsOn;
    private final LocalDate endsOn;
    private final Map<String, Participation> participations = new LinkedHashMap<>();

    public Project(String name, LocalDate startsOn, LocalDate endsOn) {
        this.name = Employee.requireText(name, "Проект");
        this.startsOn = Objects.requireNonNull(startsOn);
        this.endsOn = Objects.requireNonNull(endsOn);
        if (endsOn.isBefore(startsOn)) throw new IllegalArgumentException("Дата окончания раньше даты начала");
    }

    public String getName() {
        return name;
    }

    public LocalDate getStartsOn() {
        return startsOn;
    }

    public LocalDate getEndsOn() {
        return endsOn;
    }

    public Collection<Participation> getParticipations() {
        return Collections.unmodifiableCollection(participations.values());
    }

    public int getAllocatedHours() {
        return participations.values().stream().mapToInt(Participation::getHours).sum();
    }

    Participation allocate(ResearchAssociate researcher, int hours) {
        if (participations.containsKey(researcher.getId())) throw new IllegalArgumentException("Сотрудник уже участвует в проекте");
        Participation participation = new Participation(researcher, this, hours);
        participations.put(researcher.getId(), participation);
        return participation;
    }
}
