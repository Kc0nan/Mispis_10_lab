// Generated from model/domain.json by tools/generate.py.
package university;


public abstract class Employee {
    private final String id;
    private final String name;
    private final String email;

    protected Employee(String id, String name, String email) {
        this.id = requireText(id, "Социальный код");
        this.name = requireText(name, "Имя");
        this.email = requireText(email, "Email");
        if (!email.contains("@")) throw new IllegalArgumentException("Некорректный email");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    static String requireText(String value, String label) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(label + ": пустое значение");
        return value.trim();
    }
}
