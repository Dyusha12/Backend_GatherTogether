package com.example.backend_gathertogether.repositories;

import com.example.backend_gathertogether.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {

    // Поиск пользователя по email
    Optional<User> findByMail(String mail);

    // Проверка существования пользователя по email
    boolean existsByMail(String mail);

    // Создание пользователя через хранимую функцию БД
    @Query(value = "SELECT add_user(:email, :password, :lastname, :firstname, :birthdate)", nativeQuery = true)
    String addUser(
            @Param("email") String email,
            @Param("password") String password,
            @Param("lastname") String lastname,
            @Param("firstname") String firstname,
            @Param("birthdate") LocalDate birthdate
    );
}
