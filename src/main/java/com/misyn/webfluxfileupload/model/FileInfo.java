package com.misyn.webfluxfileupload.model;

import org.springframework.core.io.buffer.DataBuffer;
import reactor.core.publisher.Flux;

public class FileInfo {
    private String name;
    private Flux<DataBuffer> dataBufferFlux;

    public FileInfo() {
    }

    public FileInfo(String name, Flux<DataBuffer> dataBufferFlux) {
        this.name = name;
        this.dataBufferFlux = dataBufferFlux;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Flux<DataBuffer> getDataBufferFlux() {
        return dataBufferFlux;
    }

    public void setDataBufferFlux(Flux<DataBuffer> dataBufferFlux) {
        this.dataBufferFlux = dataBufferFlux;
    }
}