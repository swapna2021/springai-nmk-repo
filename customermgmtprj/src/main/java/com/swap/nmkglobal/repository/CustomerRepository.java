package com.swap.nmkglobal.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.swap.nmkglobal.entities.Customer;


public interface CustomerRepository extends JpaRepository<Customer, Integer>{

}
