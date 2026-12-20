package com.carrental.interfaces;

import com.carrental.model.Role;
import com.carrental.model.User;
import java.util.List;
import java.util.Optional;

public interface IUserRepository extends IRepository<User> {
    Optional<User> findByUsername(String username);

    boolean usernameExists(String username);

    /** Searches by name/username/e-mail; null text or role means "no filter". */
    List<User> search(String text, Role role);

    String getPasswordHash(int userId);

    void updatePasswordHash(int userId, String passwordHash);
}
