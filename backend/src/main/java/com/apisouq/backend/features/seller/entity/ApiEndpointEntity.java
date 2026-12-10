/*
@PrePersist
@PreUpdate
private void computeNormalizedPath() {
    this.normalizedPath = PathNormalizer.normalize(this.path);
}

path is not nullable but when we create endpoint so need path
but the problem he can put pathvariables in
 it and we not yet put this in schema not critical but need to change
by make path null able so not need when create endpoint and then add it



 */

package com.apisouq.backend.features.seller.entity;

//import com.fasterxml.jackson.databind.JsonNode;
//import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeFactory;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Table(name="api_endpoints")
@Entity
public class ApiEndpointEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id ;

@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "api_id", nullable = false)
private ApiProjectEntity apiProject;

    @Column(nullable = false, length = 150)
    private String name;



    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "http_method", nullable = false, length = 20)
    private HttpMethod httpMethod;

    @Column(nullable = false, length = 500)
    private String path;

    @Column(name = "normalized_path", nullable = false, length = 500)
    private String normalizedPath;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "io_schema", nullable = false, columnDefinition = "jsonb")
    private JsonNode ioSchema = JsonNodeFactory.instance.objectNode();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "dummy_input_data", columnDefinition = "jsonb")
    private JsonNode dummyInputData;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "dummy_output", columnDefinition = "jsonb")
    private JsonNode dummyOutputData;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;


}
