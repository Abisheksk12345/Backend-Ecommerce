package Ecommercewebsitebackend.Ecommercewebsitebackend.service;

import Ecommercewebsitebackend.Ecommercewebsitebackend.io.UserRequest;
import Ecommercewebsitebackend.Ecommercewebsitebackend.io.UserResponse;
import java.util.List;

public interface UserService {

        UserResponse createUser(UserRequest request);

        String getUserRole(String email);

        List<UserResponse> readUsers();

        void deleteUser(String id);
}