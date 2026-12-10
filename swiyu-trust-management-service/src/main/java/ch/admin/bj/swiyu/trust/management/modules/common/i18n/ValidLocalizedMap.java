package ch.admin.bj.swiyu.trust.management.modules.common.i18n;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ValidLocalizedMapValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidLocalizedMap {
    String message() default "Map contains invalid locale key(s)";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
