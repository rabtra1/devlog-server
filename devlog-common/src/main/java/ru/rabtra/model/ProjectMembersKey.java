package ru.rabtra.model;


import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectMembersKey implements Serializable {

    @Column
    Long projectId;

    @Column
    Long userId;
}
