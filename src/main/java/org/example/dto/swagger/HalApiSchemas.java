
package org.example.dto.swagger;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class HalApiSchemas {

    @Schema(name = "HalLink")
    public static class HalLink {
        @Schema(example = "http://localhost:8081/api/v1/users/0")
        public String href;
    }

    @Schema(name = "UserLinks")
    public static class UserLinks {

        @Schema(example = "http://localhost:8081/api/v1/users/0")
        public HalLink self;

        @Schema(example = "http://localhost:8081/api/v1/users")
        public HalLink users;

        @Schema(example = "http://localhost:8081/api/v1/users")
        public HalLink update;

        @Schema(example = "http://localhost:8081/api/v1/users/0")
        public HalLink delete;
    }

    @Schema(name = "CollectionLinks")
    public static class CollectionLinks {

        @Schema(example = "http://localhost:8081/api/v1/users")
        public HalLink self;
    }

    @Schema(name = "UserResource")
    public static class UserResource {
        public Long id;
        public String name;
        public String email;
        public LocalDate birthday;
        public LocalDateTime createdAt;

        @JsonProperty("_links")
        public UserLinks links;
    }

    @Schema(name = "UsersEmbedded")
    public static class UsersEmbedded {
        public List<UserResource> users;
    }

    @Schema(name = "UsersCollection")
    public static class UsersCollection {
        @JsonProperty("_embedded")
        public UsersEmbedded embedded;

        @JsonProperty("_links")
        public CollectionLinks links;
    }
}
