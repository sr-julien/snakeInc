package org.snakeinc.api.greeting;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/greetings")
public class GreetingController {

    @GetMapping
    public String greet(@RequestParam String myName) {
        return "Hello " + myName;
    }

    @GetMapping("/structured")
    public Greeting greetStructured(@RequestParam String myName) {
        return new Greeting("Hello " + myName);
    }
}
