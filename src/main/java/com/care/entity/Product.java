package com.care.entity;


import com.care.dto.PackageNameEnum;
import com.care.dto.ProductNameEnum;
import com.care.dto.StatusProductEnum;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProductNameEnum productName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PackageNameEnum packageName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusProductEnum status;
}
