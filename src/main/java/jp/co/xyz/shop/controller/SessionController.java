package jp.co.xyz.shop.controller;

import org.springframework.stereotype.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import jp.co.xyz.shop.form.LoginForm;
import jakarta.servlet.http.HttpSession;

@Controller
public class SessionController {
	
	@GetMapping("/login")
	public String login() {
		return "session/login";
	}
	
	@PostMapping("/login")
	public String doLogin(LoginForm form,HttpSession session) {
		if(form.getUserId() == 1001) {
			session.setAttribute("userId", form.getUserId());
			return "redirect:/";
		}else {
			return "session/login";
		}
	}
	
	@GetMapping("/logout")
	public String logout(HttpSession session) {
		session.invalidate();
		return "redirect:/";
	}

}
