package com.example.AWS_experimentations.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class HelloController {

	@GetMapping("/hello")
	public String hello() {
		log.info("Hello World! Now let's see if the pipe starts. Again");
		return "Hello, World!";
	}

}
