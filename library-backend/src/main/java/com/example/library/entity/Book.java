package com.example.library.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 图书（业务实体）
 * 一个分类(category)下有多本图书 → 一对多
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("book")
public class Book extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String isbn;

    private String title;

    private String author;

    private String publisher;

    /** 所属分类 id */
    private Long categoryId;

    /** 馆藏总数 */
    private Integer totalStock;

    /** 可借库存 */
    private Integer availableStock;

    private BigDecimal price;

    private String description;

    private String coverUrl;

    /** 状态：1 在架，0 下架 */
    private Integer status;

    @TableLogic
    private Integer deleted;
}
