package jp.co.xyz.shop.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import jp.co.xyz.shop.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Integer> {

}
