package cl.powersystem.domain;
import jakarta.persistence.*;
@Entity @Table(name="products")
public class Product {
 @Id @Column(length=64) private String id;
 @Column(nullable=false,unique=true,length=20) private String code;
 @Column(nullable=false,length=100) private String name;
 @Column(nullable=false,length=60) private String category;
 @Column(nullable=false) private int price;
 @Column(nullable=false) private int baseValue;
 @Column(nullable=false) private int stock;
 @Column(nullable=false,length=220) private String description;
 private String image;
 @Column(nullable=false) private boolean active=true;
 @Column(nullable=false) private int discount;
 protected Product() {}
 public Product(String id,String code,String name,String category,int price,int baseValue,int stock,String description,String image){this.id=id;this.code=code;this.name=name;this.category=category;this.price=price;this.baseValue=baseValue;this.stock=stock;this.description=description;this.image=image;this.active=true;this.discount=0;}
 public String getId(){return id;} public String getCode(){return code;} public String getName(){return name;} public String getCategory(){return category;} public int getPrice(){return price;} public int getBaseValue(){return baseValue;} public int getStock(){return stock;} public String getDescription(){return description;} public String getImage(){return image;} public boolean isActive(){return active;} public int getDiscount(){return discount;}
 public void update(String code,String name,String category,int price,int baseValue,int stock,String description,String image,boolean active,int discount){this.code=code;this.name=name;this.category=category;this.price=price;this.baseValue=baseValue;this.stock=stock;this.description=description;this.image=image;this.active=active;this.discount=discount;}
 public void adjustStock(int amount){this.stock+=amount;}
}
