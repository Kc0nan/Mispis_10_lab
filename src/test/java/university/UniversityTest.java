package university;

import java.time.LocalDate;
import java.util.Objects;

public final class UniversityTest {
    private static int passed;
    private static void equal(Object expected, Object actual, String label) {
        if (!Objects.equals(expected, actual)) throw new AssertionError(label + ": " + actual);
        passed++;
    }

    private static void rejects(Runnable action, String label) {
        try {
            action.run();
            throw new AssertionError("Ожидался отказ: " + label);
        } catch (IllegalArgumentException expected) {
            passed++;
        }
    }

    public static void main(String[] args) {
        University university = new University("Тест");
        university.registerAdministrator("A", "Декан", "a@example.org");
        university.addFaculty("F", "A", "I1", "Адрес 1");
        university.addInstitute("F", "I2", "Адрес 2");
        university.registerResearcher("R", "Научный сотрудник", "r@example.org", "Модели", "F", "I1");
        university.registerLecturer("L", "Преподаватель", "l@example.org", "Алгоритмы", "F", "I2", 1, "Java", 4);
        university.attachResearcher("R", "F", "I2");
        university.attachResearcher("R", "F", "I2");
        equal(3, university.getEmployeeCount(), "Численность");
        ResearchAssociate researcher = (ResearchAssociate) university.getEmployees().stream().filter(e -> e.getId().equals("R")).findFirst().orElseThrow();
        equal(2, researcher.getInstitutes().size(), "Две кафедры без дублей");
        Institute department = university.getFaculties().iterator().next().getInstitutes().stream().filter(i -> i.getName().equals("I2")).findFirst().orElseThrow();
        equal(2, department.getResearchers().size(), "Обратная связь кафедры");
        equal("A", university.getFaculties().iterator().next().getDean().getId(), "Декан");
        university.createCourse(2, "UML", 2, "L");
        Lecturer lecturer = (Lecturer) university.getEmployees().stream().filter(e -> e.getId().equals("L")).findFirst().orElseThrow();
        equal(2, lecturer.getCourses().size(), "Курсы преподавателя");
        rejects(() -> university.createCourse(2, "Дубликат", 1, "L"), "Уникальный ID курса");
        rejects(() -> university.registerAdministrator("A","Дубль","dup@example.org"), "Уникальный код");
        rejects(() -> university.registerResearcher("X","X","x@example.org","X","F","missing"), "Неизвестная кафедра");
        equal(3, university.getEmployeeCount(), "Отказ не меняет численность");
        LocalDate start = LocalDate.of(2026,1,1), end = LocalDate.of(2026,12,31);
        rejects(() -> university.createProject("Bad",end,start), "Даты проекта");
        university.createProject("P",start,end);
        Participation membership = university.assignParticipation("R","P",30);
        equal(researcher, membership.getResearcher(), "Участник");
        equal(30, membership.getHours(), "Часы");
        rejects(() -> university.assignParticipation("R","P",20), "Повтор участия");
        rejects(() -> university.assignParticipation("L","P",0), "Нулевые часы");
        rejects(() -> university.assignParticipation("A","P",15), "Администратор не научный сотрудник");
        rejects(() -> university.assignParticipation("X","P",15), "Неизвестный сотрудник");
        rejects(() -> university.assignParticipation("R","missing",15), "Неизвестный проект");
        university.assignParticipation("L","P",12);
        equal(42, university.getProjects().iterator().next().getAllocatedHours(), "Общее число часов");
        equal("A", university.getFaculties().iterator().next().getDeanRole().getEmployee().getId(), "Роль декана");
        university.registerStudent("S1", "Студент 1");
        university.enrollStudent("S1", 1);
        Student student = university.findStudent("S1");
        Course firstCourse = university.getCourses().stream().filter(c -> c.getId() == 1).findFirst().orElseThrow();
        equal(true, firstCourse.getStudents().contains(student), "Запись в курс");
        equal(true, student.getCourses().contains(firstCourse), "Обратная связь студента");
        equal(1, university.getLecturerNotices("L").size(), "Уведомление преподавателю");
        rejects(() -> university.enrollStudent("S1", 1), "Повторная запись");
        rejects(() -> university.enrollStudent("UNKNOWN", 1), "Неизвестный студент");
        rejects(() -> university.enrollStudent("S1", 999), "Неизвестный курс");
        rejects(() -> university.registerStudent("S1", "Дубликат"), "Уникальный номер студента");
        for (int j=2; j<=30; j++) {
            university.registerStudent("S"+j, "Студент "+j);
            university.enrollStudent("S"+j, 1);
        }
        university.registerStudent("S31", "Студент 31");
        rejects(() -> university.enrollStudent("S31", 1), "Нет свободных мест");
        equal(30, firstCourse.getStudents().size(), "Лимит мест");
        equal(30, university.getLecturerNotices("L").size(), "Без лишних уведомлений при отказе");
        equal(3, university.getEmployeeCount(), "Студенты не входят в число сотрудников");
        System.out.println("Проверки пройдены: " + passed + "/" + passed);
    }
}
