package com.apisouq.backend.features.marktplace.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "programming_languages")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProgrammingLanguageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProgrammingLanguageEntity other)) return false;
        return id != null && id.equals(other.id);
    }
}