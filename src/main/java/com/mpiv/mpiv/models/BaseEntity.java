package com.mpiv.mpiv.models;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

@MappedSuperclass
@Getter @Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public abstract class BaseEntity {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  @EqualsAndHashCode.Include
  private Long id;

  @CreatedDate @Column(updatable = false, nullable = false)
  private LocalDateTime createdAt;

  @LastModifiedDate @Column(nullable = false)
  private LocalDateTime updatedAt;

  @Version
  private Long version;
}