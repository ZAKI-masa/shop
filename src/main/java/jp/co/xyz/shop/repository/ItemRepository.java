package jp.co.xyz.shop.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jp.co.xyz.shop.entity.Item;

public interface ItemRepository extends JpaRepository<Item, Integer> {

	Page<Item> findAllByOrderByIdAsc(Pageable pageable);

	Page<Item> findByNameContainingOrderByIdAsc(String name, Pageable pageable);

	Page<Item> findByCategoryIdOrderByIdAsc(Integer categoryId, Pageable pageable);

	Page<Item> findByNameContainingAndCategoryIdOrderByIdAsc(String name, Integer categoryId, Pageable pageable);

	List<Item> findByPrice(Integer price);
	List<Item> findByNameAndPrice(String name,Integer price);
	
	List<Item> findByNameLike(String name);
	
	@Query("SELECT i FROM Item i INNER JOIN i.category c WHERE i.id = :id")
	public Item findItemInnerJoin(@Param("id") Integer id);

}
