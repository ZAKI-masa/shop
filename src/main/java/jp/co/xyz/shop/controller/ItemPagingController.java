package jp.co.xyz.shop.controller;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jp.co.xyz.shop.entity.Item;
import jp.co.xyz.shop.repository.ItemRepository;

@Controller
public class ItemPagingController {
	
	private ItemRepository repository;
	
	public ItemPagingController(ItemRepository repository) {
		this.repository = repository;
	}
	
	@GetMapping("/items/findAllPaging")
	public String showItemPagingList(Model model, Pageable pageable){
		
		Page<Item> pages = repository.findAll(pageable);
		
		List<Item> items = pages.getContent();
		
		model.addAttribute("pages" , pages);
		model.addAttribute("items" , items);
		
		return "items/item_paging_list";
		
	}

}
