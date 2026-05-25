package com.external.decoder;

import com.exception.CustomException;
import com.external.response.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

import feign.codec.ErrorDecoder;
import lombok.extern.log4j.Log4j2;

import java.io.IOException;


@Log4j2
public class CustomErrorDecoder implements ErrorDecoder{

    @Override
    public Exception decode(String s, feign.Response response) {

        ObjectMapper objectMapper = new ObjectMapper();

        log.info("Response from Product Service: {}", response.request().url());
        log.info("Response Status: {}", response.request().headers());

        try {
            ErrorResponse errorResponse = objectMapper.readValue(response.body().asInputStream(), ErrorResponse.class);

            return new CustomException(errorResponse.getErrorMessage(), errorResponse.getErrorCode(), response.status());
        } catch(IOException e){
            throw new CustomException("Internal Server Error", "INTERNAL_SERVER_ERROR", 500);
        }
    }
}
