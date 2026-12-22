
package com.example.beautysalon.repository;

import com.example.beautysalon.model.Service;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ServiceRepository
        extends JpaRepository<Service, String>,
        JpaSpecificationExecutor<Service> {
}
