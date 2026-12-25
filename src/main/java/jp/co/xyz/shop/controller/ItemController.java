package jp.co.xyz.shop.controller;

import org.springframework.stereotype.Controller;


import java.util.List;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jp.co.xyz.shop.entity.Category;
import jp.co.xyz.shop.entity.Item;
import jp.co.xyz.shop.form.ItemForm;
import jp.co.xyz.shop.repository.CategoryRepository;
import jp.co.xyz.shop.repository.ItemRepository;


@Controller
public class ItemController {
	private final ItemRepository repository;
	private final CategoryRepository categoryRepository;
	private final EntityManager entityManager;
	
	//コンストラクタインジェクション
	public ItemController(ItemRepository repository,CategoryRepository categoryRepository,EntityManager entityManager) {
		this.repository = repository;
		this.categoryRepository = categoryRepository;
		this.entityManager = entityManager;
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

	@GetMapping("/items/findAll")
	public String showItemList(Model model) {
		model.addAttribute("items",repository.findAll());
		return "items/item_list";
	}

	@GetMapping("/items/getOne/{id}")
	public String showItem(@PathVariable int id,Model model) {
		model.addAttribute("item",repository.getReferenceById(id));
		return "items/item";
	}
	
	@GetMapping("/items/findByPrice/{price}")
	public String showItemListByPrice(Model model,@PathVariable int price) {
		model.addAttribute("items",repository.findByPrice(price));
		return "items/item_list";
	}
	
	@GetMapping("/items/findByNameAndPrice/{name}/{price}")
	public String showItemListfindByNameAndPrice(
					@PathVariable String name,@PathVariable int price,Model model) {
		model.addAttribute("items",repository.findByNameAndPrice(name, price));
		return "items/item_list";
	}
	
	@GetMapping("/items/findByNameLike/{name}")
	public String showItemListByNameLike(@PathVariable String name,Model model) {
		model.addAttribute("items", repository.findByNameLike("%"+name+"%"));
		return "items/item_list";
	}
	
	@GetMapping("/items/create/input")
	public String createInput(Model model) {
		model.addAttribute("categories",categoryRepository.findAll());
		return "items/create_input";	
	}
	@PostMapping("/items/create/complete")
	public String createComplete(ItemForm form) {
		Item item = new Item();
		item.setName(form.getName());
		item.setPrice(form.getPrice());
		 // 追加：番号でカテゴリを探してセットする
		Category category = categoryRepository.findById(form.getCategoryId()).orElse(null);
		if(category == null){
			return "redirect:/items/create/input";
		}
		item.setCategory(category);
		repository.save(item);
		return "redirect:/items/getOne/" + item.getId();
		
	}
	
	@GetMapping("/items/update/input/{id}")
	public String updateInput(@PathVariable int id,Model model) {
		model.addAttribute("item",repository.getReferenceById(id));
		return "items/update_input";
	}
	
	@PostMapping("/items/update/complete/{id}")
	public String updateComplete(ItemForm form , @PathVariable int id) {
		Item item = repository.getReferenceById(id);
		item.setName(form.getName());
		item.setPrice(form.getPrice());
		repository.save(item);
		return "redirect:/items/getOne/" + item.getId();
	}
	
	@GetMapping("/items/delete/input")
	public String deleteInput() {
		return "items/delete_input";
	}
	
	@PostMapping("/items/delete/complete")
	public String deleteComplete(ItemForm form) {
		repository.deleteById(form.getId());
		return "redirect:/items/findAll";
	}
	
	@GetMapping("/items/findItemAndCategory")
	public String showItemAndCategoryList(Model model) {
		model.addAttribute("items",repository.findAll());
		return "items/item_category_list";
	}
	
	@GetMapping("/items/searchWithNamedQuery/{id}")
    public String searchWithNamedQuery(@PathVariable int id, Model model) {
        Query query = entityManager.createNamedQuery("findByIdNamedQuery");
        query.setParameter("id", id);
        List<Item> items = autoCast(query.getResultList());
        model.addAttribute("items", items);
        return "items/item_category_list";
    }
	
	// 戻り値の型に合わせてキャスト
    @SuppressWarnings("unchecked")
    public static <T> T autoCast(Object obj) {
        T castObj = (T) obj;
        return castObj;
    }
    
    @GetMapping("/items/searchWithQuery/{id}")
    public String searchWithQuery(@PathVariable int id,Model model) {
    	model.addAttribute("items",repository.findItemInnerJoin(id));
    	return "items/item_category_list";
    }




}
