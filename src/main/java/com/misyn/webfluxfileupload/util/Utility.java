package com.misyn.webfluxfileupload.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.nio.file.Path;

@Slf4j
public class Utility {
//    public static Flux<String> convertFilePartToBase64String(FilePart filePart){
//        return filePart.content().map(DataBuffer::asByteBuffer)
//                .map(buffer -> {
//                    byte[] bytes = new byte[buffer.remaining()];
//                    buffer.get(bytes);
//                    return bytes;
//                })
//                .map(Base64.getEncoder()::encodeToString);
//    }
//
//    public static void decodeBase64StringToFile(String base64String, String filePath) throws IOException {
//        // Decode the Base64 string
//        byte[] decodedBytes = Base64.getDecoder().decode(base64String);
//
//        // Save the decoded bytes to a file
//        try (FileOutputStream fos = new FileOutputStream(filePath)) {
//            fos.write(decodedBytes);
//        }
//    }


    public static Mono<String> encodeFilePartToBase64(FilePart filePart) {
        return filePart
                .content()
                .collectList()
                .map(bytesList -> concatenateByteArrays(bytesList.toArray(new byte[0][])))
                .map(concatenatedBytes -> java.util.Base64.getEncoder().encodeToString(concatenatedBytes));
    }

    private static byte[] concatenateByteArrays(byte[]... arrays) {
        int totalLength = 0;
        for (byte[] array : arrays) {
            totalLength += array.length;
        }

        byte[] result = new byte[totalLength];
        int currentIndex = 0;
        for (byte[] array : arrays) {
            System.arraycopy(array, 0, result, currentIndex, array.length);
            currentIndex += array.length;
        }

        return result;
    }

    public static FilePart convertToPart(byte[] byteArray) {
        // Convert byte array to DataBuffer
        DataBuffer dataBuffer = createDataBuffer(byteArray);

        // Create Flux<DataBuffer> from the DataBuffer
        Flux<DataBuffer> dataBufferFlux = Flux.just(dataBuffer);

        // Create FilePart using the Flux<DataBuffer>
        return new FilePart() {
            @Override
            public String name() {
                return "file";
            }

            @Override
            public HttpHeaders headers() {
                return null;
            }

            @Override
            public Flux<DataBuffer> content() {
                return dataBufferFlux;
            }

            @Override
            public String filename() {
                return "file";
            }

            @Override
            public Mono<Void> transferTo(Path dest) {
                return null;
            }
        };
    }

    private static DataBuffer createDataBuffer(byte[] byteArray) {
        // Use DefaultDataBufferFactory to create DataBuffer from the byte array
        return new DefaultDataBufferFactory().wrap(byteArray);
    }
}
