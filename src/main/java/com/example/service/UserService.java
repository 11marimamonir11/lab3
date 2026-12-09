package com.example.service;

import com.example.model.AppUser;
import com.example.model.Role;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import java.util.Optional;
import java.util.regex.Pattern;

@ApplicationScoped
public class UserService {
    private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9_]{3,32}");
    private static final int MIN_PASSWORD = 8;
    private static final int MAX_PASSWORD = 128;
    private static final String DUMMY_HASH = PasswordHasher.hash("dummy-password");

    @PersistenceContext
    private EntityManager em;

    public Optional<AppUser> authenticate(String username, String password) {
        if (username == null || password == null) {
            return Optional.empty();
        }
        Optional<AppUser> user = findByName(username);
        String hash = user.map(AppUser::getPasswordHash).orElse(DUMMY_HASH);
        boolean ok = PasswordHasher.verify(password, hash);
        return ok ? user : Optional.empty();
    }

    @Transactional
    public String register(String username, String password) {
        if (username == null || !USERNAME.matcher(username).matches()) {
            return "Имя пользователя: от 3 до 32 символов (латинские буквы, цифры, _)";
        }
        if (password == null || password.length() < MIN_PASSWORD || password.length() > MAX_PASSWORD) {
            return "Пароль: от 8 до 128 символов";
        }
        if (findByName(username).isPresent()) {
            return "Это имя пользователя уже занято";
        }
        em.persist(new AppUser(username, PasswordHasher.hash(password), Role.USER));
        return null;
    }

    @Transactional
    public void ensureAdmin(String username, String password) {
        if (username == null || password == null || findByName(username).isPresent()) {
            return;
        }
        em.persist(new AppUser(username, PasswordHasher.hash(password), Role.ADMIN));
    }

    private Optional<AppUser> findByName(String username) {
        return em.createQuery("select u from AppUser u where u.username = :name", AppUser.class)
                .setParameter("name", username)
                .getResultStream()
                .findFirst();
    }
}
