// Generated from model/domain.json by tools/generate.py.
package university;

import java.util.*;

public class Faculty {
    private final String name;
    private final Dean dean;
    private final Map<String, Institute> institutes = new LinkedHashMap<>();

    public Faculty(String name, Employee dean, Institute firstInstitute) {
        this.name = Employee.requireText(name, "Факультет");
        this.dean = new Dean(dean);
        addInstitute(firstInstitute);
    }

    public String getName() {
        return name;
    }

    public Employee getDean() {
        return dean.getEmployee();
    }

    public Collection<Institute> getInstitutes() {
        return Collections.unmodifiableCollection(institutes.values());
    }

    void addInstitute(Institute institute) {
        Objects.requireNonNull(institute);
        if (institutes.putIfAbsent(institute.getName(), institute) != null) throw new IllegalArgumentException("Кафедра уже существует");
    }

    Institute findInstitute(String name) {
        Institute result = institutes.get(name);
        if (result == null) throw new IllegalArgumentException("Кафедра не найдена: " + name);
        return result;
    }

    public Dean getDeanRole() {
        return dean;
    }
}
