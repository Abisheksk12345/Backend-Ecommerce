package Ecommercewebsitebackend.Ecommercewebsitebackend.repository;

import Ecommercewebsitebackend.Ecommercewebsitebackend.entity.OrderItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemEntityRepository extends JpaRepository<OrderItemEntity, Long> {
}
