package com.gullak.notification.resource;

import com.gullak.notification.entity.Notification;
import com.gullak.notification.repository.NotificationRepository;
import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.jwt.JsonWebToken;

import java.util.List;

@Path("/notifications")
@Authenticated
@Produces(MediaType.APPLICATION_JSON)
public class NotificationResource {

    @Inject
    NotificationRepository notificationRepository;

    @Inject
    JsonWebToken jwt;

    @GET
    public List<Notification> getNotification(){
        String username = jwt.getClaim("username");

        return notificationRepository.findByRecipientUsername(username);
    }
}
