// Generated from model/domain.json by tools/generate.py.
package university;

import java.util.*;

public class Institute {
    private final String name;
    private final String address;
    private final Set<ResearchAssociate> researchers = new LinkedHashSet<>();

    public Institute(String name, String address) {
        this.name = Employee.requireText(name, "Кафедра");
        this.address = Employee.requireText(address, "Адрес");
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public Set<ResearchAssociate> getResearchers() {
        return Collections.unmodifiableSet(researchers);
    }

    void attach(ResearchAssociate researcher) {
        researchers.add(researcher);
        researcher.attach(this);
    }
}
