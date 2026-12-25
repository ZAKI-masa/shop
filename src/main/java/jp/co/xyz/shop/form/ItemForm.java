package jp.co.xyz.shop.form;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ItemForm {
	private int id;

	@NotBlank(message = "商品名を入力してください。")
	@Size(max = 100, message = "商品名は100文字以内で入力してください。")
	private String name;

	@NotNull(message = "価格を入力してください。")
	@Min(value = 0, message = "価格は0円以上で入力してください。")
	@Max(value = 9999999, message = "価格は9999999円以下で入力してください。")
	private Integer price;

	@NotNull(message = "カテゴリを選択してください。")
	private Integer categoryId;

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Integer getPrice() {
		return price;
	}

	public void setPrice(Integer price) {
		this.price = price;
	}

	public Integer getCategoryId() {
		return categoryId;
	}

	public void setCategoryId(Integer categoryId) {
		this.categoryId = categoryId;
	}
}
