package cz.vsb.fei.jat.controllers;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;

@Named
@RequestScoped
public class HelloController {

	public String getGreeting() {
		return "Hello";
	}
}
