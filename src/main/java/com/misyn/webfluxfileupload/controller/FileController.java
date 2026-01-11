package com.misyn.webfluxfileupload.controller;

import com.misyn.webfluxfileupload.message.ResponseMessage;
import com.misyn.webfluxfileupload.repo.EncryptedFileRepository;
import com.misyn.webfluxfileupload.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@CrossOrigin("http://localhost:8081")
public class FileController {
    @Autowired
    FileStorageService storageService;

    @PostMapping("/upload")
    public Mono<ResponseEntity<ResponseMessage>> uploadFile(@RequestPart("file") Mono<FilePart> filePartMono) {
        return storageService.save(filePartMono).map((data) ->
                ResponseEntity.ok().body(new ResponseMessage(data))
        ).onErrorResume(exception ->
                Mono.just(ResponseEntity.ok().body(new ResponseMessage(exception.getMessage())))
        );
    }

    @GetMapping("/file/{id}")
    public Mono<ResponseEntity<Flux<DataBuffer>>> getFileById(@PathVariable int id) {
        return storageService.loadById(id).map((fileInfo) ->
                ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileInfo.getName() + "\"")
                        .contentType(MediaType.APPLICATION_OCTET_STREAM).body(fileInfo.getDataBufferFlux())
        ).onErrorResume(exception ->
                Mono.error(new RuntimeException(exception))
        );
    }

}
