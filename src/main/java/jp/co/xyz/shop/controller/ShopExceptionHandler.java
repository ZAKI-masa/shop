package jp.co.xyz.shop.controller;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import jakarta.servlet.http.HttpServletResponse;

@ControllerAdvice
public class ShopExceptionHandler {

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public String handleTypeMismatch(HttpServletResponse response) {
		response.setStatus(HttpServletResponse.SC_NOT_FOUND);
		return "error/404";
	}
}
