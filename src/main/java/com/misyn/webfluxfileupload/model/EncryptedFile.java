package com.misyn.webfluxfileupload.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("encrypt_files")
@Data
public class EncryptedFile {
    @Id
    private Long id;
    private String fileName;
}
