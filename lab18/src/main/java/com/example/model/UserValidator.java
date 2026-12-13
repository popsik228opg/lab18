package com.example.model;

import java.util.Locale;

/** Проверка полей записи. Используется и при импорте из JSON, и при ручном вводе. */
public final class UserValidator {

    private UserValidator() {
    }

    /** Возвращает причину отклонения или null, если запись допустима. */
    public static String validate(User user) {
        if (user == null) {
            return "пустая запись";
        }
        if (user.getName() == null || user.getName().trim().isEmpty()) {
            return "пустое имя";
        }
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            return "пустой email";
        }
        return null;
    }

    /** Ключ для сравнения повторов: email после trim без учёта регистра. */
    public static String emailKey(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
