package com.swap.nmkglobal.controller;

import java.util.List;
import java.util.Map;
import java.util.function.*;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


import com.swap.nmkglobal.dto.FeedbackAnalysis;
import com.swap.nmkglobal.entities.Customer;
import com.swap.nmkglobal.service.CustomerService;

@RestController
@RequestMapping("/customer/ai")
public class CustomerAIController {
	
	private final SessionService sessionService=DefaultSessionService.builder()
			.sessionRepository(InMemorySessionRepository.builder().build())
			.build();
	
	private final ChatClient chatClient;
	
	@Autowired
	CustomerService service;
	@Autowired
	ChatMemory chatMemory;

	public CustomerAIController(ChatClient.Builder builder) {
		this.chatClient=builder.build();
		
	}
	
	
	
	@GetMapping("/ask")
	public String ask(@RequestParam String question) {
		
		
		List<Customer> customers=service.findAll();
		
		return chatClient.prompt()
				.system("You are a customer mgmt Asistant."
							+ "Generate a professional customer report."
							+"Use only retrieved db information"
							+ "do not add any additional  statistics"
							+ "if the information is unavailable,provide a polite response")
				.user("Customer Detais  from db :"+customers
						+"\nQuestion : " +question)
				.call()
				.content();
		
	}
	
	
	
	@GetMapping("/support")
	public String support(@RequestParam String question) {
		
		return chatClient.prompt()
			.system("you are a customer support assistant. "
					+ "answer customer mgmt related questions"
					+ "be professional to unrelated questions and decline politely")
			.user(question)
			.call()
			.content();
		
	}
	
	
	//zero shot prompting
//	@GetMapping("/welcome")
//	public String welcome(@RequestParam String name) {
//		
//		return chatClient.prompt()
//				.user("Generate  a professional welcome message "
//						+ "for our new customer"+name+" . keep it within 3 sentences")
//				.call()
//				.content();
//	}
	
	
	//one shot prompting
	@GetMapping("/welcome")
	public String welcome(@RequestParam String name) {
		
		return chatClient.prompt()
				.user("Generate  a professional welcome message "
						+"Example 1:"
						+ "input:Amit"
						+ "output:Dear Amit, welcome to our customer mgmt portal"
						+ "Example 2:"
						+ "input:Ankit"
						+ "output:Welcome Ankit ,thanks for registering"
						+ "Input:"+name+"\n"
								+ "output:")
				.call()
				.content();
	}
	
	
	@GetMapping("/template")
	public String welcomeTemplate(@RequestParam String name,
			@RequestParam String language,@RequestParam String tone) {
		
		String text="Generate  a professional welcome message for {name}"
				+ " write the message in {language}  use a {tone} tone"
				+ " keep it in 3 sentences";
		
		PromptTemplate template=new PromptTemplate(text);
		
		Prompt prompt=template.create(Map.of("name",name,"language",language,"tone",tone));
		
		return chatClient.prompt(prompt)
				.call().content();
	
	}
	
	
	@GetMapping("/profile")
	public String customerProfile(@RequestParam String name,
			@RequestParam String email,@RequestParam String phone) {
		
		String text="Generate  a professional welcome message for {name}"
				+ " generate a short customer profile using Email: {email}"
				+ "Phone Number : {phone}"
				+ " don't add other information which is not provided";
		
		PromptTemplate template=new PromptTemplate(text);
		
		Prompt prompt=template.create(Map.of("name",name,"email",email,"phone",phone));
		
		return chatClient.prompt(prompt)
				.call().content();
	
	}
	
	//postmapping with requestbody rather multiple requestparams with getmapping
	
	
//	public String countCustomers() {
//		
//		long count=service.countCustomers();
//		
//		
//		
//	}
	
	
//	
	@GetMapping("/report")
	public String generateReport() {
		
		long count=service.countCustomers();
		
		return chatClient.prompt()
				.system("You are a customer mgmt analyst."
						+ "use only the supplied db information."
						+ "do not add any additional  statistics")
				.user("Generate a profesional customer report"
						+ "Total registered customers :"+ count)
				.call()
				.content();
		
		
	}
	
	
	@GetMapping("/all")
	public String generateAllCustomersReport() {
		
		List<Customer> customers=service.findAll();
		
//		String data="";
//		
//		for(Customer c:customers) {
//			data = data + "Customer Id :"+c.getCid()
//			+"\n Customer Name :"+c.getCname()
//			+"\n Email :"+c.getEmail()
//			+"\n Phone Numer :"+c.getPhone()
//			+"\n*******************************";
//		}
			
			return chatClient.prompt()
					.system("You are a customer mgmt analyst."
							+ "Generate a professional customer report."
							+"Use only retrieved db information"
							+ "do not add any additional  statistics")
					.user("Total Customers :"+customers.size()+
							"Customer Details:\n " + customers)
					.call()
					.content();
		
		
	}
	
	@PostMapping("/save")
	public String save(@RequestBody Customer customer) {
		Customer c=service.save(customer);
		
		
		return chatClient.prompt()
				.system("You are a customer mgmt analyst."
						+ "Generate a professional customer report."
						+"Use only retrieved db information"
						+ "do not add any additional  statistics")
				.user("Customer Details:\n " + customer)
				.call()
				.content();
	
				
	}
	
	@PostMapping("/feedback")
	public FeedbackAnalysis analyseFeedback(@RequestBody String feedback) {
		
		
		return chatClient.prompt()
				.system("You are a Customer Feedback  Analyst"
						+ "Analyse customer feedback"
						+ "sentiment must be Positive , Negative or Nuetral"
						+ "Priority must be High,Medium or Low"
						+ "Identify category and provide short summary")
				.user(feedback)
				.call()
				.entity(FeedbackAnalysis.class);
		
	}
	
	@GetMapping("/chat")
	public String chat(@RequestParam String convId,@RequestParam String question) {
		
		return chatClient.prompt()
				.system("You are customer support assistant"
						+ "Remember converstionid details"
						+ "do not invent customer info")
				.user(question)
				.advisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
				
				.advisors(new Consumer<ChatClient.AdvisorSpec> () {
					
					@Override
					public void accept(ChatClient.AdvisorSpec advisor) {
						advisor.param(ChatMemory.CONVERSATION_ID,convId);
						
					}
					
				})
				.call().content();
		
	}
	
	@GetMapping("/sessionchat")
	public String sessionChat(@RequestParam String sessionId,@RequestParam String question) {
		
		return chatClient.prompt()
				.system("You are customer support assistant"
						+ "Remember converstionid details"
						+ "do not invent customer info")
				.user(question)
				.advisors(SessionAdvisors.builder(sessionService)
						.compaction(new TurnCountTrigger(5), WindowCompactionStrategy.builder()
						.lastTurns(3).build())		
				.build())
				.advisors(SessionAdvisors.session(sessionId))
				.call()
				.content();
		
	}
	
	@GetMapping("/history")
	public List<Message> getSessionHistory(@RequestParam String sessionId){
		return sessionService.getActiveMessages(sessionId);
	}
	
	
	@GetMapping("/clear")
	public String clearSession(@RequestParam String sessionId) {
		sessionService.delete(sessionId);
		return "session history deleted successfully";
	}
	

}
