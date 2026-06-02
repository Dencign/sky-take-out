package com.sky.mapper;

import com.sky.annotaion.AutoFill;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Mapper
public interface DishMapper {

    /**
     * 根据分类id查询菜品数量
     * @param categoryId
     * @return
     */
    @Select("select count(id) from dish where category_id = #{categoryId}")
    Integer countByCategoryId(Long categoryId);

    /**
     * 插入菜品
     * @param dish
     */
    @AutoFill(OperationType.INSERT)
    void insert(Dish dish);

    /**
     * 菜品分页查询
     * @return
     */
    List<DishVO> listAll(DishPageQueryDTO dishPageQueryDTO);

    /**
     * 根据id查询菜品全部信息
     * @param id 菜品id
     * @return
     */
    @Select("SELECT d.*, c.name as categoryName from dish d left join category c on d.category_id = c.id where d.id = #{id}")
    DishVO findById(Long id);

    /**
     * 单独查询菜品信息
     * @param id
     * @return
     */
    @Select("SELECT * from dish where id = #{id}")
    Dish getById(Long id);

    /**
     * 菜品批量删除
     * @param ids
     */
    void deleteBatch(List<Long> ids);

    /**
     * 修改菜品
     * @param dish
     */
    @AutoFill(OperationType.UPDATE)
    void update(Dish dish);

    /**
     * 动态条件查询菜品
     * @param dish
     * @return
    */
    List<Dish> list(Dish dish);

    /**
     * 通过套餐id查询
     * @param setmealId
     * @return
     */
    @Select("select a.* from dish a left join setmeal_dish b on a.id = b.dish_id where b.setmeal_id = #{setmealId}")
    List<Dish> getBySetmealId(Long setmealId);
}
