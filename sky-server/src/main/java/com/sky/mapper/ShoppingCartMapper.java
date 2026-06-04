package com.sky.mapper;

import com.sky.entity.ShoppingCart;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ShoppingCartMapper {


    /**
     * 查询
     */
    List<ShoppingCart> list(ShoppingCart shoppingCart);

    /**
     * 购物车插入
     * @param shoppingCart
     */
    @Insert("INSERT INTO shopping_cart(name, image, user_id, dish_id, setmeal_id, dish_flavor, number, amount, create_time) " +
            "VALUES (#{name}, #{image}, #{userId}, #{dishId}, #{setmealId}, #{dishFlavor}, #{number}, #{amount}, #{createTime})")
    void insert(ShoppingCart shoppingCart);

    /**
     * 更新
     * @param item
     */
    @Update("UPDATE shopping_cart set number = #{number} where id = #{id}")
    void updateNumberById(ShoppingCart item);

    /**
     *
     * @param userId
     * @return
     */
    @Select("SELECT * from shopping_cart where user_id = #{userId}")
    List<ShoppingCart> listAllByUserId(Long userId);

    /**
     * 清空购物车
     */
    @Delete("DELETE from shopping_cart where user_id = #{userId}")
    void clean(Long userId);

    /**
     * 根据id删除购物车物品
     * @param userId
     */
    @Delete("DELETE from shopping_cart where user_id = #{userId}")
    void deleteById(Long userId);
}
