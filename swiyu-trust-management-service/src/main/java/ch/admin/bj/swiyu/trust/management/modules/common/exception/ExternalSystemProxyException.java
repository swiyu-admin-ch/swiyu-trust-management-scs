package ch.admin.bj.swiyu.trust.management.modules.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.web.client.HttpClientErrorException;

@RequiredArgsConstructor
public class ExternalSystemProxyException extends RuntimeException {

    @Getter
    private final HttpClientErrorException httpClientErrorException;
}
