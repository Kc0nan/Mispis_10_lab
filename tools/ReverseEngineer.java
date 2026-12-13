import java.lang.reflect.*;
import java.util.*;
import java.util.stream.Collectors;

/** Reads the actual compiled class signatures, not the original UML model. */
public class ReverseEngineer {
    private static String type(Type t) {
        return t.getTypeName().replace("java.lang.", "").replace("java.util.", "").replace("java.time.", "").replace("university.", "");
    }
    private static String access(int m) {
        return Modifier.isPublic(m) ? "+" : Modifier.isProtected(m) ? "#" : Modifier.isPrivate(m) ? "-" : "~";
    }
    private static String flags(int m) { return Modifier.isStatic(m) ? "static " : ""; }
    private static String params(Executable executable) {
        return Arrays.stream(executable.getGenericParameterTypes()).map(ReverseEngineer::type).collect(Collectors.joining(", "));
    }
    public static void main(String[] args) throws Exception {
        for (String name : args) {
            Class<?> cls = Class.forName("university." + name);
            System.out.printf("C\t%s\t%s\t%s%n", name, Modifier.isAbstract(cls.getModifiers()) ? "abstract" : "", cls.getSuperclass() == Object.class ? "" : cls.getSuperclass().getSimpleName());
            for (Field f : cls.getDeclaredFields()) {
                if (!f.isSynthetic()) System.out.printf("F\t%s\t%s\t%s%n", name, access(f.getModifiers()) + flags(f.getModifiers()) + f.getName(), type(f.getGenericType()));
            }
            Arrays.stream(cls.getDeclaredConstructors()).filter(c -> !c.isSynthetic()).forEach(c ->
                System.out.printf("M\t%s\t%s(%s)\t%n", name, access(c.getModifiers()) + cls.getSimpleName(), params(c)));
            Arrays.stream(cls.getDeclaredMethods()).filter(m -> !m.isSynthetic()).sorted(Comparator.comparing(Method::getName)).forEach(m ->
                System.out.printf("M\t%s\t%s(%s)\t%s%n", name, access(m.getModifiers()) + flags(m.getModifiers()) + m.getName(), params(m), type(m.getGenericReturnType())));
        }
    }
}
