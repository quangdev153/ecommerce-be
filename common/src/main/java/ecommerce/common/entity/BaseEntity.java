package ecommerce.common.entity;

import ecommerce.common.config.SnowFlakeId;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Delegate;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@MappedSuperclass
@Getter
@Setter
public class BaseEntity {
    @Id
    @SnowFlakeId
    @Column(updatable = false, nullable = false)
    private Long id;

    @CreationTimestamp
    @Column(name="created_at", updatable=false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name="updated_at", updatable=false)
    private LocalDateTime updatedAt;

    @Column(name="is_deleted")
    private Boolean isDeleted;

}
