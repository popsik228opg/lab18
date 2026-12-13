package com.example.viewmodel;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.SQLException;
import java.util.List;

import com.example.model.ImportReport;
import com.example.model.User;
import com.example.model.UserRepository;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;

public class MainViewModel {
    private static final Type USER_LIST_TYPE = new TypeToken<List<User>>() { }.getType();

    private final UserRepository userRepository;

    public MainViewModel(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Импорт из JSON. Сначала файл целиком разбирается Gson; при ошибке синтаксиса
     * выбрасывается JsonParseException, и в базу ничего не пишется.
     */
    public ImportReport importUsersFromJson(String filePath) throws IOException, SQLException {
        List<User> users;
        try (Reader reader = Files.newBufferedReader(new File(filePath).toPath(), StandardCharsets.UTF_8)) {
            users = new Gson().fromJson(reader, USER_LIST_TYPE);
        }
        if (users == null) {
            throw new JsonParseException("файл пуст: ожидался массив записей");
        }
        return userRepository.addAll(users);
    }

    /** Ручное добавление: те же проверки, что и при импорте. */
    public ImportReport addUser(String name, String email) throws SQLException {
        return userRepository.addAll(List.of(new User(0, name, email)));
    }

    /** Экспорт всех сохранённых записей в массив той же структуры, что ожидает импорт. */
    public void exportUsersToJson(File file) throws IOException, SQLException {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String json = gson.toJson(userRepository.getUsers(), USER_LIST_TYPE);
        Files.writeString(file.toPath(), json, StandardCharsets.UTF_8);
    }

    public List<User> getAllUsers() throws SQLException {
        return userRepository.getUsers();
    }
}
