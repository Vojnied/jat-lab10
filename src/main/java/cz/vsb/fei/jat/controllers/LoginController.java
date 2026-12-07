package cz.vsb.fei.jat.controllers;

import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.Random;
import lombok.Getter;

@Named
@SessionScoped
public class LoginController implements Serializable {

    private static final Random RANDOM = new Random();

    private static final String[] names = new String[]{"David", "Petr", "Jana", "Lukas", "Eva", "Martin", "Tereza", "Jakub"};

    private static final String[] roles = new String[]{"student", "teacher", "admin", "dean"};

    @Getter
    private String loggedUser;

    @Getter
    private String role;

    public LoginController(){
        System.out.println("LoginController----------------------------------------------------");
    }
    public String login(){
        loggedUser = names[RANDOM.nextInt(names.length)];
        role = roles[RANDOM.nextInt(roles.length)];
        return "";
    }

    public String logout(){
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "index.xhtml?faces-redirect=true";
    }


}
