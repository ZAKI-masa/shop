package jp.co.xyz.shop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.validation.BindingResult;
import jakarta.validation.Valid;
import jp.co.xyz.shop.form.LoginForm;
import jakarta.servlet.http.HttpSession;

@Controller
public class SessionController {
	
	@GetMapping("/login")
	public String login(Model model) {
		if(!model.containsAttribute("loginForm")) {
			model.addAttribute("loginForm",new LoginForm());
		}
		return "session/login";
	}
	
	@PostMapping("/login")
	public String doLogin(@Valid @ModelAttribute LoginForm form,BindingResult result, HttpSession session,
			RedirectAttributes redirectAttributes) {
		//resultを取得しない場合は自動でspringがバリデーションエラーをクライアントに返す。それをもっと親切に！
		if(result.hasErrors()) {
			// 入力チェック結果の情報をフラッシュスコープに保存
			redirectAttributes.addFlashAttribute(
					"org.springframework.validation.BindingResult.loginForm",result);
			//Formクラスの情報をフラッシュスコープに保存
			redirectAttributes.addFlashAttribute("loginForm",form);
			
			return "redirect:/login";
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
	public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
		session.invalidate();
		redirectAttributes.addFlashAttribute("successMessage", "ログアウトしました。");
		return "redirect:/login";
	}

}
