package com.portfolio.taskmanagerapi.mapper;

import com.portfolio.taskmanagerapi.dto.response.NotificationResponse;
import com.portfolio.taskmanagerapi.entity.Notification;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface NotificationMapper {
    NotificationResponse toResponse(Notification notification);
}
