package jp.co.xyz.shop.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import jp.co.xyz.shop.entity.Item;

public interface ItemRepository extends JpaRepository<Item, Integer> {

	Page<Item> findAllByOrderByIdAsc(Pageable pageable);

	Page<Item> findByNameContainingOrderByIdAsc(String name, Pageable pageable);

	Page<Item> findByCategoryIdOrderByIdAsc(Integer categoryId, Pageable pageable);

	Page<Item> findByNameContainingAndCategoryIdOrderByIdAsc(String name, Integer categoryId, Pageable pageable);

}
