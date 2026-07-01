package com.ruiyi.mapper;

import com.ruiyi.domain.Product;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface ProductMapper {

    @Select("select * from product order by create_time desc")
    List<Product> selectAll();

    @Insert("insert into product (name, category, price, stock, description, create_time) " +
            "values (#{name}, #{category}, #{price}, #{stock}, #{description}, NOW())")
    int insert(Product product);

    @Update("update product set name=#{name}, category=#{category}, price=#{price}, " +
            "stock=#{stock}, description=#{description} where id=#{id}")
    int update(Product product);

    @Delete("delete from product where id=#{id}")
    int delete(Long id);

    @Select("select count(*) from product where name=#{name}")
    int selectByName(String name);
}
