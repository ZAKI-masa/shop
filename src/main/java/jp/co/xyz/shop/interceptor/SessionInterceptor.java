package jp.co.xyz.shop.interceptor;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpSession;

@Aspect
@Component
public class SessionInterceptor {
	
	private final HttpSession session; // ← HttpSession を追加

    public SessionInterceptor(HttpSession session) {
        this.session = session;
    }
	
    //adviceはprintMessage , JoinPointは@Before PointCutはBeforeの引数の記述形式
	@Before("execution(* jp.co.xyz.shop.controller.*.*(..))&&" + 
			"@annotation(org.springframework.web.bind.annotation.PostMapping)")
	public void printMessage(JoinPoint joinPoint) {
		Integer userId = (Integer) session.getAttribute("userId");
		System.out.println(userId);
	}
}
