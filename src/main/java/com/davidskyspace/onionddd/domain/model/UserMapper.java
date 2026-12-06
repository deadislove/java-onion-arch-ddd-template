package com.davidskyspace.onionddd.domain.model;

import com.davidskyspace.onionddd.domain.model.entity.User;
import com.davidskyspace.onionddd.domain.model.request.UserRequestModel;
import com.davidskyspace.onionddd.domain.model.response.UserResponseModel;
import com.davidskyspace.onionddd.domain.model.vo.UserValueObject;

/**
 * Hand-written converter between the four User shapes: Entity, Value Object, Request
 * Model, Response Model. A future MapStruct swap is tracked in CONTRIBUTING.md; this
 * keeps the template dependency-light for now.
 */
public final class UserMapper {

    private UserMapper() {
    }

    public static UserValueObject toValueObject(UserRequestModel request) {
        return new UserValueObject(request.getUsername(), request.getEmail(), request.getPassword());
    }

    public static UserValueObject toValueObject(User user) {
        return new UserValueObject(user.getUsername(), user.getEmail(), user.getPassword());
    }

    public static User toDomain(UserRequestModel request) {
        UserValueObject vo = toValueObject(request);
        User user = new User();
        user.setUsername(vo.getUsername());
        user.setEmail(vo.getEmail());
        user.setPassword(vo.getPassword());
        return user;
    }

    public static UserResponseModel toResponse(User user) {
        if (user == null) {
            return null;
        }
        return new UserResponseModel(user.getId(), user.getUsername(), user.getEmail());
    }
}
