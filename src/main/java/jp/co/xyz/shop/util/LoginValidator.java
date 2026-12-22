package jp.co.xyz.shop.util;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;

public class LoginValidator implements ConstraintValidator<Login, Object> {

    private String userId;

    private String password;

    @Override
    public void initialize(Login annotation) {

        this.userId = annotation.fieldUserId();
        this.password = annotation.fieldPassword();
    }

    public boolean isValid(Object value, ConstraintValidatorContext context) {

        BeanWrapper beanWrapper = new BeanWrapperImpl(value);

        Integer userId = (Integer) beanWrapper.getPropertyValue(this.userId);
        String password = (String) beanWrapper.getPropertyValue(this.password);

        if (Integer.valueOf(1001).equals(userId) && "abc123".equals(password)) {

            return true;
        } else {

            return false;
        }
    }
} 