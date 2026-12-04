package com.industriatech.gestionale.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.industriatech.gestionale.entity.UserPermission;
import com.industriatech.gestionale.entity.UserPermission.Action;
import com.industriatech.gestionale.entity.UserPermission.Resource;

public interface UserPermissionRepository extends JpaRepository<UserPermission, Long> {
    List<UserPermission> findAllByUserId(Long userId);

    void deleteAllByUserId(Long userId);

    boolean existsByUserIdAndResourceAndActionAndFieldNameIsNull(
            Long userId,
            Resource resource,
            Action action);

    boolean existsByUserIdAndResourceAndActionAndFieldName(
            Long userId,
            Resource resource,
            Action action,
            String fieldName);
}
