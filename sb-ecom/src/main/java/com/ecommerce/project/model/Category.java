package com.ecommerce.project.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity(name = "categories")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Category {    // @Entity annotation helps us to create table of category in DB

    // This class is a model which defines the structure of a category more like a POJO class
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long categoryId;    //@Id will make the categoryId as key in table


    @NotBlank
    @Size(min = 5, message = "category name must contain atleast 5 characters")
    private String categoryName;

    @OneToMany(mappedBy = "category" , cascade = CascadeType.ALL)
    private List<Product> products;

    // Now we are using lombok annotations which will help us in setting the constructor and getter and setter automatically.


   /* public Category(Long categoryId, String categoryName) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
    }

    public Category() {
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }*/
}
