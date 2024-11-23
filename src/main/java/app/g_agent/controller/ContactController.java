package app.g_agent.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import app.g_agent.model.Contact;
import app.g_agent.repository.ContactRepository;

@Controller
@RequestMapping(path = "/demo")
public class ContactController {
    @Autowired
    private ContactRepository contactRepository;

    @PostMapping(path = "/add") // Map ONLY POST Requests
    public @ResponseBody String addNewUser(@RequestParam String name, @RequestParam String email) {

        return "Saved";
    }

    @GetMapping(path = "/all")
    public @ResponseBody Iterable<Contact> getAllUsers() {
        // This returns a JSON or XML with the users
        return contactRepository.findAll();
    }
}
