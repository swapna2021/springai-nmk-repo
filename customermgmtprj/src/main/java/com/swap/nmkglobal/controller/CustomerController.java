package com.swap.nmkglobal.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.swap.nmkglobal.entities.Customer;
import com.swap.nmkglobal.service.CustomerService;

@RestController
public class CustomerController {
	
	
	@Autowired
	CustomerService service;
	
	
	@GetMapping("/customer")
	public List<Customer> findall(){
		
		return service.findAll();
		
	}
	
	@PostMapping("/customer")
	public Customer save(@RequestBody Customer customer) {
		return service.save(customer);
	}

}
