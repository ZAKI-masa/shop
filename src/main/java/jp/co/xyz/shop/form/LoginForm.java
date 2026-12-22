package jp.co.xyz.shop.form;
import jakarta.validation.constraints.Max;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jp.co.xyz.shop.util.Login;


@Login
public class LoginForm {
	@Max(value = 9999)
	private int userId;
	@NotBlank
	@Size(max = 16)
    @Pattern(regexp = "^[a-zA-Z0-9]+$")
	private String password;
	public int getUserId() {
		return userId;
	}
	public void setUserId(int userId) {
		this.userId = userId;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	

}
