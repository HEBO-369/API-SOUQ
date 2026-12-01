package com.apisouq.backend.features.seller.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;

@Entity
@Table(name = "api_endpoints")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiEndpointEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "api_id", nullable = false)
    private ApiProjectEntity apiProject;

    @Column(name = "http_method", nullable = false, length = 20)
    private String httpMethod;

    @Column(name = "path", nullable = false, length = 500)
    private String path;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "io_schema", columnDefinition = "jsonb")
    private Map<String, Object> ioSchema;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "dummy_input_data", columnDefinition = "jsonb")
    private Map<String, Object> dummyInputData;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ApiEndpointEntity other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}