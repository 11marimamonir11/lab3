package com.example.faces;

import com.example.model.AppUser;
import com.example.service.UserService;
import com.example.web.CurrentUser;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;

import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.Optional;

@Named
@RequestScoped
public class LoginBean {
    private static final SecureRandom RANDOM = new SecureRandom();

    @Inject
    private UserService userService;

    private String username;
    private String password;

    public String login() {
        Optional<AppUser> user = userService.authenticate(username, password);
        if (user.isEmpty()) {
            Faces.error("Неверное имя пользователя или пароль");
            return null;
        }
        ExternalContext context = FacesContext.getCurrentInstance().getExternalContext();
        HttpServletRequest request = (HttpServletRequest) context.getRequest();
        request.getSession(true);
        request.changeSessionId();
        AppUser u = user.get();
        context.getSessionMap().put(CurrentUser.SESSION_KEY,
                new CurrentUser(u.getId(), u.getUsername(), u.getRole(), newToken()));
        return "index?faces-redirect=true";
    }

    public String register() {
        String error = userService.register(username, password);
        if (error != null) {
            Faces.error(error);
            return null;
        }
        return login();
    }

    public String logout() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "login?faces-redirect=true";
    }

    private static String newToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
