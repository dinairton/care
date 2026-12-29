package com.care.repository;

import com.care.entity.Client;
import com.care.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface ClientRepository extends JpaRepository <Client, Long>{

}
