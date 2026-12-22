package jp.co.xyz.shop.util;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Target({ java.lang.annotation.ElementType.TYPE, java.lang.annotation.ElementType.ANNOTATION_TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(validatedBy = { LoginValidator.class })
public @interface Login {  

    String message() default "ユーザID、もしくはパスワードが間違っています。";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    String fieldUserId() default "userId";

    String fieldPassword() default "password";  
}