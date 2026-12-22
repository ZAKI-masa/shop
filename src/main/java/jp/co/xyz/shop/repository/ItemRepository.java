package jp.co.xyz.shop.repository;
import java.util.List;


import org.springframework.data.jpa.repository.JpaRepository;
import jp.co.xyz.shop.entity.Item;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ItemRepository extends JpaRepository<Item, Integer> {
	
	List<Item> findByPrice(Integer price);
	List<Item> findByNameAndPrice(String name,Integer price);
	
	List<Item> findByNameLike(String name);
	
	@Query("SELECT i FROM Item i INNER JOIN i.category c WHERE i.id = :id")
	public Item findItemInnerJoin(@Param("id") Integer id);

}
