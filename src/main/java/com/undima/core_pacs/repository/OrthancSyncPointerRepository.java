package com.undima.core_pacs.repository;

import com.undima.core_pacs.entity.OrthancSyncPointer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrthancSyncPointerRepository extends JpaRepository<OrthancSyncPointer, String> {
}