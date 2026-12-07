package jez04.structure.test;

import cz.vsb.fei.kelvin.unittest.ClassExist;
import cz.vsb.fei.kelvin.unittest.HasClassAnnotation;
import cz.vsb.fei.kelvin.unittest.HasMethodWithAnnotation;
import cz.vsb.fei.kelvin.unittest.SrcContains;
import cz.vsb.fei.kelvin.unittest.StructureCountableResultMatcher;
import cz.vsb.fei.kelvin.unittest.StructureHelper;
import cz.vsb.fei.kelvin.unittest.StructureMatcher;
import org.hamcrest.Matcher;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import java.lang.annotation.Annotation;

import static org.hamcrest.MatcherAssert.assertThat;

class ClassStructureTest {
    StructureHelper helper = StructureHelper.getInstance(ClassStructureTest.class);

    @Test
    void annotationSecuredTest() {
        assertThat(ClassStructureTest.class, new ClassExist(".*Secur.{0,5}").useRegExp(true));
    }

    @Test
    void annotationSecuredIsAnnotationTest() throws ClassNotFoundException {
        Class<?> secured = helper.getClassRegexp(".*Secur.{0,5}");
        System.out.println("Secured class: " + secured.getName());
        Assertions.assertTrue(secured.isAnnotation(), "Class Secured is not anotation");
    }
    @Test
    void annotationRoleTest() {
        assertThat(ClassStructureTest.class, new ClassExist(".*Rol.{0,5}").useRegExp(true));
    }

    @Test
    void annotationRoleIsAnnotationTest() throws ClassNotFoundException {
        Class<?> role = helper.getClassRegexp(".*Rol.{0,5}");
        System.out.println("Secured class: " + role.getName());
        Assertions.assertTrue(role.isAnnotation(), "Class Secured is not anotation");
    }

    @Test
    void useRoleInInterceptorTest() throws ClassNotFoundException {
        Class<?> role = helper.getClassRegexp(".*Secu.*Inter.*");
        assertThat(role, new SrcContains("\\.getAnnotation\\("));
    }

    @Test
    void usageSecuredTest() {
        long count = getCount(new HasMethodWithAnnotation(".*Secur.{0,5}").matchType(StructureMatcher.StringMatchType.REGEXP));
        System.out.println(String.format("Total count: %d", count));
        assertThat(count, Matchers.greaterThanOrEqualTo(1L));
    }

    @Test
    void interceptorTest() throws ClassNotFoundException {
        Class<? extends Annotation> interceptor = (Class<? extends Annotation>)Class.forName("jakarta.interceptor.Interceptor");
        long count = getCount(new HasClassAnnotation(interceptor));
        System.out.println(String.format("Total count: %d", count));
        assertThat(count, Matchers.greaterThanOrEqualTo(1L));
    }

    private long getCount(Matcher<Class<?>> matcher) {
        long count = 0;
        for (Class<?> clazz : helper.getAllNonInnerClazzes()) {
            String resultLogString;
            if (matcher.matches(clazz)) {
                count += 1;
                resultLogString = "✅";
            } else {
                resultLogString = "❌";
            }
            System.out.println(String.format("%s: %s", clazz.getCanonicalName(), resultLogString));
        }
        return count;
    }

    private<T> long getCount(StructureCountableResultMatcher<Class<?>>  matcher) {
        long count = 0;
        for (Class<?> clazz : helper.getAllNonInnerClazzes()) {
            String resultLogString;
            if (matcher.matches(clazz)) {
                resultLogString = "✅";
            } else {
                resultLogString = "❌";
            }
            count += matcher.countOfFoundResults();
            System.out.println(String.format("%s: %s (%d)", clazz.getCanonicalName(), resultLogString, matcher.countOfFoundResults()));
        }
        return count;
    }

}

