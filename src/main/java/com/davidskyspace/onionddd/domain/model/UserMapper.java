package com.davidskyspace.onionddd.domain.model;

import com.davidskyspace.onionddd.domain.model.entity.User;
import com.davidskyspace.onionddd.domain.model.request.UserRequestModel;
import com.davidskyspace.onionddd.domain.model.response.UserResponseModel;
import com.davidskyspace.onionddd.domain.model.vo.UserValueObject;

/**
 * Hand-written converter between the four User shapes (spec section 3.3): Entity,
 * Value Object, Request Model, Response Model. MapStruct is listed as a future
 * replacement (spec section 8); a hand-written mapper keeps this template
 * dependency-light for now, same tradeoff {@code java-hex-arch-template}'s
 * {@code UserEntityMapper} makes.
 *
 * <p>Equivalent to the scattered {@code plainToInstance(...)} calls in the NestJS
 * template's {@code application/services/user.services.ts}, centralized here instead.
 * {@link #toValueObject(UserRequestModel)} is where the whitelist step happens: a
 * {@link UserValueObject} can only be built from exactly {@code username}/{@code email}/
 * {@code password}, mirroring {@code plainToInstance(UserValueObject, request, {
 * excludeExtraneousValues: true })}.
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
