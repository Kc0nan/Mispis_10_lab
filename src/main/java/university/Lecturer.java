// Generated from model/domain.json by tools/generate.py.
package university;

import java.util.*;

public class Lecturer extends ResearchAssociate {
    private final Set<Course> courses = new LinkedHashSet<>();
    private final List<String> enrollmentNotices = new ArrayList<>();

    public Lecturer(String id, String name, String email, String fieldOfStudy) {
        super(id, name, email, fieldOfStudy);
    }

    public Set<Course> getCourses() {
        return Collections.unmodifiableSet(courses);
    }

    void teach(Course course) {
        courses.add(course);
    }

    void notifyEnrollment(Student student, Course course) {
        enrollmentNotices.add(student.getName() + " записан на курс «" + course.getName() + "»");
    }

    public List<String> getEnrollmentNotices() {
        return Collections.unmodifiableList(enrollmentNotices);
    }
}
