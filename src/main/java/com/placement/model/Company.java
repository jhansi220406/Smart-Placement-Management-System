package com.placement.model;
import jakarta.persistence.*;
@Entity
public class Company {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String name;
 private String website; private String description;
 public Long getId(){return id;} public String getName(){return name;} public void setName(String v){name=v;}
 public String getWebsite(){return website;} public void setWebsite(String v){website=v;} public String getDescription(){return description;} public void setDescription(String v){description=v;}
}
