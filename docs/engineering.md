# Текстовый анализ и соответствие реализации

### Текстовый анализ

| Фрагмент предметной области | Класс | Атрибуты |
|---|---|---|
| Университет, численность | University | name; численность вычисляется |
| Факультет | Faculty | name, dean |
| Декан | Dean | employee — роль существующего сотрудника |
| Студент | Student | id, name, courses |
| Кафедра, адрес | Institute | name, address |
| Сотрудник | Employee (abstract) | id — социальный код, name, email |
| Научный персонал | ResearchAssociate | fieldOfStudy |
| Административный персонал | AdministrativeEmployee | унаследованные поля |
| Преподаватель | Lecturer | courses |
| Учебный курс | Course | id, name, weeklyHours, capacity, students |
| Научный проект | Project | name, startsOn, endsOn |
| Участие в проекте | Participation | researcher, project, hours |

### Отношения

- Композиция: университет и факультеты, факультет и кафедры, университет и проекты/курсы, проект и записи участия.
- Агрегация: университет и сотрудники.
- Обобщение: AdministrativeEmployee и ResearchAssociate наследуют Employee; Lecturer наследует ResearchAssociate.
- Ассоциация: факультет владеет объектом роли Dean, который ссылается на сотрудника (сотрудник может руководить не более чем одним факультетом); научный сотрудник прикреплен минимум к одной кафедре; преподаватели связаны с курсами; участие связывает научного сотрудника с проектом и хранит часы. У курса есть до 30 студентов, студент может участвовать в нескольких курсах. Студент и курс связаны двусторонне.

Новая кафедра или новый проект могут еще не иметь назначенных сотрудников. Множества хранятся в коллекциях, численность не дублируется отдельным счетчиком. Связи поддерживаются через операции University, без публичного изменения коллекций. Проект не предполагает хранение данных между запусками.

### Соответствие прецедентов коду

| UC | Команды | Методы |
|---|---|---|
| 1 — регистрация сотрудника | admin, researcher, lecturer | University.registerAdministrator, registerResearcher, registerLecturer |
| 2 — факультет | faculty | University.addFaculty |
| 3 — кафедра | department | University.addInstitute |
| 4 — прикрепление | attach | University.attachResearcher |
| 5 — студент | student | University.registerStudent |
| 6 — справочник | list, directory | Main.printDirectory, printFacultyDirectory |
| 7 — проект | project | University.createProject |
| 8 — участие | allocate | University.assignParticipation |
| 9 — просмотр проектов | projects | University.getProjects |
| 10 — создание курса | course | University.createCourse |
| 11 — назначение преподавателя | teach | University.assignTeaching |
| 12 — уведомления | notices | University.getLecturerNotices, Lecturer.getEnrollmentNotices |
| 13 — просмотр курсов | courses | University.getCourses, Course.getStudents, getCapacity |
| 14 — запись | enroll | Main.enrollCourse, University.enrollStudent, Course.enroll, Student.attachCourse, Lecturer.notifyEnrollment |

### Прямой и обратный инжиниринг

Используется средство UML-моделирования PlantUML (альтернатива Visual Paradigm, разрешенная в задании) вместе с моделью JSON и собственными генераторами; для SVG-превью — Graphviz и скрипт отрисовки. В исходной модели определены структурные элементы, сигнатуры и реализации операций.

```bash
python3 tools/design.py       # исходная UML-модель
python3 tools/generate.py     # 12 классов предметной области из модели
bash run.sh --test           # компиляция и тесты
python3 tools/reverse.py      # рефлексия скомпилированных .class → UML
python3 tools/render_behavior.py
```

Main реализует консольный ввод/вывод вручную. Обратная модель построена на основании реально скомпилированных классов: отражаются имена, поля, методы, конструкторы, суперклассы и видимость. Типы связей и кратности уточняются из модели и проверяются по отраженным полям, так как коллекция Java не кодирует UML-кратность. Полный список сигнатур — [class-members.tsv](../diagrams/class-members.tsv).


