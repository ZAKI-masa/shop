package jp.co.xyz.shop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.validation.BindingResult;
import jakarta.validation.Valid;
import jp.co.xyz.shop.form.LoginForm;
import jakarta.servlet.http.HttpSession;

@Controller
public class SessionController {
	
	@GetMapping("/login")
	public String login(@ModelAttribute LoginForm login) {
		return "session/login";
	}
	
	@PostMapping("/login")
	public String doLogin(@Valid @ModelAttribute LoginForm form,BindingResult result, HttpSession session) {
		//resultを取得しない場合は自動でspringがバリデーションエラーをクライアントに返す。それをもっと親切に！
		if(result.hasErrors()) {
			return login(form);//エラーメッセージや入力値を消さない
		}
		if(form.getUserId()==1001) {
			//セッションにuserIdをせっと
			session.setAttribute("userId",form.getUserId());
			return "redirect:/";
		} else {
			return "session/login";
		}
	}
	
	@GetMapping("/logout")
	public String logout(HttpSession session) {
		session.invalidate();
		return "redirect:/";
	}

}
