package app.g_agent.contact;

import java.util.List;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

import app.g_agent.model.Contact;


@SpringBootApplication
@EnableDiscoveryClient
public class ContactApplication {

	public static void main(String[] args) {
		SpringApplication.run(ContactApplication.class, args);
	}


	public List<Contact> getContacts() {
		return null;
	}

}
