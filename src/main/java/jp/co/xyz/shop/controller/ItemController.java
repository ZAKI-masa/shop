package jp.co.xyz.shop.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jp.co.xyz.shop.entity.Category;
import jp.co.xyz.shop.entity.Item;
import jp.co.xyz.shop.form.ItemForm;
import jp.co.xyz.shop.repository.CategoryRepository;
import jp.co.xyz.shop.repository.ItemRepository;

@Controller
public class ItemController {
	private final ItemRepository repository;
	private final CategoryRepository categoryRepository;

	public ItemController(ItemRepository repository, CategoryRepository categoryRepository) {
		this.repository = repository;
		this.categoryRepository = categoryRepository;
	}

	@GetMapping("/items")
	public String showItems(
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false) Integer categoryId,
			Pageable pageable,
			Model model) {
		String trimmedKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
		Page<Item> pages;
		if (trimmedKeyword != null && categoryId != null) {
			pages = repository.findByNameContainingAndCategoryIdOrderByIdAsc(trimmedKeyword, categoryId, pageable);
		} else if (trimmedKeyword != null) {
			pages = repository.findByNameContainingOrderByIdAsc(trimmedKeyword, pageable);
		} else if (categoryId != null) {
			pages = repository.findByCategoryIdOrderByIdAsc(categoryId, pageable);
		} else {
			pages = repository.findAllByOrderByIdAsc(pageable);
		}
		model.addAttribute("pages", pages);
		model.addAttribute("items", pages.getContent());
		model.addAttribute("categories", categoryRepository.findAll());
		model.addAttribute("keyword", trimmedKeyword != null ? trimmedKeyword : "");
		model.addAttribute("categoryId", categoryId);
		return "items/item_paging_list";
	}

	@GetMapping("/items/{id}")
	public String showItem(@PathVariable Integer id, Model model, HttpServletResponse response) {
		Item item = repository.findById(id).orElse(null);
		if (item == null) {
			response.setStatus(HttpServletResponse.SC_NOT_FOUND);
			return "items/not_found";
		}
		model.addAttribute("item", item);
		return "items/item";
	}

	@GetMapping("/items/new")
	public String createInput(Model model) {
		if (!model.containsAttribute("itemForm")) {
			model.addAttribute("itemForm", new ItemForm());
		}
		model.addAttribute("categories", categoryRepository.findAll());
		return "items/create_input";
	}

	@PostMapping("/items")
	public String createComplete(
			@Valid @ModelAttribute("itemForm") ItemForm form,
			BindingResult result,
			RedirectAttributes redirectAttributes) {
		Category category = null;
		if (form.getCategoryId() != null) {
			category = categoryRepository.findById(form.getCategoryId()).orElse(null);
			if (category == null) {
				result.rejectValue("categoryId", "invalid.category", "選択されたカテゴリが見つかりません。");
			}
		}
		if (result.hasErrors()) {
			redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.itemForm", result);
			redirectAttributes.addFlashAttribute("itemForm", form);
			return "redirect:/items/new";
		}

		Item item = new Item();
		item.setName(form.getName().trim());
		item.setPrice(form.getPrice());
		item.setCategory(category);
		repository.save(item);
		redirectAttributes.addFlashAttribute("successMessage", "商品「" + item.getName() + "」を登録しました。");
		return "redirect:/items/" + item.getId();
	}

	@GetMapping("/items/{id}/edit")
	public String updateInput(@PathVariable Integer id, Model model, HttpServletResponse response) {
		Item item = repository.findById(id).orElse(null);
		if (item == null) {
			response.setStatus(HttpServletResponse.SC_NOT_FOUND);
			return "items/not_found";
		}
		if (!model.containsAttribute("itemForm")) {
			ItemForm form = new ItemForm();
			form.setId(item.getId());
			form.setName(item.getName());
			form.setPrice(item.getPrice());
			if (item.getCategory() != null) {
				form.setCategoryId(item.getCategory().getId());
			}
			model.addAttribute("itemForm", form);
		}
		model.addAttribute("itemId", item.getId());
		model.addAttribute("categories", categoryRepository.findAll());
		return "items/update_input";
	}

	@PostMapping("/items/{id}/update")
	public String updateComplete(
			@PathVariable Integer id,
			@Valid @ModelAttribute("itemForm") ItemForm form,
			BindingResult result,
			RedirectAttributes redirectAttributes,
			HttpServletResponse response) {
		Item item = repository.findById(id).orElse(null);
		if (item == null) {
			response.setStatus(HttpServletResponse.SC_NOT_FOUND);
			return "items/not_found";
		}

		Category category = null;
		if (form.getCategoryId() != null) {
			category = categoryRepository.findById(form.getCategoryId()).orElse(null);
			if (category == null) {
				result.rejectValue("categoryId", "invalid.category", "選択されたカテゴリが見つかりません。");
			}
		}
		if (result.hasErrors()) {
			redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.itemForm", result);
			redirectAttributes.addFlashAttribute("itemForm", form);
			return "redirect:/items/" + id + "/edit";
		}

		item.setName(form.getName().trim());
		item.setPrice(form.getPrice());
		item.setCategory(category);
		repository.save(item);
		redirectAttributes.addFlashAttribute("successMessage", "商品「" + item.getName() + "」を更新しました。");
		return "redirect:/items/" + item.getId();
	}

	@PostMapping("/items/{id}/delete")
	public String deleteComplete(
			@PathVariable Integer id,
			RedirectAttributes redirectAttributes,
			HttpServletResponse response) {
		Item item = repository.findById(id).orElse(null);
		if (item == null) {
			response.setStatus(HttpServletResponse.SC_NOT_FOUND);
			return "items/not_found";
		}
		String deletedName = item.getName();
		repository.delete(item);
		redirectAttributes.addFlashAttribute("successMessage", "商品「" + deletedName + "」を削除しました。");
		return "redirect:/items";
	}
}
