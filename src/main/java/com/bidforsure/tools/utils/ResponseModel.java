package com.bidforsure.tools.utils;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ResponseModel {

    /**
     * {@code Success Response}.
     *
     * @param message must not be null
     * @return <b>status</b>: 200- OK, <b>data</b>, <b>data count</b>
     * @author Mayank Jyoti Verma
     */
    public static ResponseEntity<Object> success(String message) {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "success");
        data.put("message", message);
        return new ResponseEntity<>(data, HttpStatus.OK);
    }

    public static ResponseEntity<Object> success(String message, List<?> payload) {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "success");
        data.put("message", message);
        data.put("data", payload);
        data.put("count", payload.size());
        return new ResponseEntity<>(data, HttpStatus.OK);
    }
    public static ResponseEntity<Object> success(String message, Object payload) {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "success");
        data.put("message", message);
        data.put("data", payload);
        data.put("count", 1);
        return new ResponseEntity<>(data, HttpStatus.OK);
    }

    public static ResponseEntity<Object> success(String message, Page<?> payload) {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "success");
        data.put("message", message);
        data.put("data", payload.getContent());
        data.put("pageNumber", payload.getNumber());
        data.put("pageSize", payload.getSize());
        data.put("totalPage", payload.getTotalPages());
        data.put("totalElement", payload.getTotalElements());
        return new ResponseEntity<>(data, HttpStatus.OK);
    }

    public static ResponseEntity<Object> success(String message, List<?> payloadData, Page<?> payload) {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "success");
        data.put("message", message);
        data.put("data", payloadData);
        data.put("pageNumber", payload.getNumber());
        data.put("pageSize", payload.getSize());
        data.put("totalPage", payload.getTotalPages());
        data.put("totalElement", payload.getTotalElements());
        return new ResponseEntity<>(data, HttpStatus.OK);
    }

    /**
     * {@code Created Response}.
     *
     * @param message must not be null
     * @return <b>status</b>: 201- Created, <b>data</b>, <b>data count</b>
     * @author Mayank Jyoti Verma
     */
    public static ResponseEntity<Object> created(String message) {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "success");
        data.put("message", message);
        return new ResponseEntity<>(data, HttpStatus.CREATED);
    }

    /**
     * Response error
     *
     * @return ResponseEntity<Object>(error message, status);
     * @author Mayank Jyoti Verma
     */
    public static ResponseEntity<Object> error(String message) {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "fail");
        data.put("message", message);
        return new ResponseEntity<>(data, HttpStatus.BAD_REQUEST);
    }

    public static ResponseEntity<Object> deleted() {
        return new ResponseEntity<>(HttpStatus.ACCEPTED);
    }

    /**
     * Send Media in Original format
     *
     * @param fileData  - original file data in byte
     * @param fileType- type of the file like jpeg, jpg, pdf etc
     * @return file as original format
     * @author mayankjyotiverma
     */
    public static ResponseEntity<Object> sendMedia(byte[] fileData, String fileType) {
        return ResponseEntity.status(HttpStatus.OK).contentType(MediaType.valueOf(fileType)).body(FileUtils.decompressFile(fileData));
    }
}
