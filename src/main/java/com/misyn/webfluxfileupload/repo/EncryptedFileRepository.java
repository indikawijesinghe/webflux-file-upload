package com.misyn.webfluxfileupload.repo;

import com.misyn.webfluxfileupload.model.EncryptedFile;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface EncryptedFileRepository extends ReactiveCrudRepository<EncryptedFile, Long> {
}

