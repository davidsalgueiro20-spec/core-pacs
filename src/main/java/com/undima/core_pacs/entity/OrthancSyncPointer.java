package com.undima.core_pacs.entity;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "orthanc_sync_pointer")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrthancSyncPointer {
    @Id
    private String serviceKey;
    private int lastProcessedChange;
}
