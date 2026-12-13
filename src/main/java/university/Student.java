// Generated from model/domain.json by tools/generate.py.
package university;

import java.util.*;

public class Student {
    private final String id;
    private final String name;
    private final Set<Course> courses = new LinkedHashSet<>();

    public Student(String id, String name) {
        this.id = Employee.requireText(id, "Номер студента");
        this.name = Employee.requireText(name, "Имя студента");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Set<Course> getCourses() {
        return Collections.unmodifiableSet(courses);
    }

    void attachCourse(Course course) {
        courses.add(course);
    }
}
