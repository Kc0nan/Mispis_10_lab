package university;

import java.time.LocalDate;
import java.util.Scanner;

public class Main {
    private final University university = new University("Университет");

    public static void main(String[] args) {
        Main app = new Main();
        app.seed();
        if (args.length > 0 && args[0].equals("--interactive")) {
            app.console();
        } else {
            app.printFacultyDirectory("ФКН", "ПиИТ");
        }
    }

    private void seed() {
        // Demonstration data from the supplied output; IDs, contacts and course/project data are illustrative.
        university.registerAdministrator("A-100", "Демонстрационный декан", "dean@example.org");
        university.addFaculty("ФКН", "A-100", "ТОиЗИ", "корпус 1, каб. 101");
        university.addInstitute("ФКН", "ИС", "корпус 1, каб. 102");
        university.addInstitute("ФКН", "ЦТ", "корпус 1, каб. 103");
        university.addInstitute("ФКН", "ИТУ", "корпус 1, каб. 104");
        university.addInstitute("ФКН", "ПиИТ", "корпус 1, каб. 105");
        university.registerResearcher("R-101", "Соломатин Дмитрий Иванович", "r101@example.org",
                "Информационные технологии", "ФКН", "ПиИТ");
        university.registerLecturer("L-102", "Чекмарёв Андрей Игоревич", "l102@example.org",
                "Программная инженерия", "ФКН", "ПиИТ", 310, "Проектирование систем", 4);
        university.registerResearcher("R-103", "Нужных Алексей Васильевич", "r103@example.org",
                "Моделирование систем", "ФКН", "ПиИТ");
        university.createCourse(320, "Архитектура приложений", 2, "L-102");
        university.createProject("Цифровой архив", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 5, 31));
        university.assignParticipation("L-102", "Цифровой архив", 32);
    }

    private void printFacultyDirectory(String facultyName, String instituteName) {
        Faculty faculty = university.findFaculty(facultyName);
        Institute institute = faculty.findInstitute(instituteName);
        System.out.printf("Кафедры на факультете %s:%n%n", faculty.getName());
        for (Institute department : faculty.getInstitutes()) {
            System.out.println(department.getName());
        }
        System.out.println();
        System.out.println();
        System.out.printf("Сотрудники кафедры %s:%n%n", institute.getName());
        for (ResearchAssociate employee : institute.getResearchers()) {
            System.out.println(employee.getName());
        }
    }

    private void console() {
        System.out.println("Введите help для списка команд; exit для выхода.");
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("> ");
                if (!scanner.hasNextLine()) break;
                String input = scanner.nextLine().trim();
                if (input.equals("exit")) break;
                if (input.isEmpty()) continue;
                try {
                    execute(input);
                } catch (IllegalArgumentException | java.time.DateTimeException | IndexOutOfBoundsException error) {
                    System.out.println("Ошибка: " + error.getMessage());
                }
            }
        }
    }

    private void execute(String input) {
        String[] parts = input.split("\\|", -1);
        for (int i = 0; i < parts.length; i++) parts[i] = parts[i].trim();
        switch (parts[0]) {
            case "help" -> printHelp();
            case "list" -> printDirectory();
            case "directory" -> { requireArgs(parts, 3); printFacultyDirectory(parts[1], parts[2]); }
            case "student" -> { requireArgs(parts, 3); university.registerStudent(parts[1],parts[2]); System.out.println("Студент зарегистрирован"); }
            case "enroll" -> { requireArgs(parts, 3); enrollCourse(parts[1], Integer.parseInt(parts[2])); }
            case "notices" -> { requireArgs(parts, 2); university.getLecturerNotices(parts[1]).forEach(System.out::println); }
            case "projects" -> { requireArgs(parts, 1); university.getProjects().forEach(p -> System.out.println(p.getName())); }
            case "courses" -> { requireArgs(parts, 1); university.getCourses().forEach(c -> System.out.println(c.getId() + " | " + c.getName() + " | мест: " + (c.getCapacity()-c.getStudents().size()))); }
            case "admin" -> { requireArgs(parts, 4); university.registerAdministrator(parts[1],parts[2],parts[3]); System.out.println("Сотрудник добавлен"); }
            case "faculty" -> { requireArgs(parts, 5); university.addFaculty(parts[1],parts[2],parts[3],parts[4]); System.out.println("Факультет добавлен"); }
            case "department" -> { requireArgs(parts, 4); university.addInstitute(parts[1],parts[2],parts[3]); System.out.println("Кафедра добавлена"); }
            case "researcher" -> { requireArgs(parts, 7); university.registerResearcher(parts[1],parts[2],parts[3],parts[4],parts[5],parts[6]); System.out.println("Научный сотрудник добавлен"); }
            case "lecturer" -> { requireArgs(parts, 10); university.registerLecturer(parts[1],parts[2],parts[3],parts[4],parts[5],parts[6],Integer.parseInt(parts[7]),parts[8],Double.parseDouble(parts[9])); System.out.println("Преподаватель и курс добавлены"); }
            case "attach" -> { requireArgs(parts, 4); university.attachResearcher(parts[1],parts[2],parts[3]); System.out.println("Кафедра назначена"); }
            case "project" -> { requireArgs(parts, 4); university.createProject(parts[1],LocalDate.parse(parts[2]),LocalDate.parse(parts[3])); System.out.println("Проект добавлен"); }
            case "allocate" -> assignProject(parts);
            case "course" -> { requireArgs(parts, 5); university.createCourse(Integer.parseInt(parts[1]),parts[2],Double.parseDouble(parts[3]),parts[4]); System.out.println("Курс добавлен"); }
            case "teach" -> { requireArgs(parts, 3); university.assignTeaching(Integer.parseInt(parts[1]),parts[2]); System.out.println("Преподаватель назначен"); }
            default -> System.out.println("Неизвестная команда. Введите help.");
        }
    }

    private void enrollCourse(String studentId, int courseId) {
        university.enrollStudent(studentId, courseId);
        System.out.println("Запись на курс подтверждена");
    }

    private void assignProject(String[] parts) {
        requireArgs(parts, 4);
        Participation result = university.assignParticipation(parts[1], parts[2], Integer.parseInt(parts[3]));
        System.out.printf("Участие зарегистрировано: %s / %s / %d ч.%n",
                result.getResearcher().getName(), result.getProject().getName(), result.getHours());
    }

    private static void requireArgs(String[] parts, int count) {
        if (parts.length != count) throw new IllegalArgumentException("Неверное количество параметров; см. help");
    }

    private void printDirectory() {
        System.out.println("\n" + university.getName() + " | сотрудников: " + university.getEmployeeCount());
        for (Faculty faculty : university.getFaculties()) {
            System.out.println("Факультет: " + faculty.getName() + " | декан: " + faculty.getDean().getName());
            for (Institute institute : faculty.getInstitutes()) {
                System.out.println("  Кафедра: " + institute.getName() + " (" + institute.getAddress() + ")");
                for (ResearchAssociate researcher : institute.getResearchers()) {
                    System.out.println("    " + researcher.getName() + " — " + researcher.getFieldOfStudy());
                }
            }
        }
        System.out.println("\nКурсы:");
        for (Course course : university.getCourses()) {
            System.out.printf("  %d | %s | %.1f ч./нед.%n", course.getId(), course.getName(), course.getWeeklyHours());
            for (Lecturer lecturer : course.getLecturers()) System.out.println("    Ведет: " + lecturer.getName());
        }
        System.out.println("\nПроекты:");
        for (Project project : university.getProjects()) {
            System.out.printf("  %s | %s — %s | всего %d ч.%n", project.getName(), project.getStartsOn(), project.getEndsOn(), project.getAllocatedHours());
            for (Participation participation : project.getParticipations()) {
                System.out.printf("    %s: %d ч.%n", participation.getResearcher().getName(), participation.getHours());
            }
        }
    }

    private void printHelp() {
        System.out.println("""
            Разделитель полей: |
            admin|код|имя|email
            faculty|название|код декана|первая кафедра|адрес
            department|факультет|название кафедры|адрес
            researcher|код|имя|email|область|факультет|кафедра
            lecturer|код|имя|email|область|факультет|кафедра|ID курса|курс|часы
            attach|код сотрудника|факультет|кафедра
            project|название|начало YYYY-MM-DD|окончание YYYY-MM-DD
            allocate|код сотрудника|название проекта|часы
            course|ID курса|название|часы в неделю|код преподавателя
            teach|ID курса|код преподавателя
            list
            directory|факультет|кафедра
            student|номер|имя
            courses
            enroll|номер студента|ID курса
            notices|код преподавателя
            projects
            exit
            """);
    }
}
