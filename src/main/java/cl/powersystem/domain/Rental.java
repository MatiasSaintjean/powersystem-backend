package cl.powersystem.domain;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="rentals")
public class Rental {
 @Id @Column(length=20) private String id;
 @Column(nullable=false) private Long userId;
 @Column(nullable=false,length=100) private String client;
 @Column(nullable=false) private Instant startAt; @Column(nullable=false) private Instant endAt;
 @Column(nullable=false) private int days; @Column(nullable=false) private int total;
 @Column(nullable=false,length=20) private String status;
 @Column(nullable=false,columnDefinition="text") private String itemsJson;
 @Column(nullable=false,columnDefinition="text") private String deliveryJson;
 @Column(nullable=false,length=30) private String payment="Simulado";
 protected Rental() {}
 public Rental(String id,Long userId,String client,Instant startAt,Instant endAt,int days,int total,String itemsJson,String deliveryJson){this.id=id;this.userId=userId;this.client=client;this.startAt=startAt;this.endAt=endAt;this.days=days;this.total=total;this.itemsJson=itemsJson;this.deliveryJson=deliveryJson;this.status="Confirmado";}
 public String getId(){return id;} public Long getUserId(){return userId;} public String getClient(){return client;} public Instant getStartAt(){return startAt;} public Instant getEndAt(){return endAt;} public int getDays(){return days;} public int getTotal(){return total;} public String getStatus(){return status;} public String getItemsJson(){return itemsJson;} public String getDeliveryJson(){return deliveryJson;} public String getPayment(){return payment;}
 public void returnItems(){status="Devuelto";}
}
