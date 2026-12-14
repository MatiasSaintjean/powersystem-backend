package cl.powersystem.domain;
import jakarta.persistence.*;
@Entity @Table(name="app_users")
public class UserAccount {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=60) private String username;
 @Column(nullable=false) private String passwordHash;
 @Column(nullable=false,length=100) private String name;
 @Column(nullable=false,length=20) private String role;
 private String email; private String address; private String commune;
 @Column(length=64) private String refreshTokenHash;
 protected UserAccount() {}
 public UserAccount(String username,String passwordHash,String name,String role,String email,String address,String commune){this.username=username;this.passwordHash=passwordHash;this.name=name;this.role=role;this.email=email;this.address=address;this.commune=commune;}
 public Long getId(){return id;} public String getUsername(){return username;} public String getPasswordHash(){return passwordHash;} public String getName(){return name;} public String getRole(){return role;} public String getEmail(){return email;} public String getAddress(){return address;} public String getCommune(){return commune;} public String getRefreshTokenHash(){return refreshTokenHash;} public void setRefreshTokenHash(String hash){refreshTokenHash=hash;}
}
