package cz.vsb.fei.jat.security;

import cz.vsb.fei.jat.controllers.LoginController;
import jakarta.annotation.Priority;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.PhaseId;
import jakarta.inject.Inject;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Secure
@Interceptor
@Priority(Interceptor.Priority.APPLICATION)
public class SecureInterceptor implements Serializable {

    @Inject
    private LoginController loginController;

    @AroundInvoke
    public Object checkSecurity(InvocationContext context)
        throws Exception {
        System.out.println("Invoking: " +
            context.getMethod().getName()+" User: " + loginController.getLoggedUser());

        SecurityException violation = checkAuthorization(context);
        if (violation == null) {
            return context.proceed();
        }

        log.warn(violation.getMessage(), violation);

        FacesContext facesContext = FacesContext.getCurrentInstance();
        if (facesContext != null) {
            facesContext.addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, violation.getMessage(), violation.getMessage()));
        }

        // Only a command invocation (INVOKE_APPLICATION) is safe to abort with an exception -
        // at that point nothing has been rendered yet. If the method got called from an EL
        // value expression during an earlier/later phase (eg. a getter evaluated while
        // rendering a table), the response may already be partially written/committed, so
        // instead of throwing we just skip the call and hand back a harmless default value.
        if (facesContext == null || facesContext.getCurrentPhaseId() == PhaseId.INVOKE_APPLICATION) {
            throw violation;
        }

        return getDefaultValue(context.getMethod().getReturnType());
    }

    private SecurityException checkAuthorization(InvocationContext context) {
        if (loginController.getLoggedUser() == null) {
            return new SecurityException("User is not logged in");
        }

        Roles roles = context.getMethod().getAnnotation(Roles.class);
        if (roles == null) {
            roles = context.getTarget().getClass().getAnnotation(Roles.class);
        }

        if (roles != null && roles.value().length > 0
            && !Arrays.asList(roles.value()).contains(loginController.getRole())) {
            return new SecurityException("User with role " + loginController.getRole()
                + " is not allowed to invoke " + context.getMethod().getName());
        }

        return null;
    }

    private static Object getDefaultValue(Class<?> returnType) {
        if (returnType == void.class || returnType == Void.class) {
            return null;
        }
        if (returnType == boolean.class) {
            return Boolean.FALSE;
        }
        if (returnType == byte.class) {
            return (byte) 0;
        }
        if (returnType == short.class) {
            return (short) 0;
        }
        if (returnType == int.class) {
            return 0;
        }
        if (returnType == long.class) {
            return 0L;
        }
        if (returnType == float.class) {
            return 0f;
        }
        if (returnType == double.class) {
            return 0d;
        }
        if (returnType == char.class) {
            return '\u0000';
        }
        if (List.class.isAssignableFrom(returnType)) {
            return Collections.emptyList();
        }
        if (Set.class.isAssignableFrom(returnType)) {
            return Collections.emptySet();
        }
        if (Map.class.isAssignableFrom(returnType)) {
            return Collections.emptyMap();
        }
        return null;
    }

}
