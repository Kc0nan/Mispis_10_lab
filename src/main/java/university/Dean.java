// Generated from model/domain.json by tools/generate.py.
package university;


public class Dean {
    private final Employee employee;

    public Dean(Employee employee) {
        this.employee = java.util.Objects.requireNonNull(employee);
    }

    public Employee getEmployee() {
        return employee;
    }
}
