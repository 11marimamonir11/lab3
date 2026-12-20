package com.example.lab4;

import com.example.web.CurrentUser;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.SessionAttribute;

@ControllerAdvice
public class SessionUserAdvice {

    @ModelAttribute("username")
    public String username(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser user) {
        return user.username();
    }

    @ModelAttribute("csrfToken")
    public String csrfToken(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser user) {
        return user.csrfToken();
    }
}