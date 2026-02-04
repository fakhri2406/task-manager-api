package com.portfolio.taskmanagerapi.mapper;

import com.portfolio.taskmanagerapi.dto.response.MemberResponse;
import com.portfolio.taskmanagerapi.dto.response.UserResponse;
import com.portfolio.taskmanagerapi.dto.response.UserSummaryResponse;
import com.portfolio.taskmanagerapi.entity.ProjectMember;
import com.portfolio.taskmanagerapi.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring", uses = {RoleMapper.class})
public interface UserMapper {
    @Mapping(target = "fullName", expression = "java(user.getFullName())")
    UserResponse toResponse(User user);

    @Mapping(target = "fullName", expression = "java(user.getFullName())")
    UserSummaryResponse toSummaryResponse(User user);

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.email", target = "email")
    @Mapping(source = "user.firstName", target = "firstName")
    @Mapping(source = "user.lastName", target = "lastName")
    @Mapping(target = "fullName", expression = "java(member.getUser().getFullName())")
    MemberResponse toMemberResponse(ProjectMember member);

    @Named("toUserSummary")
    default UserSummaryResponse mapToUserSummary(User user) {
        if (user == null) {
            return null;
        }
        return toSummaryResponse(user);
    }
}
