
package com.apisouq.backend.features.marktplace.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "frameworks")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class FrameworkEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "type", length = 100)
    private String type;
}