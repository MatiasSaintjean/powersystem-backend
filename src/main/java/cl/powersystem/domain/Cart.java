package cl.powersystem.domain;
import jakarta.persistence.*;
@Entity @Table(name="shopping_carts")
public class Cart {
 @Id private Long userId;
 @Column(nullable=false) private int days=1;
 @Column(nullable=false,columnDefinition="text") private String itemsJson="[]";
 protected Cart() {} public Cart(Long userId){this.userId=userId;}
 public Long getUserId(){return userId;} public int getDays(){return days;} public String getItemsJson(){return itemsJson;}
 public void setDays(int days){this.days=days;} public void setItemsJson(String value){itemsJson=value;}
}
