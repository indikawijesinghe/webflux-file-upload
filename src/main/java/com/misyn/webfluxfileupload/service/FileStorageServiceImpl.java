package com.misyn.webfluxfileupload.service;

import com.misyn.webfluxfileupload.model.EncryptedFile;
import com.misyn.webfluxfileupload.model.FileInfo;
import com.misyn.webfluxfileupload.repo.EncryptedFileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import javax.crypto.Cipher;
import javax.crypto.CipherInputStream;
import javax.crypto.CipherOutputStream;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;

@Service
public class FileStorageServiceImpl implements FileStorageService {
    private static final String SECRET_KEY = "asdfghjklzxcvbnm";
    private static final String INIT_VECTOR = "qwertyuiopasdfgh";

    @Autowired
    EncryptedFileRepository encryptedFileRepository;

    private final Path root = Paths.get("D:\\ProjectData\\WebfluxFileUpload\\uploads");

    @Override
    public void init() {
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize folder for upload!");
        }
    }

    @Override
    public Mono<String> save(Mono<FilePart> filePartMono) {
        return filePartMono.doOnNext(fp -> System.out.println("Receiving File:" + fp.filename())).flatMap(filePart -> {
            String filename = filePart.filename();
            String[] resultArray = filename.split("\\.");
            String newFileName="";
            EncryptedFile encryptedFile = new EncryptedFile();
            for (int i=0; i<resultArray.length-1; i++) {
                newFileName+=resultArray[i];
            }
            Mono<byte[]> data = filePart.content().map(DataBuffer::asInputStream).flatMap(inputStream -> {
                byte[] encryptedData;
                try {
                    encryptedData = encryptFile(inputStream);
                } catch (Exception e) {
                    return Flux.error(new RuntimeException(e));
                }
                return Mono.just(encryptedData);
            }).last();

            String filePath = root+"\\"+newFileName+".txt";
            boolean fileExists = Files.exists(Path.of(filePath));

            if (fileExists) {
                return Mono.error(new RuntimeException("ERROR - File name '" + filename + "' already exists in the folder."));
            } else {
                data.subscribe(encryptedData -> {
                    try (BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(filePath))) {
                        bos.write(Base64.getEncoder().encode(encryptedData));
                    } catch (IOException e) {
                        new RuntimeException(e);
                    }
                });
            }
            encryptedFile.setFileName(filename);
            encryptedFileRepository.save(encryptedFile).subscribe();
            return Mono.just("File uploaded successfully - File ID: ");
        });
    }

    @Override
    public Mono<FileInfo> loadById(int id) {
        Mono<EncryptedFile> encryptedFileMono = encryptedFileRepository.findById(Long.valueOf(id));
        return encryptedFileMono.flatMap(encryptedFile -> {
            String[] resultArray = encryptedFile.getFileName().split("\\.");
            String newFileName="";
            for (int i=0; i<resultArray.length-1; i++) {
                newFileName+=resultArray[i];
            }
            String filePathAndName = root+"\\"+newFileName+".txt";
            try {
                Path of = Path.of(filePathAndName);
                boolean fileExists = Files.exists(of);
                if (fileExists) {
                    byte[] decryptedData = decryptFile(filePathAndName);
                    return Mono.just(
                            new FileInfo(
                                    encryptedFile.getFileName(),
                                    DataBufferUtils.read(new ByteArrayResource(decryptedData), new DefaultDataBufferFactory(), 4096)
                            ));
                }else {
                    return Mono.error(new RuntimeException("File not found."));
                }
            } catch (Exception e) {
                return Mono.error(new RuntimeException("Could not load the file!"));
            }
        }).switchIfEmpty(Mono.error(new RuntimeException("ERROR: File not found for id - "+id)));
    }

    private byte[] encryptFile(InputStream inputStream) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        SecretKeySpec secretKeySpec = new SecretKeySpec(SECRET_KEY.getBytes(StandardCharsets.UTF_8), "AES");
        IvParameterSpec ivParameterSpec = new IvParameterSpec(INIT_VECTOR.getBytes(StandardCharsets.UTF_8));
        cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivParameterSpec);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        CipherOutputStream cipherOutputStream = new CipherOutputStream(outputStream, cipher);
        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            cipherOutputStream.write(buffer, 0, bytesRead);
        }
        cipherOutputStream.close();
        return outputStream.toByteArray();
    }

    private byte[] decryptFile(String fileName) throws Exception {
        byte[] encryptedData = Base64.getDecoder().decode(Files.readAllBytes(Paths.get(fileName)));

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        SecretKeySpec secretKeySpec = new SecretKeySpec(SECRET_KEY.getBytes(StandardCharsets.UTF_8), "AES");
        IvParameterSpec ivParameterSpec = new IvParameterSpec(INIT_VECTOR.getBytes(StandardCharsets.UTF_8));
        cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivParameterSpec);

        ByteArrayInputStream inputStream = new ByteArrayInputStream(encryptedData);
        CipherInputStream cipherInputStream = new CipherInputStream(inputStream, cipher);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = cipherInputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, bytesRead);
        }
        cipherInputStream.close();
        return outputStream.toByteArray();
    }
}
