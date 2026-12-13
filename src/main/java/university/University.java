// Generated from model/domain.json by tools/generate.py.
package university;

import java.util.*;
import java.time.LocalDate;

public class University {
    private final String name;
    private final Map<String, Faculty> faculties = new LinkedHashMap<>();
    private final Map<String, Employee> employees = new LinkedHashMap<>();
    private final Map<String, Project> projects = new LinkedHashMap<>();
    private final Map<Integer, Course> courses = new LinkedHashMap<>();
    private final Map<String, Student> students = new LinkedHashMap<>();

    public University(String name) {
        this.name = Employee.requireText(name, "Университет");
    }

    public String getName() {
        return name;
    }

    public int getEmployeeCount() {
        return employees.size();
    }

    public Collection<Employee> getEmployees() {
        return Collections.unmodifiableCollection(employees.values());
    }

    public Collection<Faculty> getFaculties() {
        return Collections.unmodifiableCollection(faculties.values());
    }

    public Collection<Project> getProjects() {
        return Collections.unmodifiableCollection(projects.values());
    }

    public Collection<Course> getCourses() {
        return Collections.unmodifiableCollection(courses.values());
    }

    public void registerAdministrator(String id, String name, String email) {
        AdministrativeEmployee employee = new AdministrativeEmployee(id, name, email);
        registerEmployee(employee);
    }

    public void addFaculty(String name, String deanId, String instituteName, String address) {
        Employee dean = findEmployee(deanId);
        if (faculties.values().stream().anyMatch(f -> f.getDean() == dean)) throw new IllegalArgumentException("Сотрудник уже руководит факультетом");
        Faculty faculty = new Faculty(name, dean, new Institute(instituteName, address));
        if (faculties.putIfAbsent(faculty.getName(), faculty) != null) throw new IllegalArgumentException("Факультет уже существует");
    }

    public void addInstitute(String facultyName, String name, String address) {
        findFaculty(facultyName).addInstitute(new Institute(name, address));
    }

    public void registerResearcher(String id, String name, String email, String field, String facultyName, String instituteName) {
        Institute institute = findFaculty(facultyName).findInstitute(instituteName);
        ResearchAssociate researcher = new ResearchAssociate(id, name, email, field);
        registerEmployee(researcher);
        institute.attach(researcher);
    }

    public void registerLecturer(String id, String name, String email, String field, String facultyName, String instituteName, int courseId, String courseName, double weeklyHours) {
        Institute institute = findFaculty(facultyName).findInstitute(instituteName);
        if (courses.containsKey(courseId)) throw new IllegalArgumentException("Номер курса уже существует");
        Lecturer lecturer = new Lecturer(id, name, email, field);
        Course course = new Course(courseId, courseName, weeklyHours);
        registerEmployee(lecturer);
        institute.attach(lecturer);
        course.addLecturer(lecturer);
        courses.put(courseId, course);
    }

    public void attachResearcher(String id, String facultyName, String instituteName) {
        findFaculty(facultyName).findInstitute(instituteName).attach(findResearcher(id));
    }

    public void createProject(String name, LocalDate start, LocalDate end) {
        Project project = new Project(name, start, end);
        if (projects.putIfAbsent(project.getName(), project) != null) throw new IllegalArgumentException("Проект уже существует");
    }

    public Participation assignParticipation(String employeeId, String projectName, int hours) {
        ResearchAssociate researcher = findResearcher(employeeId);
        Project project = findProject(projectName);
        return project.allocate(researcher, hours);
    }

    public void createCourse(int id, String name, double weeklyHours, String lecturerId) {
        Lecturer lecturer = findLecturer(lecturerId);
        Course course = new Course(id, name, weeklyHours);
        if (courses.putIfAbsent(id, course) != null) throw new IllegalArgumentException("Номер курса уже существует");
        course.addLecturer(lecturer);
    }

    public void assignTeaching(int courseId, String lecturerId) {
        findCourse(courseId).addLecturer(findLecturer(lecturerId));
    }

    private void registerEmployee(Employee employee) {
        if (employees.putIfAbsent(employee.getId(), employee) != null) throw new IllegalArgumentException("Социальный код уже существует");
    }

    private Employee findEmployee(String id) {
        Employee employee = employees.get(id);
        if (employee == null) throw new IllegalArgumentException("Сотрудник не найден: " + id);
        return employee;
    }

    private ResearchAssociate findResearcher(String id) {
        if (!(findEmployee(id) instanceof ResearchAssociate researcher)) throw new IllegalArgumentException("Сотрудник не относится к научному персоналу");
        return researcher;
    }

    private Lecturer findLecturer(String id) {
        if (!(findEmployee(id) instanceof Lecturer lecturer)) throw new IllegalArgumentException("Сотрудник не является преподавателем");
        return lecturer;
    }

    public Faculty findFaculty(String name) {
        Faculty faculty = faculties.get(name);
        if (faculty == null) throw new IllegalArgumentException("Факультет не найден: " + name);
        return faculty;
    }

    private Project findProject(String name) {
        Project project = projects.get(name);
        if (project == null) throw new IllegalArgumentException("Проект не найден: " + name);
        return project;
    }

    private Course findCourse(int id) {
        Course course = courses.get(id);
        if (course == null) throw new IllegalArgumentException("Курс не найден: " + id);
        return course;
    }

    public void registerStudent(String id, String name) {
        Student student = new Student(id, name);
        if (students.putIfAbsent(student.getId(), student) != null) throw new IllegalArgumentException("Студент уже зарегистрирован");
    }

    public Student findStudent(String id) {
        Student student = students.get(id);
        if (student == null) throw new IllegalArgumentException("Студент не зарегистрирован: " + id);
        return student;
    }

    public Collection<Student> getStudents() {
        return Collections.unmodifiableCollection(students.values());
    }

    public void enrollStudent(String studentId, int courseId) {
        Student student = findStudent(studentId);
        Course course = findCourse(courseId);
        course.enroll(student);
    }

    public List<String> getLecturerNotices(String lecturerId) {
        return findLecturer(lecturerId).getEnrollmentNotices();
    }
}
