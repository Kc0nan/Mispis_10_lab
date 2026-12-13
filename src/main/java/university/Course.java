// Generated from model/domain.json by tools/generate.py.
package university;

import java.util.*;

public class Course {
    private final int id;
    private final String name;
    private final double weeklyHours;
    private final Set<Lecturer> lecturers = new LinkedHashSet<>();
    private final Set<Student> students = new LinkedHashSet<>();
    private final int capacity = 30;

    public Course(int id, String name, double weeklyHours) {
        if (id <= 0 || !Double.isFinite(weeklyHours) || weeklyHours <= 0) throw new IllegalArgumentException("Номер и часы курса должны быть положительными");
        this.id = id;
        this.name = Employee.requireText(name, "Курс");
        this.weeklyHours = weeklyHours;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getWeeklyHours() {
        return weeklyHours;
    }

    public Set<Lecturer> getLecturers() {
        return Collections.unmodifiableSet(lecturers);
    }

    void addLecturer(Lecturer lecturer) {
        lecturers.add(lecturer);
        lecturer.teach(this);
    }

    public int getCapacity() {
        return capacity;
    }

    public Set<Student> getStudents() {
        return Collections.unmodifiableSet(students);
    }

    void enroll(Student student) {
        if (students.contains(student)) throw new IllegalArgumentException("Студент уже записан на курс");
        if (students.size() >= capacity) throw new IllegalArgumentException("На курсе нет свободных мест");
        students.add(student);
        student.attachCourse(this);
        for (Lecturer lecturer : lecturers) lecturer.notifyEnrollment(student, this);
    }
}
