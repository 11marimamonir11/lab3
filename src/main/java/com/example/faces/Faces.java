package com.example.faces;

import com.example.web.CurrentUser;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.servlet.http.HttpSession;

final class Faces {
    private Faces() {
    }

    static CurrentUser user() {
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance()
                .getExternalContext().getSession(false);
        CurrentUser user = CurrentUser.from(session);
        if (user == null) {
            throw new IllegalStateException("Not logged in");
        }
        return user;
    }

    static void error(String text) {
        message(FacesMessage.SEVERITY_ERROR, text);
    }

    static void info(String text) {
        message(FacesMessage.SEVERITY_INFO, text);
    }

    private static void message(FacesMessage.Severity severity, String text) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, text, null));
    }
}
