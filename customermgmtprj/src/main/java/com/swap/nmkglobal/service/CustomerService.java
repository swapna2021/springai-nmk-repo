package com.swap.nmkglobal.service;

import java.util.List;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.swap.nmkglobal.entities.Customer;
import com.swap.nmkglobal.repository.CustomerRepository;

@Service
public class CustomerService {
	
	@Autowired
	CustomerRepository repository;
	
	public List<Customer> findAll(){
		
		return repository.findAll();
		
	}
	
	
	public Customer save(Customer customer) {
		return repository.save(customer);
	}


	public long countCustomers() {
		
		return repository.count();
	}

}
