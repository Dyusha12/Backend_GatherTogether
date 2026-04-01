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

    Optional<User> findByMail(String mail);

    Optional<User> findByPhoneNumber(String phoneNumber);

    boolean existsByMail(String mail);

    @Query(value = "SELECT add_user(:email, :phone, :password, :lastname, :firstname, :birthdate)", nativeQuery = true)
    String addUser(
            @Param("email") String email,
            @Param("phone") String phone,
            @Param("password") String password,
            @Param("lastname") String lastname,
            @Param("firstname") String firstname,
            @Param("birthdate") LocalDate birthdate
    );

    @Query(value = "SELECT check_password(:email, :password)", nativeQuery = true)
    Boolean checkPassword(
            @Param("email") String email,
            @Param("password") String password
    );
}
